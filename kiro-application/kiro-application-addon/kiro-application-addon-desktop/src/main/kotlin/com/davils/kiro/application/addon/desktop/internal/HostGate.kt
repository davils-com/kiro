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

package com.davils.kiro.application.addon.desktop.internal

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

internal class HostGate(private val grace: Duration) {
    private val running: MutableStateFlow<Map<Job, Boolean>?> = MutableStateFlow(emptyMap())

    val isOpen: Boolean get() = running.value != null

    suspend fun <T : Any> enter(isQuestion: Boolean = false, call: suspend () -> T): T? = coroutineScope {
        val job = async(start = CoroutineStart.LAZY) { call() }
        val isAdmitted = running.getAndUpdate { found -> found?.plus(job to isQuestion) } != null
        if (!isAdmitted) job.cancel()
        try {
            job.join()
        } finally {
            running.update { found -> found?.minus(job) }
        }
        job.takeUnless { ended -> ended.isCancelled }?.await()
    }

    suspend fun close() {
        val left = running.getAndUpdate { _ -> null }.orEmpty()
        left.filterValues { isQuestion -> isQuestion }.keys.forEach { question -> question.cancel() }
        ended(left.keys)
        left.keys.forEach { call -> call.cancel() }
        ended(left.keys)
    }

    override fun toString(): String = "HostGate(running=${running.value?.size ?: "closed"})"

    private suspend fun ended(calls: Set<Job>) {
        val _ = withTimeoutOrNull(grace) { calls.joinAll() }
    }
}
