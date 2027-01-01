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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.UnderlineLook
import kotlin.math.roundToInt

private const val DASHES: Int = 2

private const val X_HEIGHT: Float = 0.33f

internal class RulePainter(private val metrics: CellMetrics) {
    private val line: Float = metrics.line.toFloat()

    private val under: Float = minOf(a = metrics.baseline + line * 2, b = metrics.height - line)

    private val dash: Float = metrics.width / (DASHES * 2)

    fun DrawScope.rules(run: ScreenRun, color: Color, tint: Color?) {
        val left = metrics.left(run.column)
        val width = metrics.left(run.end) - left
        val look = run.look
        if (look.isOverlined) straight(color = color, left = left, top = 0f, width = width)
        if (look.isStruck) straight(color = color, left = left, top = struck(), width = width)
        val own = tint ?: look.underlineColor.takeOrElse { color }
        look.underline?.let { kind -> underline(kind = kind, color = own, left = left, width = width) }
    }

    fun DrawScope.underline(kind: UnderlineLook, color: Color, left: Float, width: Float) {
        when (kind) {
            UnderlineLook.Straight -> straight(color = color, left = left, top = under, width = width)
            UnderlineLook.Double -> twice(color = color, left = left, width = width)
            UnderlineLook.Curly -> wave(color = color, left = left, width = width)
            UnderlineLook.Dotted -> dashed(color = color, left = left, width = width, part = line)
            UnderlineLook.Dashed -> dashed(color = color, left = left, width = width, part = dash)
        }
    }

    private fun DrawScope.twice(color: Color, left: Float, width: Float) {
        val upper = minOf(a = under, b = metrics.height - line * 3)
        straight(color = color, left = left, top = upper, width = width)
        straight(color = color, left = left, top = upper + line * 2, width = width)
    }

    private fun struck(): Float = (metrics.baseline * (1 - X_HEIGHT)).roundToInt().toFloat()

    private fun DrawScope.straight(color: Color, left: Float, top: Float, width: Float) {
        drawRect(color = color, topLeft = Offset(x = left, y = top), size = Size(width = width, height = line))
    }

    private fun DrawScope.dashed(color: Color, left: Float, width: Float, part: Float) {
        val middle = under + line / 2
        drawLine(
            color = color,
            start = Offset(x = left, y = middle),
            end = Offset(x = left + width, y = middle),
            strokeWidth = line,
            pathEffect = PathEffect.dashPathEffect(intervals = floatArrayOf(part, part)),
        )
    }

    private fun DrawScope.wave(color: Color, left: Float, width: Float) {
        val height = line * 2
        val middle = minOf(a = under + line / 2, b = metrics.height - height / 2 - line / 2)
        val half = metrics.width / 2
        val path = Path()
        path.moveTo(x = left, y = middle)
        repeat((width / half).roundToInt()) { index ->
            val from = left + index * half
            val turn = height.takeIf { index % 2 != 0 } ?: -height
            path.quadraticTo(x1 = from + half / 2, y1 = middle + turn, x2 = from + half, y2 = middle)
        }
        drawPath(path = path, color = color, style = Stroke(width = line, cap = StrokeCap.Round))
    }
}
