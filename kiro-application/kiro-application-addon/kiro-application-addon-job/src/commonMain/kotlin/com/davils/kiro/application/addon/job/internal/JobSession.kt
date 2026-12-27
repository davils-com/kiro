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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.job.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.kiro.application.addon.job.JobBoard
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobHandle
import com.davils.kiro.application.addon.job.JobRefusal
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kiro.application.addon.job.JobsConfiguration
import com.davils.kiro.application.addon.system.System
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kiro.application.core.addon.FollowedAddon
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kron.core.ClockDisruption
import com.davils.kron.core.JobId
import com.davils.kron.core.JobStore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Duration

internal class JobSession(
    context: AddonContext,
    configuration: JobsConfiguration,
    files: FileSystem,
    definitions: Extensions<JobDefinition>,
    private val overlays: Extensions<JobsOverlay>,
    system: () -> SystemSession?,
) : JobBoard, JobOperations {
    private val telemetry: JobTelemetry = JobTelemetry(context)
    private val state: SessionState = SessionState(
        context = context,
        configuration = configuration,
        telemetry = telemetry,
        records = JobRecords(files = files, clock = context.clock, telemetry = telemetry),
        system = system,
    )
    private val system: FollowedAddon<SystemSession> =
        FollowedAddon(context = context, addon = System.id, name = "${context.id}.system", find = system)
    private val placements: Placements = Placements(state = state, operations = this)
    private val overriding: Overriding = Overriding(state = state, placements = placements)
    private val contributions: Contributions = Contributions(state, placements, definitions)
    private val leadership: Leadership = Leadership(state, placements, Exclusivity(files))

    override val jobs: StateFlow<List<JobHandle>> = state.entries.asStateFlow()

    override val exclusivity: StateFlow<Boolean> = state.exclusive.asStateFlow()

    override fun get(id: JobId): JobHandle? = state.entryOf(id)

    override suspend fun schedule(definition: JobDefinition): JobResult = state.guard.withLock {
        val result = placements.added(definition = definition, origin = state.context.id, isContributed = false)
        placements.settled()
        result
    }

    suspend fun begin() {
        var isBegun = false
        try {
            state.overrides = settled()
            state.zone = state.overrides.zone ?: state.configuration.zone ?: TimeZoneContext.System.currentTimeZone()
            state.guard.withLock {
                opened()
                overriding.noticed(state.overrides)
            }
            val _ = state.helpers.launch { contributions.follow() }
            val _ = state.helpers.launch { overriding.follow(overlays) }
            val _ = state.helpers.launch { leadership.poll() }
            val _ = state.helpers.launch { followSystem() }
            telemetry.began(jobs = state.entries.value.size, isExclusive = state.exclusive.value)
            isBegun = true
        } finally {
            if (!isBegun) withContext(NonCancellable) { close() }
        }
    }

    suspend fun health(): HealthStatus {
        val lanes = listOfNotNull(state.volatileLane.value, state.exclusiveLane.value)
        if (lanes.isEmpty()) return HealthStatus.Down
        val statuses = lanes.map { lane -> lane.health() } + telemetry.health()
        return statuses.maxBy { status -> status.ordinal }
    }

    suspend fun drain(limit: Duration) {
        val closing = state.guard.withLock { closed() }
        state.helpers.cancel()
        closing.forEach(Lane::stop)
        try {
            val _ = withTimeoutOrNull(minOf(a = limit, b = state.configuration.drainTimeout)) {
                closing.forEach { lane -> lane.drain() }
            }
        } finally {
            if (closing.isNotEmpty()) state.runs.ids.forEach(telemetry.runs::cutOff)
            withContext(NonCancellable) { closing.forEach { lane -> lane.close() } }
            state.entries.value.forEach(JobEntry::settle)
        }
    }

    suspend fun close() {
        try {
            drain(state.configuration.drainTimeout)
        } finally {
            withContext(NonCancellable) { leadership.release() }
        }
    }

    override suspend fun pause(entry: JobEntry): JobResult = state.guard.withLock {
        val refusal = refusalOf(entry)
        if (refusal != null) return@withLock JobResult.Refused(refusal)
        entry.isPausedByUser = true
        entry.placement?.run {
            ticket.block(entry.blockade)
            job.pause()
        }
        JobResult.Done
    }

    override suspend fun resume(entry: JobEntry): JobResult = state.guard.withLock {
        val refusal = refusalOf(entry) ?: JobRefusal.Disabled.takeUnless { entry.override.isEnabled }
        if (refusal != null) return@withLock JobResult.Refused(refusal)
        entry.isPausedByUser = false
        entry.placement?.run {
            ticket.block(entry.blockade)
            job.resume()
        }
        JobResult.Done
    }

    override suspend fun runNow(entry: JobEntry): JobResult = state.guard.withLock {
        val placement = entry.placement
        val refusal = refusalOf(entry) ?: runRefusalOf(entry, isPlaced = placement != null)
        if (refusal != null) return@withLock JobResult.Refused(refusal)
        entry.isRequested = true
        placement?.let(entry::requested)
        JobResult.Done
    }

    override suspend fun cancel(entry: JobEntry): JobResult = state.guard.withLock {
        val refusal = refusalOf(entry)
        if (refusal != null) return@withLock JobResult.Refused(refusal)
        placements.removed(entry)
        JobResult.Done
    }

    override fun toString(): String = "JobSession($state)"

    private suspend fun followSystem() {
        val _ = system.follow(state.helpers)
        system.values.collectLatest { session ->
            session?.run { events.collect { event -> disrupted(event) } }
        }
    }

    private suspend fun disrupted(event: SystemEvent) {
        disruptionOf(event, isZoneFollowed = state.isZoneFollowed)?.let { disruption -> reconciled(disruption) }
    }

    private suspend fun reconciled(disruption: ClockDisruption) {
        val lanes = state.guard.withLock {
            (disruption as? ClockDisruption.ZoneChanged)?.let { changed -> state.zone = changed.zone }
            listOfNotNull(state.volatileLane.value, state.exclusiveLane.value)
        }
        lanes.forEach { lane -> lane.scheduler.reconcile(disruption) }
        telemetry.reconciled(disruption, lanes = lanes.size)
    }

    private suspend fun settled(): Overrides {
        val found = overlays.values.value
        val overlay = found.firstOrNull()?.value ?: return Overrides.None
        return overlay.overrides.filterNotNull().first()
    }

    private suspend fun opened() {
        state.probe.value = Lane.probe(context = state.context, configuration = state.configuration, zone = state.zone)
        state.volatileLane.value = state.opened(name = Lane.VOLATILE, store = JobStore.None)
        leadership.attempt(isFirst = true)
        state.configuration.definitions.forEach { definition -> declared(definition) }
        placements.settled()
    }

    private suspend fun declared(definition: JobDefinition) {
        val result = placements.added(definition = definition, origin = state.context.id, isContributed = false)
        if (result is JobResult.Refused) telemetry.refused(definition.id, result.refusal)
        check(result == JobResult.Done) { "The job ${definition.id} of the application was refused: $result" }
    }

    private fun closed(): List<Lane> {
        if (state.isClosed) return emptyList()
        state.isClosed = true
        state.entries.value.forEach { entry -> entry.placement?.run { ticket.block(SkipReason.ShuttingDown) } }
        val lanes = listOfNotNull(state.volatileLane.value, state.exclusiveLane.value, state.probe.value)
        state.volatileLane.value = null
        state.exclusiveLane.value = null
        state.probe.value = null
        return lanes
    }

    private fun refusalOf(entry: JobEntry): JobRefusal? {
        val closed = JobRefusal.Closed.takeIf { state.isClosed }
        val unknown = JobRefusal.Unknown.takeIf { entry !in state.entries.value }
        return closed ?: unknown
    }

    private fun runRefusalOf(entry: JobEntry, isPlaced: Boolean): JobRefusal? {
        val disabled = JobRefusal.Disabled.takeUnless { entry.override.isEnabled }
        val isWaiting = !isPlaced && entry.definition.isPersistent && !state.exclusive.value
        val standby = JobRefusal.Standby.takeIf { isWaiting }
        val completed = JobRefusal.Completed.takeIf { entry.isSpent || entry.status.value == JobStatus.Completed }
        return disabled ?: standby ?: completed
    }
}
