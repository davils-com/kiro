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
 * Which parts of a date are shown.
 *
 * @since 1.0.0
 */
public enum class DateFields {
    /**
     * The day, the month and the year.
     *
     * @since 1.0.0
     */
    YearMonthDay,

    /**
     * The weekday, the day, the month and the year.
     *
     * @since 1.0.0
     */
    YearMonthDayWeekday,

    /**
     * The day and the month.
     *
     * @since 1.0.0
     */
    MonthDay,

    /**
     * The weekday, the day and the month.
     *
     * @since 1.0.0
     */
    MonthDayWeekday,

    /**
     * The weekday and the day of the month.
     *
     * @since 1.0.0
     */
    DayWeekday,

    /**
     * The weekday.
     *
     * @since 1.0.0
     */
    Weekday,

    /**
     * The month and the year.
     *
     * @since 1.0.0
     */
    YearMonth,
}
