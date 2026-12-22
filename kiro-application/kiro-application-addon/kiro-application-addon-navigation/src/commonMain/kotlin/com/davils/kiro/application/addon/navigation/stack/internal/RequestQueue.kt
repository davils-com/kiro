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
    private val running: MutableStateFlow<Job?> = MutableStateFlow(null)
    private val epoch: MutableStateFlow<Long> = MutableStateFlow(0L)

    suspend fun submit(work: suspend (Settlement) -> NavigationResult): NavigationResult {
        val isReentrant = currentCoroutineContext()[Marker]?.queue === this
        val isAdmitted = !isReentrant && admission.tryAcquire()
        if (!isAdmitted) return NavigationResult.Busy
        try {
            val admittedAt = epoch.value
            return order.withLock { resultOf(admittedAt = admittedAt, work = work) }
        } finally {
            admission.release()
        }
    }

    suspend fun force(work: suspend () -> Unit) {
        epoch.update { value -> value + 1 }
        running.value?.cancel()
        withContext(NonCancellable) {
            order.withLock { work() }
        }
    }

    private suspend fun resultOf(admittedAt: Long, work: suspend (Settlement) -> NavigationResult): NavigationResult {
        if (epoch.value != admittedAt) return NavigationResult.Cancelled
        val settlement = Settlement()
        coroutineScope {
            val job = launch(Marker(this@RequestQueue)) { settlement.settle(work(settlement)) }
            running.value = job
            if (epoch.value != admittedAt) job.cancel()
            job.join()
            running.value = null
        }
        return settlement.result ?: NavigationResult.Cancelled
    }

    private class Marker(val queue: RequestQueue) : AbstractCoroutineContextElement(Marker) {
        companion object Key : CoroutineContext.Key<Marker>
    }
}
