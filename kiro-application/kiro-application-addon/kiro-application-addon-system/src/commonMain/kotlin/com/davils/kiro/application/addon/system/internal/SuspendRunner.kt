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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

internal class SuspendRunner(
    private val scope: CoroutineScope,
    private val tasks: Extensions<SuspendTask>,
    private val telemetry: SystemTelemetry,
) {
    @OptIn(DelicateCoroutinesApi::class)
    fun run(deadline: Duration?, release: () -> Unit): Job = scope.launch(start = CoroutineStart.ATOMIC) {
        try {
            val offered = tasks.values.value.map { extension -> extension.value }
            val running = offered.take(Limits.MAX_SUSPEND_TASKS)
            val outcomes = coroutineScope {
                running.map { task -> async { outcomeOf(task, deadline) } }.awaitAll()
            }
            telemetry.suspendTasks(
                total = running.size,
                overran = outcomes.count { outcome -> outcome == TaskOutcome.Overran },
                failed = outcomes.count { outcome -> outcome == TaskOutcome.Failed },
                leftOut = offered.size - running.size,
            )
        } finally {
            withContext(NonCancellable) { val _ = isolated(release) }
        }
    }

    override fun toString(): String = "SuspendRunner"

    private suspend fun outcomeOf(task: SuspendTask, deadline: Duration?): TaskOutcome {
        val limit = deadline?.let { found -> minOf(a = found, b = task.budget) } ?: task.budget
        val ran = withTimeoutOrNull(limit) { attempted { task.action() } } ?: return TaskOutcome.Overran
        return TaskOutcome.Failed.takeIf { ran.isFailure } ?: TaskOutcome.Done
    }
}
