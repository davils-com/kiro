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
    val hasWholeYear: Boolean get() = values[DateSegment.Year]?.let { year -> year >= FIRST_YEAR } == true

    operator fun get(segment: DateSegment): Int? = values[segment]

    fun with(segment: DateSegment, value: Int?): DateParts {
        val changed = value?.let { number -> values + (segment to number) } ?: values - segment
        return DateParts(changed)
    }

    fun put(segment: DateSegment, value: Int): DateParts {
        val changed = values + (segment to value)
        val day = changed[DateSegment.Day] ?: return DateParts(changed)
        return DateParts(changed + (DateSegment.Day to minOf(a = day, b = daysOf(changed))))
    }

    fun stepped(segment: DateSegment, count: Int, origin: LocalDateTime): DateParts {
        val range = rangeOf(segment)
        val current = values[segment]?.coerceIn(range) ?: return put(segment = segment, value = partOf(origin, segment))
        val size = range.last - range.first + 1
        val wrapped = range.first + (current - range.first + count).mod(size)
        val next = (current + count).coerceIn(range).takeIf { segment == DateSegment.Year } ?: wrapped
        return put(segment = segment, value = next)
    }

    fun rangeOf(segment: DateSegment): IntRange = when (segment) {
        DateSegment.Day -> 1..daysOf(values)
        DateSegment.Month -> 1..MONTHS
        DateSegment.Year -> 1..LAST_YEAR
        DateSegment.Hour -> 0..LAST_HOUR
        DateSegment.Minute -> 0..LAST_MINUTE
    }

    fun typingRangeOf(segment: DateSegment): IntRange {
        if (segment == DateSegment.Day) return 1..LONGEST_MONTH
        return rangeOf(segment)
    }

    fun isFilled(segments: List<DateSegment>): Boolean = segments.all { segment -> segment in values }

    fun isComplete(segments: List<DateSegment>): Boolean = isFilled(segments) && hasWholeYear

    fun value(segments: List<DateSegment>): LocalDateTime? {
        val isInside = values.all { (segment, number) -> number in rangeOf(segment) }
        if (!isInside || !isComplete(segments)) return null
        return LocalDateTime(
            year = values.getValue(DateSegment.Year),
            month = values.getValue(DateSegment.Month),
            day = values.getValue(DateSegment.Day),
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

        private fun daysOf(values: Map<DateSegment, Int>): Int {
            val month = values[DateSegment.Month]?.takeIf { number -> number in 1..MONTHS } ?: return LONGEST_MONTH
            val year = values[DateSegment.Year] ?: LEAP_YEAR
            return YearMonth(year = year, month = month).lastDay.day
        }
    }
}
