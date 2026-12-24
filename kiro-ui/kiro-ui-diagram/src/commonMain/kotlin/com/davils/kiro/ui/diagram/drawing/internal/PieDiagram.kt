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

package com.davils.kiro.ui.diagram.drawing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.davils.kiro.ui.components.chart.ChartConfig
import com.davils.kiro.ui.components.chart.ChartContainer
import com.davils.kiro.ui.components.chart.ChartKey
import com.davils.kiro.ui.components.chart.ChartPoint
import com.davils.kiro.ui.components.chart.ChartSeries
import com.davils.kiro.ui.components.chart.PieChart
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.speech.internal.PieTexts
import com.davils.kiro.ui.diagram.theme
import com.davils.kiro.ui.diagram.view.DiagramStyle

private val value: ChartKey = ChartKey("value")
private const val GAP_ANGLE: Float = 2f
private const val FADE: Float = 0.35f

@Composable
internal fun PieDiagram(model: PieModel, style: DiagramStyle, modifier: Modifier = Modifier) {
    val texts = PieTexts(formats = LocalFormats.current, model = model)
    val colors = sliceColors(model.slices.size)
    val points = model.slices.mapIndexed { index, slice ->
        ChartPoint(label = slice.label, values = mapOf(value to slice.value), key = ChartKey(index.toString()))
    }
    val series = points.zip(colors) { point, color -> ChartSeries(key = point.key, label = point.label, color = color) }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(style.spacing.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val sized = Modifier.size(style.spacing.labelWidth)
        ChartContainer(config = ChartConfig(series), modifier = sized, aspectRatio = null) {
            PieChart(data = points, key = value, paddingAngle = GAP_ANGLE.takeIf { points.size > 1 } ?: 0f)
        }
        Column(verticalArrangement = Arrangement.spacedBy(style.spacing.padding / 2)) {
            model.slices.forEachIndexed { index, slice ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.spacing.padding / 2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.size(theme.spacing(steps = 3f)).background(colors[index]))
                    BasicText(text = texts.of(slice), style = style.labelStyle.copy(color = style.line.labelColor))
                }
            }
        }
    }
}

@Composable
private fun sliceColors(count: Int): List<Color> {
    val chart = theme.colors.chart
    val palette = listOf(chart.first, chart.second, chart.third, chart.fourth, chart.fifth)
    return List(count) { index ->
        val turn = (index / palette.size).coerceAtMost(2)
        lerp(start = palette[index % palette.size], stop = theme.colors.surface.canvas, fraction = turn * FADE)
    }
}
