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

package com.davils.kiro.application.addon.system.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SuspendTask
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

internal class SuspendRunner(
    private val scope: CoroutineScope,
    private val tasks: Extensions<SuspendTask>,
    private val telemetry: SystemTelemetry,
) {
    private val running: MutableStateFlow<Set<SuspendTask>> = MutableStateFlow(emptySet())

    @OptIn(DelicateCoroutinesApi::class)
    fun run(deadline: Duration?, release: () -> Unit): Job = scope.launch(start = CoroutineStart.ATOMIC) {
        try {
            val offered = tasks.values.value.map { extension -> extension.value }
            val chosen = offered.take(Limits.MAX_SUSPEND_TASKS)
            val outcomes = coroutineScope {
                chosen.map { task -> async { limited(task, deadline) } }.awaitAll()
            }
            telemetry.suspendTasks(
                total = chosen.size,
                overran = outcomes.count { outcome -> outcome == TaskOutcome.Overran },
                failed = outcomes.count { outcome -> outcome == TaskOutcome.Failed },
                leftOut = offered.size - chosen.size,
            )
        } finally {
            withContext(NonCancellable) { val _ = isolated(release) }
        }
    }

    override fun toString(): String = "SuspendRunner"

    private suspend fun limited(task: SuspendTask, deadline: Duration?): TaskOutcome {
        val limit = deadline?.let { found -> minOf(a = found, b = task.budget) } ?: task.budget
        val begun = begun(task) ?: return TaskOutcome.Overran
        try {
            return withTimeoutOrNull(limit) { begun.await() } ?: TaskOutcome.Overran
        } finally {
            begun.cancel()
        }
    }

    private fun begun(task: SuspendTask): Deferred<TaskOutcome>? {
        val before = running.getAndUpdate { tasks -> tasks + task }
        if (task in before) return null
        val outcome = CompletableDeferred<TaskOutcome>()
        val job = scope.launch { val _ = outcome.complete(outcomeOf(task)) }
        val _ = job.invokeOnCompletion {
            running.update { tasks -> tasks - task }
            val _ = outcome.complete(TaskOutcome.Failed)
        }
        val _ = outcome.invokeOnCompletion { job.cancel() }
        return outcome
    }

    private suspend fun outcomeOf(task: SuspendTask): TaskOutcome {
        val ran = attempted { task.action() }
        return TaskOutcome.Failed.takeIf { ran.isFailure } ?: TaskOutcome.Done
    }
}
