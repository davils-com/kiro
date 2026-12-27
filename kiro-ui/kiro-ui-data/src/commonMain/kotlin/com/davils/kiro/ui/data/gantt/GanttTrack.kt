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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.layout.drawableLength
import kotlin.math.roundToLong

@Composable
internal fun GanttTrack(chart: GanttChart, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val width = chart.timeline.width.dp
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val shown = measurables.map { child -> child.measure(Constraints(maxHeight = constraints.maxHeight)) }
        val tallest = shown.maxOfOrNull { child -> child.height } ?: 0
        val height = maxOf(a = tallest, b = constraints.minHeight)
        layout(width = drawableLength(width.toPx().roundToLong()), height = height) {
            shown.forEachIndexed { index, child ->
                val x = placeOf(measurables[index]).x.dp.roundToPx()
                child.placeRelative(x = x, y = (height - child.height) / 2)
            }
        }
    }
}

internal fun Modifier.sizedAs(width: Dp, height: Dp): Modifier = layout { measurable, _ ->
    val content = measurable.measure(Constraints())
    layout(width = drawableLength(width.toPx().roundToLong()), height = height.roundToPx()) {
        content.place(x = 0, y = 0)
    }
}

private fun placeOf(child: Measurable): GanttPlace = child.layoutId as? GanttPlace ?: GanttPlace(x = 0f)
