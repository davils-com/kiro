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

package com.davils.kiro.application.addon.job

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.datetime.TimeZone
import kotlin.time.Duration

/**
 * The validated description of the addon [Jobs], made by [JobsBuilder].
 *
 * Immutable and safe to share between threads.
 *
 * @property zone the time zone of cron expressions without a zone of their own, or `null` for the zone of the system.
 * @property parallelism how many runs may run at once.
 * @property maxJobs how many jobs the application may have at once.
 * @property failureThreshold after how many failed runs in a row a job degrades the health.
 * @property defaultTimeout the timeout of a run whose job names none.
 * @property drainTimeout how long the stop waits for the runs that still run.
 * @property standbyPoll how often the lock of the persistent jobs is tried or checked.
 * @property definitions the jobs of the application.
 * @since 1.0.0
 */
public class JobsConfiguration internal constructor(
    public val zone: TimeZone?,
    public val parallelism: Int,
    public val maxJobs: Int,
    public val failureThreshold: Int,
    public val defaultTimeout: Duration,
    public val drainTimeout: Duration,
    public val standbyPoll: Duration,
    public val definitions: List<JobDefinition>,
) : Validatable {
    override fun ValidationScope.validate() {
        if (parallelism !in 1..Limits.MAX_PARALLELISM) {
            fail(::parallelism, "must be from 1 to ${Limits.MAX_PARALLELISM}", ViolationCodes.INVALID_PARALLELISM)
        }
        if (maxJobs !in 1..Limits.MAX_JOBS) {
            fail(::maxJobs, "must be from 1 to ${Limits.MAX_JOBS}", ViolationCodes.INVALID_MAX_JOBS)
        }
        if (failureThreshold !in 1..Limits.MAX_FAILURE_THRESHOLD) {
            val message = "must be from 1 to ${Limits.MAX_FAILURE_THRESHOLD}"
            fail(::failureThreshold, message, ViolationCodes.INVALID_FAILURE_THRESHOLD)
        }
        if (defaultTimeout !in Limits.MIN_TIMEOUT..Limits.MAX_TIMEOUT) {
            val message = "must be from ${Limits.MIN_TIMEOUT} to ${Limits.MAX_TIMEOUT}"
            fail(::defaultTimeout, message, ViolationCodes.INVALID_TIMEOUT)
        }
        if (drainTimeout !in Limits.MIN_DRAIN..Limits.MAX_DRAIN) {
            val message = "must be from ${Limits.MIN_DRAIN} to ${Limits.MAX_DRAIN}"
            fail(::drainTimeout, message, ViolationCodes.INVALID_DRAIN)
        }
        if (standbyPoll !in Limits.MIN_STANDBY_POLL..Limits.MAX_STANDBY_POLL) {
            val message = "must be from ${Limits.MIN_STANDBY_POLL} to ${Limits.MAX_STANDBY_POLL}"
            fail(::standbyPoll, message, ViolationCodes.INVALID_STANDBY_POLL)
        }
        validateDefinitions()
    }

    private fun ValidationScope.validateDefinitions() {
        val ids = definitions.map { definition -> definition.id }
        if (ids.size != ids.toSet().size) {
            fail(::definitions, "must have unique ids", ViolationCodes.DUPLICATE_JOB)
        }
        if (definitions.size > maxJobs) {
            fail(::definitions, "must be at most maxJobs", ViolationCodes.TOO_MANY_JOBS)
        }
    }

    /**
     * Shows the bounds and the number of jobs, never a job itself.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "JobsConfiguration(jobs=${definitions.size}, parallelism=$parallelism, maxJobs=$maxJobs, " +
            "defaultTimeout=$defaultTimeout, drainTimeout=$drainTimeout, standbyPoll=$standbyPoll)"
}
