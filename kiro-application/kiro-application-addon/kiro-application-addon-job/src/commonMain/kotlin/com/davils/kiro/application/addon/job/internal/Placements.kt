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
import com.davils.kron.core.ScheduleResult
import com.davils.kron.core.ScheduledJob
import com.davils.kron.core.trigger.Trigger
import com.davils.kron.core.trigger.cron
import kotlinx.coroutines.flow.update

internal class Placements(private val state: SessionState, private val operations: JobOperations) {
    private val telemetry: JobTelemetry get() = state.telemetry

    suspend fun added(definition: JobDefinition, origin: AddonId, isContributed: Boolean): JobResult {
        val override = state.overrides.of(definition.id)
        val refusal = admissionOf(definition) ?: probed(definition, override)
        if (refusal != null) return JobResult.Refused(refusal)
        val entry = JobEntry(
            definition = definition,
            origin = origin,
            isContributed = isContributed,
            operations = operations,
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
        return scheduled(entry, lane)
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
        placement.detach()
        if (isForgotten) placement.job.cancel()
    }

    suspend fun removed(entry: JobEntry) {
        state.entries.update { current -> current - entry }
        unplaced(entry, isForgotten = true)
    }

    private fun admissionOf(definition: JobDefinition): JobRefusal? {
        val closed = JobRefusal.Closed.takeIf { state.isClosed }
        val duplicate = JobRefusal.Duplicate.takeIf { state.entryOf(definition.id) != null }
        val full = JobRefusal.Full.takeIf { state.entries.value.size >= state.configuration.maxJobs }
        return closed ?: duplicate ?: full
    }

    private suspend fun probed(definition: JobDefinition, override: JobOverride): JobRefusal? {
        val lane = state.probe.value ?: return JobRefusal.Closed
        val gate = gateOf(definition, override)
        val trigger = triggerOf(definition, override)
        val result = lane.scheduler.schedule(definition.id, trigger, configure = { gate.configure(this) }) {}
        val invalid = result as? ScheduleResult.Invalid
        return invalid?.let { found -> gate.refusal ?: JobRefusal.Invalid(found.report) }
    }

    private suspend fun scheduled(entry: JobEntry, lane: Lane): JobResult {
        val override = entry.override
        val gate = gateOf(entry.definition, override)
        val action = entry.definition.action
        val addons = state.context.addons
        val trigger = triggerOf(entry.definition, override)
        val definition = entry.definition
        val result = lane.scheduler.schedule(entry.id, trigger, configure = { gate.configure(this) }) {
            val context = this
            state.awake.around(definition, gate.timeout) { action.invoke(JobScope(context, addons)) }
        }
        return when (result) {
            is ScheduleResult.Scheduled -> attached(entry = entry, lane = lane, job = result.job, override = override)
            is ScheduleResult.Invalid -> JobResult.Refused(gate.refusal ?: JobRefusal.Invalid(result.report))
            is ScheduleResult.Duplicate -> JobResult.Refused(JobRefusal.Duplicate)
            ScheduleResult.Full -> JobResult.Refused(JobRefusal.Full)
            ScheduleResult.Closed -> JobResult.Refused(JobRefusal.Closed)
        }
    }

    private fun attached(entry: JobEntry, lane: Lane, job: ScheduledJob, override: JobOverride): JobResult {
        if (entry.isPausedByUser) job.pause()
        val follower = lane.follow { job.state.collect(entry::follow) }
        entry.placement = Placement(job = job, override = override, follower = follower)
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
