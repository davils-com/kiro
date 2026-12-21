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

package com.davils.kiro.ui.components.timer

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * A unit a [Timer] shows its time in, from the longest to the shortest.
 *
 * The longest unit a timer shows takes what the longer ones would hold: without the days, the hours count past
 * twenty-four.
 *
 * @since 1.0.0
 */
public enum class TimerUnit(internal val length: Duration) {
    /**
     * Whole days.
     *
     * @since 1.0.0
     */
    Days(length = 1.days),

    /**
     * Whole hours.
     *
     * @since 1.0.0
     */
    Hours(length = 1.hours),

    /**
     * Whole minutes.
     *
     * @since 1.0.0
     */
    Minutes(length = 1.minutes),

    /**
     * Whole seconds.
     *
     * @since 1.0.0
     */
    Seconds(length = 1.seconds),

    /**
     * Thousandths of a second.
     *
     * @since 1.0.0
     */
    Milliseconds(length = 1.milliseconds),
}
