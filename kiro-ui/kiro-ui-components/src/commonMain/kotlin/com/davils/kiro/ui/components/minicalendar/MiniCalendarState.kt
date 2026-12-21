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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.calendar.today
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

private const val DEFAULT_DAYS: Int = 5

/**
 * The state of a [MiniCalendar]: the days it shows.
 *
 * @param initialStart the first day shown at first.
 * @param days the number of days shown side by side, at least one.
 * @since 1.0.0
 */
@Stable
public class MiniCalendarState(initialStart: LocalDate, days: Int = DEFAULT_DAYS) {
    /**
     * The number of days the calendar shows side by side.
     *
     * @since 1.0.0
     */
    public val days: Int = days.coerceAtLeast(minimumValue = 1)

    /**
     * The first day the calendar shows.
     *
     * @since 1.0.0
     */
    public var start: LocalDate by mutableStateOf(initialStart)
        private set

    /**
     * The last day the calendar shows.
     *
     * @since 1.0.0
     */
    public val end: LocalDate get() = start + DatePeriod(days = days - 1)

    /**
     * Shows the days that hold a day, by turning whole pages from the days shown now.
     *
     * @param date the day to show.
     * @since 1.0.0
     */
    public fun show(date: LocalDate) {
        val pages = start.daysUntil(date).floorDiv(days)
        start += DatePeriod(days = pages * days)
    }

    /**
     * Shows the days before the days shown now.
     *
     * @since 1.0.0
     */
    public fun showPrevious() {
        start += DatePeriod(days = -days)
    }

    /**
     * Shows the days after the days shown now.
     *
     * @since 1.0.0
     */
    public fun showNext() {
        start += DatePeriod(days = days)
    }

    override fun toString(): String = "MiniCalendarState(start=$start, days=$days)"
}

/**
 * Creates a [MiniCalendarState] and remembers it across recompositions.
 *
 * @param initialStart the first day shown at first; later changes of it are ignored.
 * @param days the number of days shown side by side, at least one.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberMiniCalendarState(initialStart: LocalDate = today(), days: Int = DEFAULT_DAYS): MiniCalendarState =
    remember(days) { MiniCalendarState(initialStart = initialStart, days = days) }
