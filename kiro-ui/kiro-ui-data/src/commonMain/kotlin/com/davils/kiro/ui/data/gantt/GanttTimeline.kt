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
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import kotlin.math.floor

private const val QUARTER: Int = 3
private const val PADDED: Int = 3
private const val COLUMNS: Int = 5_000
private const val PIXELS: Float = 16_000_000f

internal class GanttTimeline(
    private val range: GanttRange,
    private val start: LocalDate,
    val count: Int,
    val unit: Float,
) {
    private val end: LocalDate = slotStart(count)

    private val last: LocalDate = maxOf(a = start, b = end.minus(1, DateTimeUnit.DAY))

    val width: Float get() = count * unit

    val slots: List<LocalDate> get() = (0 until count).map(::slotStart)

    fun slotStart(index: Int): LocalDate = when (range) {
        GanttRange.Daily -> start.plus(index, DateTimeUnit.DAY)
        GanttRange.Monthly -> start.plus(index, DateTimeUnit.MONTH)
        GanttRange.Quarterly -> start.plus(index * QUARTER, DateTimeUnit.MONTH)
    }

    operator fun contains(date: LocalDate): Boolean = date in start..last

    fun nearest(date: LocalDate): LocalDate = date.coerceIn(minimumValue = start, maximumValue = last)

    fun xOf(date: LocalDate): Float {
        val shown = date.coerceIn(minimumValue = start, maximumValue = end)
        val index = slotOf(shown)
        val from = slotStart(index)
        val days = from.daysUntil(slotStart(index + 1))
        return (unit * (index + from.daysUntil(shown).toDouble() / days)).toFloat()
    }

    fun endOf(date: LocalDate): Float = xOf(minOf(a = date, b = last).plus(1, DateTimeUnit.DAY))

    fun dayWidth(date: LocalDate): Float = endOf(date) - xOf(date)

    fun dateAt(x: Float): LocalDate {
        val slot = floor(x / unit).toInt()
        val index = slot.coerceIn(minimumValue = 0, maximumValue = (count - 1).coerceAtLeast(minimumValue = 0))
        val from = slotStart(index)
        val days = from.daysUntil(slotStart(index + 1))
        val day = ((x / unit - index) * days).toInt().coerceIn(minimumValue = 0, maximumValue = days - 1)
        return from.plus(day, DateTimeUnit.DAY)
    }

    fun columnsBetween(first: Float, last: Float): IntRange {
        val from = floor(first / unit).toInt()
        val to = floor(last / unit).toInt()
        return maxOf(a = from, b = 0)..minOf(a = to, b = count - 1)
    }

    private fun around(date: LocalDate, limit: Int): GanttTimeline {
        val middle = slotOf(nearest(date)) - limit / 2
        val first = middle.coerceIn(minimumValue = 0, maximumValue = count - limit)
        return GanttTimeline(range = range, start = slotStart(first), count = limit, unit = unit)
    }

    private fun slotOf(date: LocalDate): Int = when (range) {
        GanttRange.Daily -> start.daysUntil(date)
        GanttRange.Monthly -> start.monthsUntil(date)
        GanttRange.Quarterly -> start.monthsUntil(date).floorDiv(QUARTER)
    }

    companion object {
        fun of(
            range: GanttRange,
            dates: List<LocalDate>,
            unit: Float,
            anchor: LocalDate? = null,
            density: Float = 1f,
        ): GanttTimeline {
            val empty = GanttTimeline(range = range, start = LocalDate.fromEpochDays(0), count = 0, unit = unit)
            val days = dates.map(GanttDays::nearest).sorted()
            val middle = days.getOrNull(days.size / 2) ?: return empty
            val whole = whole(range = range, first = days.first(), last = days.last(), unit = unit)
            val room = (PIXELS / (unit * density)).toInt()
            val limit = room.coerceIn(minimumValue = 1, maximumValue = COLUMNS)
            return whole.takeIf { line -> line.count <= limit } ?: whole.around(date = anchor ?: middle, limit = limit)
        }

        private fun whole(range: GanttRange, first: LocalDate, last: LocalDate, unit: Float): GanttTimeline {
            val start = startOf(range = range, date = first)
            val end = startOf(range = range, date = last)
            val count = when (range) {
                GanttRange.Daily -> start.daysUntil(last.yearMonth.lastDay) + 1
                GanttRange.Monthly -> start.monthsUntil(end) + PADDED
                GanttRange.Quarterly -> start.monthsUntil(end) / QUARTER + PADDED
            }
            return GanttTimeline(range = range, start = start, count = count, unit = unit)
        }

        private fun startOf(range: GanttRange, date: LocalDate): LocalDate {
            val month = date.yearMonth.firstDay
            val quarter = month.minus(month.month.ordinal % QUARTER, DateTimeUnit.MONTH)
            return when (range) {
                GanttRange.Daily -> month
                GanttRange.Monthly -> month.minus(1, DateTimeUnit.MONTH)
                GanttRange.Quarterly -> quarter.minus(QUARTER, DateTimeUnit.MONTH)
            }
        }
    }
}
