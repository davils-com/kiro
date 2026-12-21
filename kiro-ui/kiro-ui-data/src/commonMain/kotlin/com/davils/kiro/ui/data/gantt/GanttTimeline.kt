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

internal class GanttTimeline(
    private val range: GanttRange,
    private val start: LocalDate,
    val count: Int,
    val unit: Float,
) {
    val width: Float get() = count * unit

    val slots: List<LocalDate> get() = (0 until count).map(::slotStart)

    fun slotStart(index: Int): LocalDate = when (range) {
        GanttRange.Daily -> start.plus(index, DateTimeUnit.DAY)
        GanttRange.Monthly -> start.plus(index, DateTimeUnit.MONTH)
        GanttRange.Quarterly -> start.plus(index * QUARTER, DateTimeUnit.MONTH)
    }

    fun xOf(date: LocalDate): Float {
        val index = slotOf(date)
        val from = slotStart(index)
        val days = from.daysUntil(slotStart(index + 1))
        return unit * (index + from.daysUntil(date).toFloat() / days)
    }

    fun dayWidth(date: LocalDate): Float = xOf(date.plus(1, DateTimeUnit.DAY)) - xOf(date)

    fun dateAt(x: Float): LocalDate {
        val last = (count - 1).coerceAtLeast(minimumValue = 0)
        val slot = floor(x / unit).toInt()
        val index = slot.coerceIn(minimumValue = 0, maximumValue = last)
        val from = slotStart(index)
        val days = from.daysUntil(slotStart(index + 1))
        val day = ((x / unit - index) * days).toInt().coerceIn(minimumValue = 0, maximumValue = days - 1)
        return from.plus(day, DateTimeUnit.DAY)
    }

    private fun slotOf(date: LocalDate): Int = when (range) {
        GanttRange.Daily -> start.daysUntil(date)
        GanttRange.Monthly -> start.monthsUntil(date)
        GanttRange.Quarterly -> start.monthsUntil(date).floorDiv(QUARTER)
    }

    companion object {
        fun of(range: GanttRange, dates: List<LocalDate>, unit: Float): GanttTimeline {
            val empty = GanttTimeline(range = range, start = LocalDate.fromEpochDays(0), count = 0, unit = unit)
            val first = dates.minOrNull() ?: return empty
            val last = dates.max()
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
