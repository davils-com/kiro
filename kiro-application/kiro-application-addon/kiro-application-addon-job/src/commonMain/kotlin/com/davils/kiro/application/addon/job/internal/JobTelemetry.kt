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
import com.davils.knot.failure.FailureOrigin
import com.davils.kore.kheck.LogLevel
import com.davils.kron.core.ClockDisruption
import com.davils.kron.core.JobId
import com.davils.kron.core.JobOutcome
import com.davils.kron.core.JobRun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class JobTelemetry(private val context: AddonContext) {
    private val journal: JobJournal = JobJournal(context)
    private val lockBroken: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val failingRecords: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())
    private val unknownRecords: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())
    private val refusals: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())
    private val contributionRefusals: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())

    val runs: RunTelemetry = RunTelemetry(journal)

    fun health(): HealthStatus {
        val isRefused = refusals.value.isNotEmpty() || contributionRefusals.value.isNotEmpty()
        val isUnkept = failingRecords.value.isNotEmpty() || unknownRecords.value.isNotEmpty()
        val isDegraded = lockBroken.value || isUnkept || runs.isOverrun || isRefused
        return HealthStatus.Degraded.takeIf { isDegraded } ?: HealthStatus.Up
    }

    fun began(jobs: Int, isExclusive: Boolean) {
        journal.write(LogLevel.Info) {
            field(name = "jobs", value = jobs)
            field(name = "exclusive", value = isExclusive)
            "The jobs were scheduled"
        }
    }

    fun exclusivity(isHeld: Boolean) {
        lockBroken.value = false
        journal.write(LogLevel.Info) {
            "This instance runs the persistent jobs".takeIf { isHeld }
                ?: "Another instance runs the persistent jobs, this one waits in standby"
        }
        journal.emit { JobsEvent.ExclusivityChanged(isHeld) }
    }

    fun lockBroken(failure: FileFailure) {
        val isAlreadyBroken = lockBroken.value
        lockBroken.value = true
        if (isAlreadyBroken) return
        journal.write(LogLevel.Error) {
            field(name = FAILURE, value = nameOf(failure))
            "The lock of the persistent jobs cannot be taken, so they do not run here"
        }
    }

    fun lockLost() {
        journal.write(LogLevel.Error) { "The lock of the persistent jobs was lost, so they stopped here" }
        journal.emit { JobsEvent.ExclusivityChanged(isHeld = false) }
    }

    fun recordFailed(id: JobId, operation: String, failure: String) {
        val isAlreadyFailing = id in failingRecords.value
        failingRecords.update { failing -> failing + id }
        if (isAlreadyFailing) return
        journal.write(LogLevel.Error) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = "operation", value = operation)
            field(name = FAILURE, value = failure)
            "The record of a job cannot be kept, so it may not continue its schedule after a restart"
        }
    }

    fun recordKept(id: JobId) {
        val isRecovered = id in failingRecords.value
        failingRecords.update { failing -> failing - id }
        if (!isRecovered) return
        journal.write(LogLevel.Info) {
            field(name = JobJournal.JOB, value = id.value)
            "The record of a job is kept again"
        }
    }

    fun recordUnknown(id: JobId, failure: String) {
        unknownRecords.update { unknown -> unknown + id }
        journal.write(LogLevel.Error) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = FAILURE, value = failure)
            "The record of a job cannot be read, so the times it missed are not known and it starts as a new job"
        }
    }

    fun recordAhead(id: JobId) {
        unknownRecords.update { unknown -> unknown + id }
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            "The last run of a job lies in the future, so the clock was wrong and the job may wait until then"
        }
    }

    fun ran(run: JobRun) {
        unknownRecords.update { unknown -> unknown - run.id }
        if (run.outcome != JobOutcome.TimedOut) return
        val failure = IllegalStateException("The job ${run.id} ran out of time")
        context.failures.submit(failure, FailureOrigin.Job(run.id.value))
    }

    fun forgotten(id: JobId) {
        unknownRecords.update { unknown -> unknown - id }
    }

    fun refused(id: JobId, refusal: JobRefusal, isContribution: Boolean = false) {
        val target = contributionRefusals.takeIf { isContribution } ?: refusals
        target.update { refused -> refused + id }
        journal.write(LogLevel.Error) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = "refusal", value = refusal.toString())
            "A job was refused"
        }
        journal.emit { JobsEvent.Refused(id, refusal) }
    }

    fun accepted(id: JobId) {
        refusals.update { refused -> refused - id }
    }

    fun retainContributionRefusals(offered: Set<JobId>) {
        contributionRefusals.update { refused -> refused intersect offered }
    }

    fun disabled(id: JobId) {
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            "The settings disabled a job"
        }
        journal.emit { JobsEvent.Disabled(id) }
    }

    fun enabled(id: JobId) {
        journal.write(LogLevel.Info) {
            field(name = JobJournal.JOB, value = id.value)
            "The settings enabled a job again"
        }
        journal.emit { JobsEvent.Enabled(id) }
    }

    fun rescheduled(id: JobId) {
        journal.write(LogLevel.Info) {
            field(name = JobJournal.JOB, value = id.value)
            "The settings changed a job, which was scheduled anew"
        }
        journal.emit { JobsEvent.Rescheduled(id) }
    }

    fun unknownOverride(id: JobId) {
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            "The settings name a job that does not exist yet"
        }
    }

    fun reconciled(disruption: ClockDisruption, lanes: Int) {
        journal.write(LogLevel.Info) {
            field(name = "disruption", value = disruption::class.simpleName.orEmpty())
            field(name = "lanes", value = lanes)
            "The clock of the system changed, so the jobs were reconciled"
        }
    }

    fun notKeptAwake(id: JobId, refusal: String) {
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = "refusal", value = refusal)
            "A job runs without keeping the system awake"
        }
    }

    fun overlayWithdrawn() {
        journal.write(LogLevel.Warn) { "The settings of the jobs were withdrawn, so the last of them still apply" }
    }

    private companion object {
        const val FAILURE: String = "failure"

        fun nameOf(failure: FileFailure): String = failure::class.simpleName.orEmpty()
    }
}
