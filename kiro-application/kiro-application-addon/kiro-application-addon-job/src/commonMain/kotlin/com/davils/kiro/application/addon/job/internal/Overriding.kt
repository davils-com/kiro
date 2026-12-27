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

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kron.core.JobId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock

internal class Overriding(private val state: SessionState, private val placements: Placements) {
    private val telemetry: JobTelemetry get() = state.telemetry
    private val warned: MutableSet<JobId> = mutableSetOf()
    private var hasHadOverlay: Boolean = false

    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun follow(overlays: Extensions<JobsOverlay>) {
        val settings = overlays.values.flatMapLatest(::settingsOf)
        settings.collect { [overlay, next] -> overlay.applied.value = state.guard.withLock { applied(next) } }
    }

    fun noticed(overrides: Overrides) {
        val unknown = overrides.jobs.keys.filter { id -> state.entryOf(id) == null && warned.add(id) }
        unknown.forEach(telemetry::unknownOverride)
    }

    private fun settingsOf(found: List<Extension<JobsOverlay>>): Flow<Pair<JobsOverlay, Overrides>> {
        val overlay = found.firstOrNull()?.value
        if (overlay == null && hasHadOverlay) telemetry.overlayWithdrawn()
        hasHadOverlay = overlay != null
        val settled = overlay?.run { overrides.filterNotNull() }
        return settled?.map { next -> overlay to next } ?: emptyFlow()
    }

    private suspend fun applied(next: Overrides): Boolean {
        if (state.isClosed) return true
        state.overrides = next
        noticed(next)
        val results = state.entries.value.map { entry -> reconciled(entry, next.of(entry.id)) }
        placements.settled()
        return results.all { result -> result == JobResult.Done }
    }

    private suspend fun reconciled(entry: JobEntry, override: JobOverride): JobResult {
        val previous = entry.override
        if (previous == override) return JobResult.Done
        entry.override = override
        return changed(entry = entry, previous = previous, override = override)
    }

    private suspend fun changed(entry: JobEntry, previous: JobOverride, override: JobOverride): JobResult {
        if (!override.isEnabled) return disabled(entry, isAnnounced = previous.isEnabled)
        if (!previous.isEnabled) telemetry.enabled(entry.id)
        val placement = entry.placement
        if (placement != null && !placement.override.isPlacedLike(override)) moved(entry, placement, override)
        val current = entry.placement
        return current?.let { found -> resumed(entry, found, isEnabling = !previous.isEnabled) }
            ?: placements.replaced(entry)
    }

    private suspend fun moved(entry: JobEntry, placement: Placement, override: JobOverride) {
        val isDone = entry.isSpent || entry.status.value == JobStatus.Completed
        if (isDone && placement.override.isTriggeredLike(override)) {
            entry.placement = placement.overriddenBy(override)
            return
        }
        placements.unplaced(entry, isForgotten = true)
        telemetry.rescheduled(entry.id)
    }

    private fun disabled(entry: JobEntry, isAnnounced: Boolean): JobResult {
        if (isAnnounced) telemetry.disabled(entry.id)
        entry.placement?.run {
            ticket.block(entry.blockade)
            job.pause()
        }
        entry.show(JobStatus.Disabled)
        return JobResult.Done
    }

    private fun resumed(entry: JobEntry, placement: Placement, isEnabling: Boolean): JobResult {
        val isResumed = isEnabling && !entry.isPausedByUser
        placement.ticket.block(entry.blockade)
        if (isResumed) placement.job.resume()
        if (isEnabling && entry.isPausedByUser) entry.show(JobStatus.Paused)
        return JobResult.Done
    }
}
