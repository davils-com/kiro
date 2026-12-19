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

package com.davils.kiro.translation.core.format

/**
 * How a time is shown.
 *
 * Immutable and thread-safe.
 *
 * @property precision how exact it is.
 * @property hours how the hours are counted.
 * @since 1.0.0
 */
public class TimeStyle(
    public val precision: TimePrecision = TimePrecision.Minute,
    public val hours: HourCycle = HourCycle.Auto,
) {
    override fun equals(other: Any?): Boolean =
        other is TimeStyle && precision == other.precision && hours == other.hours

    override fun hashCode(): Int = (precision to hours).hashCode()

    override fun toString(): String = "TimeStyle(precision=$precision, hours=$hours)"
}
