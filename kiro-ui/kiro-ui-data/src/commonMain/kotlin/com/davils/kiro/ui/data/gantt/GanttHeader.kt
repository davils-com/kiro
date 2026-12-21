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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

private const val MONTHS_IN_QUARTER: Int = 3

@Composable
internal fun GanttHeader(chart: GanttChart) {
    val style = chart.style
    val title: @Composable BoxScope.() -> Unit = {
        Text(text = style.sidebarTitle, style = style.headerStyle, color = style.headerColor, maxLines = 1)
    }
    if (chart.range == GanttRange.Daily) {
        GanttRowFrame(chart = chart, minHeight = style.headerMinHeight, side = {}) { Captions(chart = chart) }
    }
    GanttRowFrame(chart = chart, minHeight = style.headerMinHeight, side = title) { Units(chart = chart) }
    val hasMarks = chart.markers.isNotEmpty() || chart.today != null
    if (hasMarks) GanttRowFrame(chart = chart, minHeight = style.headerMinHeight, side = {}) { Marks(chart = chart) }
}

@Composable
private fun Captions(chart: GanttChart) {
    val timeline = chart.timeline
    val style = chart.style
    val months = timeline.slots.map(LocalDate::yearMonth).distinct()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        months.forEach { month ->
            val start = maxOf(a = month.firstDay, b = timeline.slots.first())
            Text(
                text = style.captionText(month),
                modifier = Modifier
                    .offset(x = timeline.xOf(start).dp)
                    .padding(horizontal = style.cellPadding),
                style = style.captionStyle,
                color = style.captionColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Units(chart: GanttChart) {
    val timeline = chart.timeline
    val style = chart.style
    Box(modifier = Modifier.fillMaxSize().ganttLines(chart = chart), contentAlignment = Alignment.CenterStart) {
        timeline.slots.forEachIndexed { index, slot ->
            Box(
                modifier = Modifier.offset(x = (index * timeline.unit).dp).width(timeline.unit.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelOf(chart = chart, slot = slot),
                    modifier = Modifier.wrapContentWidth(unbounded = true),
                    style = style.headerStyle,
                    color = style.headerColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun Marks(chart: GanttChart) {
    val style = chart.style
    val today = chart.today?.let { date -> date to style.todayLabel }
    val marks = chart.markers.map { marker -> marker.date to marker.label } + listOfNotNull(today)
    Box(modifier = Modifier.fillMaxSize().ganttLines(chart = chart), contentAlignment = Alignment.CenterStart) {
        marks.forEach { (date, label) ->
            val color = style.todayColor.takeIf { date to label == today } ?: style.markerContent
            Text(
                text = label,
                modifier = Modifier
                    .offset(x = dayCenter(chart = chart, date = date).dp)
                    .background(color = style.markerContainer, shape = style.markerShape)
                    .padding(all = style.markerPadding),
                style = style.markerStyle,
                color = color,
                maxLines = 1,
            )
        }
    }
}

private fun labelOf(chart: GanttChart, slot: LocalDate): String {
    val style = chart.style
    return when (chart.range) {
        GanttRange.Daily -> style.dayText(slot)
        GanttRange.Monthly -> style.monthText(slot.yearMonth)
        GanttRange.Quarterly -> style.quarterText(slot.month.ordinal / MONTHS_IN_QUARTER + 1, slot.year)
    }
}
