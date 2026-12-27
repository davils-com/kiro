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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.format.DateFields
import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.math.absoluteValue

private const val TWO_DIGITS: Int = 2

private const val CENTURY: Int = 100

private const val WEEKDAY: String = "ccc"

private val MONTHS: Map<DateLength, String> =
    mapOf(DateLength.Long to "MMMM", DateLength.Medium to "MMM", DateLength.Short to "M")

private val WEEKDAY_FORMS: List<String> = listOf("w", "a", "s", "n")

private val WIDTHS: Map<Int, String> = mapOf(4 to "w", 5 to "n", 6 to "s")

internal class DateFormatter(private val data: LocaleData, private val symbols: NumberSymbols) {
    private val fields: Map<Char, (date: LocalDate, width: Int) -> String> = mapOf(
        'y' to ::yearOf,
        'M' to { date, width -> monthOf(date = date, width = width, form = "f") },
        'L' to { date, width -> monthOf(date = date, width = width, form = "s") },
        'd' to { date, width -> digits(value = date.day, width = width) },
        'E' to { date, width -> weekdayOf(date = date, width = width, form = "f") },
        'c' to { date, width -> weekdayOf(date = date, width = width, form = "s") },
        'G' to { _, _ -> data.find("d.era").orEmpty() },
    )

    fun date(date: LocalDate, style: DateStyle): String {
        val pattern = patternOf(style)
        return pattern.write { letter, width -> fields.getValue(letter)(date, width) }
    }

    fun joined(date: String, time: String, length: DateLength): String {
        val pattern = data.find("dt.${length.name.lowercase()}") ?: "{1} {0}"
        val text = DatePattern.parse(pattern).write { letter, width -> letter.toString().repeat(width) }
        return Placeholders.fill(pattern = text, first = time, second = date)
    }

    private fun patternOf(style: DateStyle): DatePattern {
        val isLong = style.length == DateLength.Long
        val found = textOf(style = style, month = MONTHS.getValue(style.length))
        val pattern = DatePattern.parse(found ?: "y-MM-dd")
        val isSpelledOut = isLong && style.fields != DateFields.YearMonthDay
        return pattern.spelledOut().takeIf { isSpelledOut } ?: pattern
    }

    private fun textOf(style: DateStyle, month: String): String? = when (style.fields) {
        DateFields.YearMonthDay -> data.find("d.fmt.${style.length.name.lowercase()}")
        DateFields.YearMonthDayWeekday -> fullOf(style.length) ?: available("y${month}Ed")
        DateFields.MonthDay -> available("${month}d")
        DateFields.MonthDayWeekday -> available("${month}Ed")
        DateFields.DayWeekday -> available("Ed")
        DateFields.Weekday -> WEEKDAY
        DateFields.YearMonth -> available("y$month")
    }

    private fun fullOf(length: DateLength): String? = data.find("d.fmt.full").takeIf { length == DateLength.Long }

    private fun available(skeleton: String): String? =
        data.find("d.av.$skeleton") ?: data.find("d.av.${skeleton.replace(oldValue = "MMMM", newValue = "MMM")}")

    private fun yearOf(date: LocalDate, width: Int): String {
        val years = date.year.absoluteValue
        val shown = (years % CENTURY).takeIf { width == TWO_DIGITS } ?: years
        val sign = symbols.affix("-").takeIf { date.year < 0 }
        return sign.orEmpty() + digits(value = shown, width = width)
    }

    private fun monthOf(date: LocalDate, width: Int, form: String): String {
        val month = date.month.number
        if (width <= TWO_DIGITS) return digits(value = month, width = width)
        val names = data.items("d.mon.$form.${WIDTHS[width] ?: "a"}")
        return names.getOrNull(month - 1) ?: digits(value = month, width = 1)
    }

    fun weekday(day: DayOfWeek, length: Int): String {
        val forms = WEEKDAY_FORMS.map { form -> data.items("d.day.s.$form") }.filter(List<String>::isNotEmpty)
        val fitting = forms.firstOrNull { names -> names.all { name -> name.length <= length } }
        val names = fitting ?: forms.lastOrNull() ?: return day.name.take(length)
        return names[indexOf(day)]
    }

    private fun indexOf(day: DayOfWeek): Int = (day.ordinal + 1) % DayOfWeek.entries.size

    private fun weekdayOf(date: LocalDate, width: Int, form: String): String {
        val names = data.items("d.day.$form.${WIDTHS[width] ?: "a"}")
        return names.getOrNull(indexOf(date.dayOfWeek)).orEmpty()
    }

    private fun digits(value: Int, width: Int): String =
        symbols.localized(value.toString().padStart(length = width, padChar = '0'))
}
