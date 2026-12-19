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

package com.davils.kiro.ui.components.calendar

import com.davils.kiro.translation.core.format.DateFields
import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

private val caption: DateStyle = DateStyle(fields = DateFields.YearMonth, length = DateLength.Long)

private val full: DateStyle = DateStyle(fields = DateFields.YearMonthDayWeekday, length = DateLength.Long)

private val long: DateStyle = DateStyle(length = DateLength.Long)

private const val WEEKDAY_LENGTH: Int = 2

internal class LocalizedCalendarFormatter(private val formats: Formats) : CalendarFormatter {
    override fun caption(month: YearMonth): String = formats.date(date = month.firstDay, style = caption)

    override fun weekday(day: DayOfWeek): String = formats.weekday(day = day, length = WEEKDAY_LENGTH)

    override fun day(date: LocalDate): String = formats.date(date = date, style = full)

    override fun dayOfMonth(date: LocalDate): String = weekNumber(date.day)

    override fun weekNumber(number: Int): String = formats.number(number.toLong())

    override fun date(date: LocalDate): String = formats.date(date = date, style = long)

    override fun previousMonth(): String = ComponentTexts.calendar.previousMonth.text(formats)

    override fun nextMonth(): String = ComponentTexts.calendar.nextMonth.text(formats)
}
