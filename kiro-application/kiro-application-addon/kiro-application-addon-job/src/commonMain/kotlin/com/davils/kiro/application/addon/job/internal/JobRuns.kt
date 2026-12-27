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

package com.davils.kiro.application.addon.job.internal

import com.davils.kron.core.JobContext
import com.davils.kron.core.JobId
import com.davils.kron.core.JobRun
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class JobRuns(private val state: SessionState) {
    private val telemetry: JobTelemetry get() = state.telemetry
    private val active: MutableStateFlow<Map<JobId, Int>> = MutableStateFlow(emptyMap())
    private val skipped: MutableStateFlow<List<JobContext>> = MutableStateFlow(emptyList())

    val ids: Set<JobId> get() = active.value.keys

    fun isActive(id: JobId): Boolean = id in active.value

    suspend fun awaitIdle(id: JobId) {
        val _ = active.first { counts -> id !in counts }
    }

    fun isSkipped(run: JobRun): Boolean {
        val before = skipped.getAndUpdate { found -> found.filterNot { context -> isOf(context, run) } }
        return before.any { context -> isOf(context, run) }
    }

    suspend fun run(plan: RunPlan, context: JobContext, action: suspend () -> Unit) {
        active.update { counts -> counts + (plan.id to (counts[plan.id] ?: 0) + 1) }
        try {
            val reason = plan.ticket.admit() ?: SkipReason.ShuttingDown.takeIf { state.context.shutdown.isStarted }
            if (reason != null) return skip(context, reason)
            state.entryOf(plan.id)?.refresh()
            val isCompleted = kept(plan, context) { watched(plan, action) }
            if (!isCompleted) telemetry.runs.cutOff(plan.id)
        } finally {
            active.update { counts -> countsAfter(counts, plan.id) }
            state.entryOf(plan.id)?.ended(context.firedAt)
        }
    }

    override fun toString(): String = "JobRuns(active=${active.value.size})"

    private fun skip(context: JobContext, reason: SkipReason) {
        skipped.update { found -> found.takeLast(MAX_SKIPPED) + context }
        telemetry.runs.skipped(context.id, reason)
    }

    private suspend fun kept(plan: RunPlan, context: JobContext, block: suspend () -> Boolean): Boolean {
        if (!plan.definition.isPersistent) return block()
        state.records.begun(plan.id, context.scheduledAt)
        try {
            return block()
        } finally {
            val isLast = active.value[plan.id] == 1
            if (isLast && !plan.lane.isCut) withContext(NonCancellable) { state.records.ended(plan.id) }
        }
    }

    private suspend fun watched(plan: RunPlan, action: suspend () -> Unit): Boolean {
        val watcher = plan.lane.follow {
            delay(plan.timeout + OVERRUN_GRACE)
            telemetry.runs.overran(plan.id)
        }
        try {
            return plan.ticket.isCompleted { state.awake.around(plan.definition, plan.timeout, action) }
        } finally {
            watcher.cancel()
            telemetry.runs.returned(plan.id)
        }
    }

    private companion object {
        const val MAX_SKIPPED: Int = 255

        val OVERRUN_GRACE: Duration = 2.seconds

        fun isOf(context: JobContext, run: JobRun): Boolean {
            val isSameTime = context.scheduledAt == run.scheduledAt && context.firedAt == run.startedAt
            return isSameTime && context.id == run.id
        }

        fun countsAfter(counts: Map<JobId, Int>, id: JobId): Map<JobId, Int> {
            val remaining = (counts[id] ?: 0) - 1
            if (remaining <= 0) return counts - id
            return counts + (id to remaining)
        }
    }
}
