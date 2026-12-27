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

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * The bounds of the addon [Jobs], checked before anything is scheduled.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most jobs that `maxJobs` may allow.
     *
     * @since 1.0.0
     */
    public const val MAX_JOBS: Int = 1_024

    /**
     * How many jobs an application may have at once unless it says otherwise.
     *
     * @since 1.0.0
     */
    public const val DEFAULT_MAX_JOBS: Int = 256

    /**
     * The most runs that `parallelism` may allow at once.
     *
     * @since 1.0.0
     */
    public const val MAX_PARALLELISM: Int = 64

    /**
     * How many runs may run at once unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public const val DEFAULT_PARALLELISM: Int = 4

    /**
     * The highest `failureThreshold`.
     *
     * @since 1.0.0
     */
    public const val MAX_FAILURE_THRESHOLD: Int = 1_000

    /**
     * After how many failed runs in a row a job degrades the health unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public const val DEFAULT_FAILURE_THRESHOLD: Int = 3

    /**
     * The most jobs the settings of an administrator may name.
     *
     * @since 1.0.0
     */
    public const val MAX_OVERRIDES: Int = 1_024

    /**
     * The shortest timeout of a run.
     *
     * @since 1.0.0
     */
    public val MIN_TIMEOUT: Duration = 1.seconds

    /**
     * The longest timeout of a run.
     *
     * @since 1.0.0
     */
    public val MAX_TIMEOUT: Duration = 1.days

    /**
     * The timeout of a run whose job names none.
     *
     * @since 1.0.0
     */
    public val DEFAULT_TIMEOUT: Duration = 15.minutes

    /**
     * The shortest time the stop waits for runs to end.
     *
     * @since 1.0.0
     */
    public val MIN_DRAIN: Duration = 1.seconds

    /**
     * The longest time the stop waits for runs to end.
     *
     * @since 1.0.0
     */
    public val MAX_DRAIN: Duration = 5.minutes

    /**
     * How long the end waits for runs unless the application says otherwise; shorter than the default stop timeout of
     * Kaddon, so that the runs are cancelled before Kaddon gives up on the stop. A shutdown gives them at most half of
     * the time it has left.
     *
     * @since 1.0.0
     */
    public val DEFAULT_DRAIN: Duration = 20.seconds

    /**
     * The shortest time between two attempts to take the lock of the persistent jobs.
     *
     * @since 1.0.0
     */
    public val MIN_STANDBY_POLL: Duration = 1.seconds

    /**
     * The longest time between two attempts to take the lock of the persistent jobs.
     *
     * @since 1.0.0
     */
    public val MAX_STANDBY_POLL: Duration = 10.minutes

    /**
     * How often an instance in standby tries to take the lock of the persistent jobs unless the application says
     * otherwise, and how often the instance that holds it checks that it still does.
     *
     * @since 1.0.0
     */
    public val DEFAULT_STANDBY_POLL: Duration = 15.seconds
}
