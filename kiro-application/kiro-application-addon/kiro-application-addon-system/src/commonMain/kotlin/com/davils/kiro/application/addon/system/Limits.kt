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

package com.davils.kiro.application.addon.system

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * The bounds of the addon [System], checked before anything is done.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest an inhibitor may be held; the application and the settings may only allow less.
     *
     * @since 1.0.0
     */
    public val MAX_INHIBITION: Duration = 8.hours

    /**
     * How long an inhibitor may be held unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public val DEFAULT_MAX_INHIBITION: Duration = 2.hours

    /**
     * The most inhibitors that may be held at once.
     *
     * @since 1.0.0
     */
    public const val MAX_INHIBITIONS: Int = 32

    /**
     * The most characters of the code of an [InhibitReason] or the name of a [SuspendTask].
     *
     * @since 1.0.0
     */
    public const val MAX_REASON_LENGTH: Int = 64

    /**
     * The shortest time between two samples of the detector.
     *
     * @since 1.0.0
     */
    public val MIN_DETECTOR_INTERVAL: Duration = 100.milliseconds

    /**
     * The longest time between two samples of the detector.
     *
     * @since 1.0.0
     */
    public val MAX_DETECTOR_INTERVAL: Duration = 1.minutes

    /**
     * The time between two samples of the detector unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public val DEFAULT_DETECTOR_INTERVAL: Duration = 2.seconds

    /**
     * The smallest difference between the wall clock and the monotonic time source the detector may be told to report.
     *
     * @since 1.0.0
     */
    public val MIN_DETECTOR_TOLERANCE: Duration = 100.milliseconds

    /**
     * The largest difference the detector may be told to tolerate.
     *
     * @since 1.0.0
     */
    public val MAX_DETECTOR_TOLERANCE: Duration = 10.minutes

    /**
     * The difference the detector tolerates unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public val DEFAULT_DETECTOR_TOLERANCE: Duration = 2.seconds

    /**
     * From how far ahead the wall clock moved on the detector reports [SystemEvent.Resumed] instead of
     * [SystemEvent.ClockJumped].
     *
     * @since 1.0.0
     */
    public val DETECTOR_RESUME_GAP: Duration = 30.seconds

    /**
     * Within how long an event of the system and one of the detector count as the same change, so that only the first
     * is handed out.
     *
     * @since 1.0.0
     */
    public val DEDUPE_WINDOW: Duration = 10.seconds

    /**
     * How long the health stays degraded after a change the system did not tell or a signal that was left out, unless
     * the system tells such a change earlier.
     *
     * @since 1.0.0
     */
    public val GAP_MEMORY: Duration = 10.minutes

    /**
     * The longest budget of a [SuspendTask].
     *
     * @since 1.0.0
     */
    public val MAX_SUSPEND_BUDGET: Duration = 20.seconds

    /**
     * The most [SuspendTask]s that run before a sleep.
     *
     * @since 1.0.0
     */
    public const val MAX_SUSPEND_TASKS: Int = 32

    /**
     * The longest the system is asked to wait for the shutdown of the application.
     *
     * @since 1.0.0
     */
    public val SHUTDOWN_HOLD: Duration = 20.seconds

    /**
     * How long an inhibitor waits for the settings of an administrator before it is refused.
     *
     * @since 1.0.0
     */
    public val SETTLE_TIMEOUT: Duration = 5.seconds

    /**
     * How long the platform may take to open its sources when the addon starts.
     *
     * @since 1.0.0
     */
    public val OPEN_TIMEOUT: Duration = 10.seconds

    /**
     * The most languages a [SystemEvent.LocaleChanged] carries.
     *
     * @since 1.0.0
     */
    public const val MAX_LOCALES: Int = 16

    /**
     * The most characters of a language, a region or a zone that the system hands over.
     *
     * @since 1.0.0
     */
    public const val MAX_NAME_LENGTH: Int = 85

    /**
     * How many events [SystemSession.events] keeps for a slow collector before it drops the oldest; the topic and the
     * log still carry every event.
     *
     * @since 1.0.0
     */
    public const val EVENT_BUFFER: Int = 64
}
