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

import com.davils.kiro.application.addon.job.JobStatus
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.withLock

internal class Leadership(
    private val state: SessionState,
    private val placements: Placements,
    private val exclusivity: Exclusivity,
) {
    private val telemetry: JobTelemetry get() = state.telemetry

    suspend fun attempt(isFirst: Boolean) {
        when (val attempt = exclusivity.attempt()) {
            Exclusivity.Attempt.Acquired -> acquired()
            Exclusivity.Attempt.Busy -> if (isFirst) telemetry.exclusivity(isHeld = false)
            is Exclusivity.Attempt.Broken -> telemetry.lockBroken(attempt.failure)
        }
    }

    suspend fun poll() {
        var isOpen = true
        while (isOpen && currentCoroutineContext().isActive) {
            delay(state.configuration.standbyPoll)
            isOpen = state.guard.withLock { polled() }
        }
    }

    suspend fun release() {
        exclusivity.release()
        state.exclusive.value = false
    }

    private suspend fun polled(): Boolean {
        if (state.isClosed) return false
        val lane = state.exclusiveLane.value
        if (lane == null) attempt(isFirst = false)
        if (lane != null && !exclusivity.isKept()) lost(lane)
        return true
    }

    private suspend fun acquired() {
        state.exclusiveLane.value = state.opened(name = Lane.EXCLUSIVE, store = state.records)
        state.exclusive.value = true
        telemetry.exclusivity(isHeld = true)
        val waiting = state.entries.value.filter { entry -> entry.definition.isPersistent && entry.placement == null }
        waiting.forEach { entry -> val _ = placements.replaced(entry) }
        placements.settled()
    }

    private suspend fun lost(lane: Lane) {
        telemetry.lockLost()
        state.exclusiveLane.value = null
        state.exclusive.value = false
        val persistent = state.entries.value.filter { entry -> entry.definition.isPersistent }
        persistent.forEach { entry ->
            placements.unplaced(entry, isForgotten = false)
            entry.show(JobStatus.Standby.takeIf { entry.override.isEnabled } ?: JobStatus.Disabled)
        }
        lane.stop()
        val running = persistent.filter { entry -> state.runs.isActive(entry.id) }
        running.forEach { entry -> telemetry.runs.cutOff(entry.id) }
        lane.close()
        exclusivity.release()
    }
}
