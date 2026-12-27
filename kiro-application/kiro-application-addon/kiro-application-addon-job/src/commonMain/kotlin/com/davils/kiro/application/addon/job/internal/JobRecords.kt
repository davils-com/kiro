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

import com.davils.katalog.core.FileSystem
import com.davils.kron.core.JobId
import com.davils.kron.core.JobRecord
import com.davils.kron.core.JobStore
import com.davils.kron.core.job.Misfire
import com.davils.kron.core.trigger.Trigger
import com.davils.kron.kaml.YamlJobStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

internal class JobRecords(files: FileSystem, private val clock: Clock, private val telemetry: JobTelemetry) : JobStore {
    private val store: YamlJobStore = YamlJobStore(KatalogRecordStorage(files, telemetry))
    private val marks: RunMarks = RunMarks(files, telemetry)
    private val attempts: MutableStateFlow<Map<JobId, Int>> = MutableStateFlow(emptyMap())
    private var expected: Expectation? = null
    private var isAhead: Boolean = false

    fun expect(trigger: Trigger, gate: OptionsGate) {
        expected = Expectation(trigger, gate)
    }

    fun takeAhead(): Boolean {
        val isFound = isAhead
        isAhead = false
        return isFound
    }

    suspend fun begun(id: JobId, scheduledAt: Instant) {
        val before = attempts.getAndUpdate { found -> found - id }
        marks.write(id, RunMark(scheduledAt, attempt = before[id] ?: 0))
    }

    suspend fun ended(id: JobId) {
        marks.delete(id)
    }

    override suspend fun load(id: JobId): JobRecord? {
        val expectation = expected ?: return store.load(id)
        val record = store.load(id)?.takeIf { found -> found.fingerprint == expectation.trigger.fingerprint }
        noticed(id, record)
        return recovered(id, record, expectation)
    }

    override suspend fun save(record: JobRecord) {
        store.save(record)
    }

    override suspend fun remove(id: JobId) {
        store.remove(id)
        marks.delete(id)
    }

    override fun toString(): String = "JobRecords($store)"

    private suspend fun recovered(id: JobId, record: JobRecord?, expectation: Expectation): JobRecord? {
        val mark = marks.read(id) ?: return record
        val isRepeated = expectation.gate.misfire == Misfire.RunOnce && mark.attempt == 0
        telemetry.runs.foundCutOff(id, scheduledAt = mark.scheduledAt, isRepeated = isRepeated)
        if (!isRepeated) marks.delete(id)
        return when (isRepeated) {
            true -> repeated(id, record, expectation)
            false -> record?.let { found -> passed(found, mark, expectation.trigger) }
        }
    }

    private fun noticed(id: JobId, record: JobRecord?) {
        val now = clock.now()
        val lastFiredAt = record?.lastFiredAt
        val nextFireAt = record?.nextFireAt
        if (lastFiredAt != null && lastFiredAt > now + TOLERANCE) telemetry.recordAhead(id)
        if (nextFireAt != null && nextFireAt > now) isAhead = true
    }

    private fun repeated(id: JobId, record: JobRecord?, expectation: Expectation): JobRecord {
        attempts.update { found -> found + (id to 1) }
        return JobRecord(
            id = id,
            fingerprint = expectation.trigger.fingerprint,
            lastFiredAt = record?.lastFiredAt,
            nextFireAt = clock.now(),
            lastOutcome = record?.lastOutcome,
        )
    }

    private fun passed(record: JobRecord, mark: RunMark, trigger: Trigger): JobRecord {
        val next = record.nextFireAt
        val isPassed = next == null || mark.scheduledAt == null || next > mark.scheduledAt
        if (isPassed) return record
        return JobRecord(
            id = record.id,
            fingerprint = record.fingerprint,
            lastFiredAt = mark.scheduledAt.takeUnless { trigger is Trigger.Cron },
            nextFireAt = (trigger as? Trigger.Every)?.run { clock.now() + interval },
            lastOutcome = record.lastOutcome,
        )
    }

    private class Expectation(val trigger: Trigger, val gate: OptionsGate)

    private companion object {
        val TOLERANCE: Duration = 1.minutes
    }
}
