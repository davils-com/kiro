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

import androidx.compose.ui.input.key.Key
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private val steps: Map<Key, Int> = mapOf(Key.DirectionRight to 1, Key.DirectionLeft to -1)

internal class MiniCalendarWindow(
    start: LocalDate,
    days: Int,
    private val min: LocalDate?,
    private val max: LocalDate?,
) {
    val dates: List<LocalDate> = List(days) { day -> start + DatePeriod(days = day) }

    val isBefore: Boolean get() = min == null || dates.first() > min

    val isAfter: Boolean get() = max == null || dates.last() < max

    fun isEnabled(date: LocalDate): Boolean = (min == null || date >= min) && (max == null || date <= max)

    fun tabbable(candidates: List<LocalDate?>): LocalDate? {
        val shown = candidates.firstOrNull { date -> date != null && date in dates && isEnabled(date) }
        return shown ?: dates.firstOrNull(::isEnabled)
    }

    fun target(key: Key, date: LocalDate, isReversed: Boolean): LocalDate? {
        val edges = mapOf(Key.MoveHome to dates.firstOrNull(::isEnabled), Key.MoveEnd to dates.lastOrNull(::isEnabled))
        val step = steps[key]?.let { amount -> (-amount).takeIf { isReversed } ?: amount }
        val moved = step?.let { amount -> date + DatePeriod(days = amount) }
        return (moved ?: edges[key])?.takeIf(::isEnabled)
    }
}
