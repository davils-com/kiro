/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.OrderMark
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

internal class RequestQueue {
    private val admission: Semaphore = Semaphore(Limits.MAX_PENDING + 1)
    private val order: Mutex = Mutex()
    private val running: MutableStateFlow<Running?> = MutableStateFlow(null)
    private val epoch: MutableStateFlow<Long> = MutableStateFlow(0L)
    private val closed: MutableStateFlow<Boolean> = MutableStateFlow(false)

    suspend fun submit(
        isStale: () -> Boolean = { false },
        work: suspend (Settlement) -> NavigationResult,
    ): NavigationResult {
        val isReentrant = currentCoroutineContext()[Marker]?.covers(this) == true
        val isAdmitted = !isReentrant && admission.tryAcquire()
        if (!isAdmitted) return NavigationResult.Busy
        try {
            val admittedAt = epoch.value
            val isLost = { epoch.value != admittedAt || closed.value || isStale() }
            return order.withLock { resultOf(isLost = isLost, isStale = isStale, work = work) }
        } finally {
            admission.release()
        }
    }

    suspend fun force(work: suspend () -> Unit) {
        interruptAll()
        exclusively { if (!closed.value) work() }
    }

    suspend fun close(work: suspend () -> Unit) {
        closed.value = true
        interruptAll()
        exclusively(work)
    }

    fun interrupt(answer: NavigationResult = NavigationResult.Cancelled): Boolean {
        val current = running.value
        current?.interrupt(answer)
        return current != null
    }

    fun interruptStale(): Boolean = running.value?.run { isStale() } == true && interrupt()

    private fun interruptAll() {
        epoch.update { value -> value + 1 }
        val _ = interrupt()
    }

    private suspend fun exclusively(work: suspend () -> Unit) {
        withContext(NonCancellable + marked()) {
            order.withLock { work() }
        }
    }

    private suspend fun resultOf(
        isLost: () -> Boolean,
        isStale: () -> Boolean,
        work: suspend (Settlement) -> NavigationResult,
    ): NavigationResult {
        if (isLost()) return NavigationResult.Cancelled
        val settlement = Settlement()
        val answer = Settlement()
        val marker = marked()
        coroutineScope {
            val job = launch(marker) { settlement.settle(work(settlement)) }
            running.value = Running(job = job, answer = answer, isStale = isStale)
            if (isLost()) job.cancel()
            job.join()
            running.value = null
        }
        return settlement.result ?: answer.result ?: NavigationResult.Cancelled
    }

    private suspend fun marked(): Marker = Marker(queue = this, outer = currentCoroutineContext()[Marker])

    private class Running(private val job: Job, private val answer: Settlement, val isStale: () -> Boolean) {
        fun interrupt(result: NavigationResult) {
            val _ = answer.settle(result)
            job.cancel()
        }
    }

    private class Marker(private val queue: RequestQueue, private val outer: Marker?) :
        AbstractCoroutineContextElement(Marker),
        OrderMark {
        fun covers(other: RequestQueue): Boolean = queue === other || outer?.covers(other) == true

        companion object Key : CoroutineContext.Key<Marker>
    }
}
