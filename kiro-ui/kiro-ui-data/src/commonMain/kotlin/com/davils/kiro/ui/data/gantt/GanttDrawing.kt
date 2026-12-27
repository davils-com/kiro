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

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate

internal fun Modifier.ganttLines(chart: GanttChart): Modifier = drawBehind {
    val timeline = chart.timeline
    val style = chart.style
    chart.columns.value.filter { index -> index > 0 }.forEach { index ->
        vertical(chart = chart, x = index * timeline.unit, color = style.grid.color, width = style.grid.width)
    }
    chart.markers.forEach { marker -> day(chart = chart, date = marker.date, color = style.markerColor) }
    chart.today?.let { today -> day(chart = chart, date = today, color = style.todayColor) }
}

internal fun dayCenter(chart: GanttChart, date: LocalDate): Float =
    chart.timeline.xOf(date) + chart.timeline.dayWidth(date) / 2

private fun DrawScope.day(chart: GanttChart, date: LocalDate, color: Color) {
    if (date !in chart.timeline) return
    vertical(chart = chart, x = dayCenter(chart = chart, date = date), color = color, width = chart.style.todayWidth)
}

private fun DrawScope.vertical(chart: GanttChart, x: Float, color: Color, width: Dp) {
    val point = x.dp.toPx()
    val shown = (size.width - point).takeIf { chart.isRtl } ?: point
    drawLine(
        color = color,
        start = Offset(x = shown, y = 0f),
        end = Offset(x = shown, y = size.height),
        strokeWidth = width.toPx(),
    )
}
