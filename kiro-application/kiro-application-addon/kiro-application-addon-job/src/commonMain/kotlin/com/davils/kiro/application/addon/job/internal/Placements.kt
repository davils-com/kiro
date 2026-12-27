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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobRefusal
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobScope
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kron.core.ClockDisruption
import com.davils.kron.core.ScheduleResult
import com.davils.kron.core.ScheduledJob
import com.davils.kron.core.job.Overlap
import com.davils.kron.core.trigger.Trigger
import com.davils.kron.core.trigger.cron
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

internal class Placements(private val state: SessionState, private val operations: JobOperations) {
    private val telemetry: JobTelemetry get() = state.telemetry

    suspend fun added(definition: JobDefinition, origin: AddonId, isContributed: Boolean): JobResult {
        val override = state.overrides.of(definition.id)
        val refusal = admissionOf(definition) ?: probed(definition, override, gateOf(definition, override))
        if (refusal != null) return JobResult.Refused(refusal)
        val entry = JobEntry(
            definition = definition,
            origin = origin,
            isContributed = isContributed,
            operations = operations,
            runs = state.runs,
        )
        entry.override = override
        state.entries.update { current -> current + entry }
        val result = placed(entry)
        if (result is JobResult.Refused) state.entries.update { current -> current - entry }
        if (result == JobResult.Done) telemetry.accepted(definition.id)
        return result
    }

    suspend fun placed(entry: JobEntry): JobResult {
        val lane = laneOf(entry).takeIf { entry.override.isEnabled }
        if (lane == null) {
            entry.show(JobStatus.Disabled.takeUnless { entry.override.isEnabled } ?: JobStatus.Standby)
            return JobResult.Done
        }
        return held(entry) ?: scheduled(entry, lane)
    }

    suspend fun replaced(entry: JobEntry): JobResult {
        val result = placed(entry)
        val refusal = (result as? JobResult.Refused)?.refusal
        if (refusal == null) telemetry.accepted(entry.id)
        if (refusal != null) {
            entry.show(JobStatus.Pending)
            telemetry.refused(entry.id, refusal)
        }
        return result
    }

    suspend fun unplaced(entry: JobEntry, isForgotten: Boolean) {
        val placement = entry.placement ?: return
        entry.placement = null
        placement.ticket.block(SkipReason.Cancelled)
        placement.detach()
        if (isForgotten) placement.job.cancel()
    }

    suspend fun removed(entry: JobEntry) {
        state.entries.update { current -> current - entry }
        unplaced(entry, isForgotten = true)
        telemetry.forgotten(entry.id)
    }

    suspend fun withdrawn(entry: JobEntry) {
        entry.placement?.run { ticket.cut() }
        removed(entry)
    }

    suspend fun settled() {
        val lane = state.exclusiveLane.value ?: return
        if (state.records.takeAhead()) lane.scheduler.reconcile(ClockDisruption.Unknown)
    }

    private suspend fun held(entry: JobEntry): JobResult? {
        if (!state.runs.isActive(entry.id)) return null
        val gate = gateOf(entry.definition, entry.override)
        val refusal = probed(entry.definition, entry.override, gate)
        val isConcurrent = refusal == null && gate.overlap == Overlap.Concurrent
        if (refusal == null && !isConcurrent) waiting(entry)
        val answer = refusal?.let { found -> JobResult.Refused(found) } ?: JobResult.Done
        return answer.takeUnless { isConcurrent }
    }

    private fun waiting(entry: JobEntry) {
        entry.show(JobStatus.Pending)
        val _ = state.helpers.launch {
            state.runs.awaitIdle(entry.id)
            state.guard.withLock { resumed(entry) }
        }
    }

    private suspend fun resumed(entry: JobEntry) {
        val isAwaited = entry in state.entries.value && entry.placement == null && !state.isClosed
        if (!isAwaited) return
        val _ = replaced(entry)
        settled()
    }

    private fun admissionOf(definition: JobDefinition): JobRefusal? {
        val closed = JobRefusal.Closed.takeIf { state.isClosed }
        val duplicate = JobRefusal.Duplicate.takeIf { state.entryOf(definition.id) != null }
        val full = JobRefusal.Full.takeIf { state.entries.value.size >= state.configuration.maxJobs }
        return closed ?: duplicate ?: full
    }

    private suspend fun probed(definition: JobDefinition, override: JobOverride, gate: OptionsGate): JobRefusal? {
        val lane = state.probe.value ?: return JobRefusal.Closed
        val trigger = triggerOf(definition, override)
        val result = lane.scheduler.schedule(definition.id, trigger, configure = { gate.configure(this) }) {}
        val invalid = result as? ScheduleResult.Invalid
        return invalid?.let { found -> gate.refusal ?: JobRefusal.Invalid(found.report) }
    }

    private suspend fun scheduled(entry: JobEntry, lane: Lane): JobResult {
        val definition = entry.definition
        val gate = gateOf(definition, entry.override)
        val trigger = triggerOf(definition, entry.override)
        val addons = state.context.addons
        val ticket = RunTicket(entry.blockade)
        val plan = RunPlan(definition = definition, lane = lane, ticket = ticket, gate = gate)
        entry.isSpent = false
        if (definition.isPersistent) state.records.expect(trigger, gate)
        val result = lane.scheduler.schedule(entry.id, trigger, configure = { gate.configure(this) }) {
            val context = this
            state.runs.run(plan, context) { definition.action.invoke(JobScope(context, addons)) }
        }
        return when (result) {
            is ScheduleResult.Scheduled -> attached(entry, plan, result.job)
            is ScheduleResult.Invalid -> JobResult.Refused(gate.refusal ?: JobRefusal.Invalid(result.report))
            is ScheduleResult.Duplicate -> JobResult.Refused(JobRefusal.Duplicate)
            ScheduleResult.Full -> JobResult.Refused(JobRefusal.Full)
            ScheduleResult.Closed -> JobResult.Refused(JobRefusal.Closed)
        }
    }

    private fun attached(entry: JobEntry, plan: RunPlan, job: ScheduledJob): JobResult {
        if (entry.isPausedByUser) job.pause()
        val follower = plan.lane.follow { job.state.collect(entry::follow) }
        val placement = Placement(job = job, ticket = plan.ticket, override = entry.override, follower = follower)
        entry.placement = placement
        if (entry.isRequested) entry.requested(placement)
        return JobResult.Done
    }

    private fun laneOf(entry: JobEntry): Lane? = when (entry.definition.isPersistent) {
        true -> state.exclusiveLane.value
        false -> state.volatileLane.value
    }

    private fun gateOf(definition: JobDefinition, override: JobOverride): OptionsGate =
        OptionsGate(definition = definition, defaultTimeout = state.configuration.defaultTimeout, override = override)

    private fun triggerOf(definition: JobDefinition, override: JobOverride): Trigger =
        override.cron?.let { expression -> cron(expression) } ?: definition.trigger
}
