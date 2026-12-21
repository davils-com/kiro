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

import com.davils.kiro.translation.core.format.DateFields
import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.data.texts.DataTexts
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

private val short: DateStyle = DateStyle(fields = DateFields.YearMonth, length = DateLength.Short)

private val caption: DateStyle = DateStyle(fields = DateFields.YearMonth, length = DateLength.Long)

private val long: DateStyle = DateStyle(length = DateLength.Long)

internal class GanttTexts(private val formats: Formats) {
    fun day(date: LocalDate): String = formats.number(date.day.toLong())

    fun month(month: YearMonth): String = formats.date(date = month.firstDay, style = short)

    fun caption(month: YearMonth): String = formats.date(date = month.firstDay, style = caption)

    fun quarter(quarter: Int, year: Int): String =
        DataTexts.gantt.quarter(quarter = quarter.toLong(), year = year.toString()).text(formats)

    fun dates(start: LocalDate, end: LocalDate): String {
        val first = formats.date(date = start, style = long)
        val last = formats.date(date = end, style = long)
        return first.takeIf { start == end } ?: DataTexts.gantt.dates(start = first, end = last).text(formats)
    }

    override fun equals(other: Any?): Boolean = other is GanttTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
