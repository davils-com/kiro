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

package com.davils.kiro.ui.components.dateinput

/**
 * A part of a [DateInput] or a [DateTimeInput] that holds one number.
 *
 * @since 1.0.0
 */
public enum class DateSegment {
    /**
     * The day of the month.
     *
     * @since 1.0.0
     */
    Day,

    /**
     * The month of the year.
     *
     * @since 1.0.0
     */
    Month,

    /**
     * The year.
     *
     * @since 1.0.0
     */
    Year,

    /**
     * The hour of the day, from 0 to 23.
     *
     * @since 1.0.0
     */
    Hour,

    /**
     * The minute of the hour.
     *
     * @since 1.0.0
     */
    Minute,
}
