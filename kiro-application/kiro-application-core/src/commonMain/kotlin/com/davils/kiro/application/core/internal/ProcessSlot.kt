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

package com.davils.kiro.application.core.internal

import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.process.ProcessContext
import com.davils.kiro.application.core.process.ProcessProvider
import com.davils.knot.failure.FailureHandler
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate

internal class ProcessSlot(
    private val log: ApplicationLog,
    private val context: ProcessContext,
    private val failures: FailureHandler,
) {
    private val current: MutableStateFlow<Bound?> = MutableStateFlow(null)

    val process: ApplicationProcess? get() = current.value?.process

    fun bind(provider: ProcessProvider) {
        val process = provider.bind(context)
        current.value = Bound(provider = provider, process = process)
        process.report(failures)
    }

    suspend fun follow(provider: ProcessProvider?) {
        if (current.value?.provider === provider) return
        release()
        val bound = attempted { provider?.let(::bind) }
        if (bound.isFailure) release()
    }

    suspend fun ended(report: ShutdownReport) {
        val ended = attempted { process?.ended(report) }
        ended.onFailure(log::processFailed)
    }

    fun close() {
        current.value?.let(::giveBack)
    }

    fun release() {
        current.getAndUpdate { null }?.let(::giveBack)
    }

    private fun giveBack(bound: Bound) {
        val released = isolated { bound.process.release() }
        released.onFailure(log::processFailed)
    }

    private class Bound(val provider: ProcessProvider, val process: ApplicationProcess)
}
