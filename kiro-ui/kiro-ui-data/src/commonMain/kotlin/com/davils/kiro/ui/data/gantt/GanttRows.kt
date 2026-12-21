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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun GanttLineRow(line: GanttLine, chart: GanttChart, bar: @Composable BoxScope.(GanttFeature) -> Unit) {
    val style = chart.style
    GanttRowFrame(chart = chart, minHeight = style.rowMinHeight, side = {
        when (line) {
            is GanttLine.Group -> {
                Text(
                    text = line.name,
                    modifier = Modifier.semantics { heading() },
                    style = style.groupStyle,
                    color = style.groupColor,
                )
            }

            is GanttLine.Item -> {
                Text(text = line.feature.name, style = style.nameStyle, color = style.nameColor)
            }
        }
    }) {
        Box(modifier = Modifier.fillMaxSize().ganttLines(chart = chart), contentAlignment = Alignment.CenterStart) {
            if (line is GanttLine.Item) bar(line.feature)
        }
    }
}

@Composable
internal fun GanttRowFrame(
    chart: GanttChart,
    minHeight: Dp,
    side: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = chart.style
    val divider = style.divider
    val underline = Modifier.drawBehind {
        val y = size.height - divider.width.toPx() / 2
        drawLine(
            color = divider.color,
            start = Offset(x = 0f, y = y),
            end = Offset(x = size.width, y = y),
            strokeWidth = divider.width.toPx(),
        )
    }
    Row(modifier = Modifier.height(IntrinsicSize.Min).then(underline)) {
        Box(
            modifier = Modifier
                .width(style.sidebarWidth)
                .heightIn(min = minHeight)
                .padding(horizontal = style.cellPadding),
            contentAlignment = Alignment.CenterStart,
            content = side,
        )
        Box(modifier = Modifier.width(divider.width).fillMaxHeight().background(divider.color))
        TimelineCell(chart = chart, minHeight = minHeight, content = content)
    }
}

@Composable
private fun RowScope.TimelineCell(chart: GanttChart, minHeight: Dp, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .weight(weight = 1f, fill = true)
            .fillMaxHeight()
            .horizontalScroll(state = chart.scroll),
    ) {
        Box(
            modifier = Modifier.width(chart.timeline.width.dp).heightIn(min = minHeight).fillMaxHeight(),
            content = content,
        )
    }
}
