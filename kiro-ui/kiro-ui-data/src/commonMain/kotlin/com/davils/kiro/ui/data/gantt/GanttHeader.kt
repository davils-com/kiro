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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

private const val MONTHS_IN_QUARTER: Int = 3

@Composable
internal fun GanttHeader(chart: GanttChart) {
    val style = chart.style
    val height = style.headerMinHeight
    val title: @Composable BoxScope.() -> Unit = {
        Text(text = style.sidebarTitle, style = style.headerStyle, color = style.headerColor, maxLines = 1)
    }
    if (chart.range == GanttRange.Daily) {
        GanttRowFrame(chart = chart, minHeight = height, side = {}, lines = Modifier) { Captions(chart = chart) }
    }
    GanttRowFrame(chart = chart, minHeight = height, side = title) { Units(chart = chart) }
    val hasMarks = chart.markers.isNotEmpty() || chart.today != null
    if (hasMarks) GanttRowFrame(chart = chart, minHeight = height, side = {}) { Marks(chart = chart) }
}

@Composable
private fun Captions(chart: GanttChart) {
    val timeline = chart.timeline
    val style = chart.style
    val months = chart.columns.value.mapTo(linkedSetOf()) { index -> timeline.slotStart(index).yearMonth }
    months.forEach { month ->
        key(month) {
            Text(
                text = style.captionText(month),
                modifier = Modifier
                    .layoutId(GanttPlace(x = timeline.xOf(month.firstDay)))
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
    chart.columns.value.forEach { index ->
        key(index) {
            Box(
                modifier = Modifier.layoutId(GanttPlace(x = index * timeline.unit)).width(timeline.unit.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelOf(chart = chart, slot = timeline.slotStart(index)),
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
    marks.filter { mark -> mark.first in chart.timeline }.forEach { [date, label] ->
        val color = style.todayColor.takeIf { date to label == today } ?: style.markerContent
        Text(
            text = label,
            modifier = Modifier
                .layoutId(GanttPlace(x = dayCenter(chart = chart, date = date)))
                .background(color = style.markerContainer, shape = style.markerShape)
                .padding(all = style.markerPadding),
            style = style.markerStyle,
            color = color,
            maxLines = 1,
        )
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
