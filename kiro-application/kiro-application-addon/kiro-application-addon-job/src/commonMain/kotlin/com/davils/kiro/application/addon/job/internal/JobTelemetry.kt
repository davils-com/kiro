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

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.file.FileFailure
import com.davils.kiro.application.addon.job.JobRefusal
import com.davils.kiro.application.addon.job.JobsEvent
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import com.davils.kron.core.ClockDisruption
import com.davils.kron.core.JobId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class JobTelemetry(private val context: AddonContext) {
    private val emitter: Emitter<JobsEvent> = Emitter(context.events, JobsEvent.TOPIC)
    private val lockBroken: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val failingRecords: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())
    private val refusals: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())
    private val contributionRefusals: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())

    fun health(): HealthStatus {
        val isRefused = refusals.value.isNotEmpty() || contributionRefusals.value.isNotEmpty()
        val isDegraded = lockBroken.value || failingRecords.value.isNotEmpty() || isRefused
        return HealthStatus.Degraded.takeIf { isDegraded } ?: HealthStatus.Up
    }

    fun began(jobs: Int, isExclusive: Boolean) {
        write(LogLevel.Info) {
            field(name = "jobs", value = jobs)
            field(name = "exclusive", value = isExclusive)
            "The jobs were scheduled"
        }
    }

    fun exclusivity(isHeld: Boolean) {
        lockBroken.value = false
        write(LogLevel.Info) {
            "This instance runs the persistent jobs".takeIf { isHeld }
                ?: "Another instance runs the persistent jobs, this one waits in standby"
        }
        emit { JobsEvent.ExclusivityChanged(isHeld) }
    }

    fun lockBroken(failure: FileFailure) {
        val isAlreadyBroken = lockBroken.value
        lockBroken.value = true
        if (isAlreadyBroken) return
        write(LogLevel.Error) {
            field(name = FAILURE, value = nameOf(failure))
            "The lock of the persistent jobs cannot be taken, so they do not run here"
        }
    }

    fun lockLost() {
        write(LogLevel.Error) { "The lock of the persistent jobs was lost, so they stopped here" }
        emit { JobsEvent.ExclusivityChanged(isHeld = false) }
    }

    fun recordFailed(id: JobId, operation: String, failure: String) {
        val isAlreadyFailing = id in failingRecords.value
        failingRecords.update { failing -> failing + id }
        if (isAlreadyFailing) return
        write(LogLevel.Error) {
            field(name = JOB, value = id.value)
            field(name = "operation", value = operation)
            field(name = FAILURE, value = failure)
            "The record of a job cannot be kept, so it may not continue its schedule after a restart"
        }
    }

    fun recordKept(id: JobId) {
        val isRecovered = id in failingRecords.value
        failingRecords.update { failing -> failing - id }
        if (!isRecovered) return
        write(LogLevel.Info) {
            field(name = JOB, value = id.value)
            "The record of a job is kept again"
        }
    }

    fun refused(id: JobId, refusal: JobRefusal, isContribution: Boolean = false) {
        val target = contributionRefusals.takeIf { isContribution } ?: refusals
        target.update { refused -> refused + id }
        write(LogLevel.Error) {
            field(name = JOB, value = id.value)
            field(name = "refusal", value = refusal.toString())
            "A job was refused"
        }
        emit { JobsEvent.Refused(id, refusal) }
    }

    fun accepted(id: JobId) {
        refusals.update { refused -> refused - id }
    }

    fun retainContributionRefusals(offered: Set<JobId>) {
        contributionRefusals.update { refused -> refused intersect offered }
    }

    fun disabled(id: JobId) {
        write(LogLevel.Warn) {
            field(name = JOB, value = id.value)
            "The settings disabled a job"
        }
        emit { JobsEvent.Disabled(id) }
    }

    fun enabled(id: JobId) {
        write(LogLevel.Info) {
            field(name = JOB, value = id.value)
            "The settings enabled a job again"
        }
        emit { JobsEvent.Enabled(id) }
    }

    fun rescheduled(id: JobId) {
        write(LogLevel.Info) {
            field(name = JOB, value = id.value)
            "The settings changed a job, which was scheduled anew"
        }
        emit { JobsEvent.Rescheduled(id) }
    }

    fun unknownOverride(id: JobId) {
        write(LogLevel.Warn) {
            field(name = JOB, value = id.value)
            "The settings name a job that does not exist yet"
        }
    }

    fun reconciled(disruption: ClockDisruption, lanes: Int) {
        write(LogLevel.Info) {
            field(name = "disruption", value = disruption::class.simpleName.orEmpty())
            field(name = "lanes", value = lanes)
            "The clock of the system changed, so the jobs were reconciled"
        }
    }

    fun notKeptAwake(id: JobId, refusal: String) {
        write(LogLevel.Warn) {
            field(name = JOB, value = id.value)
            field(name = "refusal", value = refusal)
            "A job runs without keeping the system awake"
        }
    }

    fun overlayWithdrawn() {
        write(LogLevel.Warn) { "The settings of the jobs were withdrawn, so the last of them still apply" }
    }

    private fun emit(event: () -> JobsEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }

    private companion object {
        const val JOB: String = "job"

        const val FAILURE: String = "failure"

        fun nameOf(failure: FileFailure): String = failure::class.simpleName.orEmpty()
    }
}
