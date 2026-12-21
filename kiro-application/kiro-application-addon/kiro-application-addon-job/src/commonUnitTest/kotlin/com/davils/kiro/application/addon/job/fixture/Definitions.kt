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

package com.davils.kiro.application.addon.job.fixture

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobHandle
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kiro.application.addon.job.jobDefinition
import com.davils.kiro.application.core.Application
import com.davils.kron.core.JobId
import com.davils.kron.core.JobRun
import com.davils.kron.core.trigger.every
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal val TICKS: JobId = JobId("plant.ticks")

internal val BACKUP: JobId = JobId("plant.backup")

internal val WAIT: Duration = 10.seconds

internal val POLL: Duration = 20.milliseconds

private val NEWLINE: String = Char(10).toString()

internal fun yaml(vararg lines: String): String = lines.joinToString(separator = NEWLINE)

internal fun counting(
    counter: Counter,
    id: JobId = TICKS,
    interval: Duration = 100.milliseconds,
    isPersistent: Boolean = false,
): JobDefinition = jobDefinition(id = id, trigger = every(interval)) {
    this.isPersistent = isPersistent
    action { counter.increment() }
}

internal fun Application.job(id: JobId): JobHandle = checkNotNull(board[id]) { "There is no job $id" }

internal suspend fun JobHandle.awaitStatus(predicate: (JobStatus) -> Boolean): JobStatus =
    withTimeout(WAIT) { status.first(predicate) }

internal suspend fun JobHandle.awaitRun(): JobRun = withTimeout(WAIT) { lastRun.filterNotNull().first() }

internal suspend fun Application.awaitHealth(expected: HealthStatus) {
    withTimeout(WAIT) {
        while (host.health().status != expected) delay(POLL)
    }
}
