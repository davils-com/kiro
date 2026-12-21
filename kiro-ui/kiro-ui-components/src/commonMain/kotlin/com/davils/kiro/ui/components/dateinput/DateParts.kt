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

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number

private const val MONTHS: Int = 12
private const val LONGEST_MONTH: Int = 31
private const val LEAP_YEAR: Int = 2000
private const val FIRST_YEAR: Int = 1000
private const val LAST_YEAR: Int = 9999
private const val LAST_HOUR: Int = 23
private const val LAST_MINUTE: Int = 59

internal class DateParts(private val values: Map<DateSegment, Int> = emptyMap()) {
    operator fun get(segment: DateSegment): Int? = values[segment]

    fun with(segment: DateSegment, value: Int?, isFinal: Boolean): DateParts {
        val changed = value?.let { number -> values + (segment to number) } ?: values - segment
        return DateParts(settled(values = changed, isExact = isFinal))
    }

    fun stepped(segment: DateSegment, count: Int, origin: LocalDateTime): DateParts {
        val current = values[segment] ?: return with(segment = segment, value = partOf(origin, segment), isFinal = true)
        val range = rangeOf(segment)
        val size = range.last - range.first + 1
        val wrapped = range.first + (current - range.first + count).mod(size)
        val next = (current + count).coerceIn(range).takeIf { segment == DateSegment.Year } ?: wrapped
        return with(segment = segment, value = next, isFinal = true)
    }

    fun rangeOf(segment: DateSegment): IntRange = when (segment) {
        DateSegment.Day -> 1..daysOf(values = values, isExact = true)
        DateSegment.Month -> 1..MONTHS
        DateSegment.Year -> 1..LAST_YEAR
        DateSegment.Hour -> 0..LAST_HOUR
        DateSegment.Minute -> 0..LAST_MINUTE
    }

    fun typingRangeOf(segment: DateSegment): IntRange {
        if (segment == DateSegment.Day) return 1..LONGEST_MONTH
        return rangeOf(segment)
    }

    fun isComplete(segments: List<DateSegment>): Boolean {
        val year = values[DateSegment.Year] ?: return false
        return year >= FIRST_YEAR && segments.all { segment -> segment in values }
    }

    fun value(segments: List<DateSegment>): LocalDateTime? {
        val longest = daysOf(values = values, isExact = true)
        val day = values[DateSegment.Day]?.takeIf { number -> isComplete(segments) && number <= longest } ?: return null
        return LocalDateTime(
            year = values.getValue(DateSegment.Year),
            month = values.getValue(DateSegment.Month),
            day = day,
            hour = values[DateSegment.Hour] ?: 0,
            minute = values[DateSegment.Minute] ?: 0,
        )
    }

    override fun equals(other: Any?): Boolean = other is DateParts && values == other.values

    override fun hashCode(): Int = values.hashCode()

    override fun toString(): String = "DateParts(filled=${values.size})"

    companion object {
        fun of(value: LocalDateTime?, segments: List<DateSegment>): DateParts {
            if (value == null) return DateParts()
            return DateParts(segments.associateWith { segment -> partOf(value, segment) })
        }

        private fun partOf(value: LocalDateTime, segment: DateSegment): Int = when (segment) {
            DateSegment.Day -> value.day
            DateSegment.Month -> value.month.number
            DateSegment.Year -> value.year
            DateSegment.Hour -> value.hour
            DateSegment.Minute -> value.minute
        }

        private fun settled(values: Map<DateSegment, Int>, isExact: Boolean): Map<DateSegment, Int> {
            val day = values[DateSegment.Day] ?: return values
            val longest = daysOf(values = values, isExact = isExact)
            return values + (DateSegment.Day to minOf(a = day, b = longest))
        }

        private fun daysOf(values: Map<DateSegment, Int>, isExact: Boolean): Int {
            val month = values[DateSegment.Month] ?: return LONGEST_MONTH
            val year = values[DateSegment.Year]?.takeIf { isExact } ?: LEAP_YEAR
            return YearMonth(year = year, month = month).lastDay.day
        }
    }
}
