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

package com.davils.kiro.gallery.demo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import com.davils.kiro.ui.core.color.Colors

private const val WIDTH: Float = 1600f
private const val HEIGHT: Float = 900f
private const val SUN: Float = 0.14f
private const val RISE: Float = 0.35f

internal class GeneratedPicture(private val colors: Colors) : Painter() {
    override val intrinsicSize: Size = Size(width = WIDTH, height = HEIGHT)

    override fun DrawScope.onDraw() {
        drawRect(color = colors.chart.second)
        drawCircle(color = colors.status.warning.solid, radius = size.height * SUN, center = at(x = 0.72f, y = 0.32f))
        drawPath(path = hill(from = 0.55f, peak = 0.3f, to = 0.7f), color = colors.chart.fourth)
        drawPath(path = hill(from = 0.75f, peak = 0.7f, to = 0.6f), color = colors.chart.first)
    }

    private fun DrawScope.at(x: Float, y: Float): Offset = Offset(x = size.width * x, y = size.height * y)

    private fun DrawScope.hill(from: Float, peak: Float, to: Float): Path = Path().apply {
        moveTo(x = 0f, y = size.height)
        lineTo(x = 0f, y = size.height * from)
        quadraticTo(x1 = size.width * peak, y1 = size.height * (from - RISE), x2 = size.width, y2 = size.height * to)
        lineTo(x = size.width, y = size.height)
        close()
    }
}
