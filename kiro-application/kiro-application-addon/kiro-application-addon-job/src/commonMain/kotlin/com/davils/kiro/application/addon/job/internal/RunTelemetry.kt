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

import com.davils.kiro.application.addon.job.JobsEvent
import com.davils.kore.kheck.LogLevel
import com.davils.kron.core.JobId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

internal class RunTelemetry(private val journal: JobJournal) {
    private val overruns: MutableStateFlow<Set<JobId>> = MutableStateFlow(emptySet())

    val isOverrun: Boolean get() = overruns.value.isNotEmpty()

    fun skipped(id: JobId, reason: SkipReason) {
        journal.write(LogLevel.Info) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = "reason", value = reason.name)
            "A run that waited was skipped"
        }
    }

    fun cutOff(id: JobId) {
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            "A run was cut off before it ended"
        }
    }

    fun foundCutOff(id: JobId, scheduledAt: Instant?, isRepeated: Boolean) {
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            field(name = "scheduledAt", value = scheduledAt?.toString())
            field(name = "repeated", value = isRepeated)
            "The last run of a persistent job was cut off"
        }
        journal.emit { JobsEvent.CutOff(id, isRepeated) }
    }

    fun overran(id: JobId) {
        overruns.update { running -> running + id }
        journal.write(LogLevel.Warn) {
            field(name = JobJournal.JOB, value = id.value)
            "A run goes on after its timeout, so its action does not heed that it was cancelled"
        }
    }

    fun returned(id: JobId) {
        overruns.update { running -> running - id }
    }
}
