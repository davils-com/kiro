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
 * The unit of a relative time.
 *
 * @property id the name of the unit in CLDR and in a message, such as `day`.
 * @since 1.0.0
 */
public enum class RelativeUnit(public val id: String) {
    /**
     * Seconds.
     *
     * @since 1.0.0
     */
    Second("second"),

    /**
     * Minutes.
     *
     * @since 1.0.0
     */
    Minute("minute"),

    /**
     * Hours.
     *
     * @since 1.0.0
     */
    Hour("hour"),

    /**
     * Days.
     *
     * @since 1.0.0
     */
    Day("day"),

    /**
     * Weeks.
     *
     * @since 1.0.0
     */
    Week("week"),

    /**
     * Months.
     *
     * @since 1.0.0
     */
    Month("month"),

    /**
     * Quarters.
     *
     * @since 1.0.0
     */
    Quarter("quarter"),

    /**
     * Years.
     *
     * @since 1.0.0
     */
    Year("year"),
}
