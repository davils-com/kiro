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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter

internal class SceneryPainter(
    private val sky: Color,
    private val sun: Color,
    private val hills: List<Color>,
) : Painter() {
    override val intrinsicSize: Size = Size(width = 480f, height = 320f)

    override fun DrawScope.onDraw() {
        drawRect(color = sky)
        val center = Offset(x = size.width * 0.72f, y = size.height * 0.3f)
        drawCircle(color = sun, radius = size.minDimension * 0.14f, center = center)
        hills.forEachIndexed { index, color ->
            val top = size.height * (0.45f + index * 0.14f)
            val hill = Path()
            hill.moveTo(x = 0f, y = top + size.height * 0.1f)
            hill.quadraticTo(
                x1 = size.width * (0.25f + index * 0.2f),
                y1 = top - size.height * 0.12f,
                x2 = size.width,
                y2 = top,
            )
            hill.lineTo(x = size.width, y = size.height)
            hill.lineTo(x = 0f, y = size.height)
            hill.close()
            drawPath(path = hill, color = color)
        }
    }
}
