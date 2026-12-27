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

package com.davils.kiro.ui.data.gantt

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val FIRST_YEAR: Int = -9_999
private const val LAST_YEAR: Int = 99_999
private const val YEAR_END: Int = 31

internal object GanttDays {
    private val first: LocalDate = LocalDate(year = FIRST_YEAR, month = 1, day = 1)

    private val last: LocalDate = LocalDate(year = LAST_YEAR, month = 12, day = YEAR_END)

    fun nearest(date: LocalDate): LocalDate = date.coerceIn(minimumValue = first, maximumValue = last)

    fun shifted(date: LocalDate, days: Int): LocalDate? {
        val known = date.takeIf { day -> day == nearest(day) }
        val moved = known?.run { plus(days, DateTimeUnit.DAY) }
        return moved?.takeIf { day -> day == nearest(day) }
    }
}
