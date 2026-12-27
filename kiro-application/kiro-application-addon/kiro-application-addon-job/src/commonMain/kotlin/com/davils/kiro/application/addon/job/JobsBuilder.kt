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

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kron.core.JobId
import com.davils.kron.core.trigger.Trigger
import kotlinx.datetime.TimeZone
import kotlin.time.Duration

/**
 * Describes the addon [Jobs] in `install(Jobs) { … }`: the jobs of the application and the bounds every job runs in.
 *
 * Not thread-safe; it is used by one thread while the application is described and cannot be changed after it was
 * built.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class JobsBuilder internal constructor() : ValidatingBuilder<JobsConfiguration>() {
    private val definitions: MutableList<JobDefinition> = mutableListOf()

    override val subject: String get() = "jobs"

    /**
     * The time zone in which cron expressions without a zone of their own are read; the zone of the system when it is
     * `null`, the default. The settings of an administrator may name another one, which applies after a restart.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var zone: TimeZone? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How many runs may run at once, from 1 to [Limits.MAX_PARALLELISM]; [Limits.DEFAULT_PARALLELISM] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var parallelism: Int = Limits.DEFAULT_PARALLELISM
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How many jobs the application may have at once, from 1 to [Limits.MAX_JOBS]; [Limits.DEFAULT_MAX_JOBS] by
     * default. A job beyond it is refused with [JobRefusal.Full].
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var maxJobs: Int = Limits.DEFAULT_MAX_JOBS
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * After how many failed runs in a row a job degrades the health, from 1 to [Limits.MAX_FAILURE_THRESHOLD];
     * [Limits.DEFAULT_FAILURE_THRESHOLD] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var failureThreshold: Int = Limits.DEFAULT_FAILURE_THRESHOLD
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The timeout of a run whose job names none, from [Limits.MIN_TIMEOUT] to [Limits.MAX_TIMEOUT];
     * [Limits.DEFAULT_TIMEOUT] by default. No run of the addon runs without a timeout.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var defaultTimeout: Duration = Limits.DEFAULT_TIMEOUT
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long a shutdown, before the first addon stops, or an unload waits for the runs that still run before it
     * cancels them, from [Limits.MIN_DRAIN] to [Limits.MAX_DRAIN]; [Limits.DEFAULT_DRAIN] by default. A shutdown never
     * waits longer than half of the time it has left. Keep it below the stop timeout of the host.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var drainTimeout: Duration = Limits.DEFAULT_DRAIN
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How often an instance in standby tries to take the lock of the persistent jobs, and the instance that holds it
     * checks that it still does, from [Limits.MIN_STANDBY_POLL] to [Limits.MAX_STANDBY_POLL];
     * [Limits.DEFAULT_STANDBY_POLL] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var standbyPoll: Duration = Limits.DEFAULT_STANDBY_POLL
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Adds a job of the application that was described as a value with [jobDefinition].
     *
     * @param definition the job.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun job(definition: JobDefinition) {
        checkOpen()
        definitions += definition
    }

    /**
     * Describes and adds a job of the application.
     *
     * @param id the id of the job, unique within the application.
     * @param trigger when the job fires.
     * @param block the options and the action of the job.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun job(id: JobId, trigger: Trigger, block: JobDefinitionBuilder.() -> Unit) {
        collect(
            target = definitions,
            builder = JobDefinitionBuilder(id = id, trigger = trigger),
            property = JobsConfiguration::definitions,
            block = block,
        )
    }

    override fun assemble(): JobsConfiguration = JobsConfiguration(
        zone = zone,
        parallelism = parallelism,
        maxJobs = maxJobs,
        failureThreshold = failureThreshold,
        defaultTimeout = defaultTimeout,
        drainTimeout = drainTimeout,
        standbyPoll = standbyPoll,
        definitions = definitions.toList(),
    )
}
