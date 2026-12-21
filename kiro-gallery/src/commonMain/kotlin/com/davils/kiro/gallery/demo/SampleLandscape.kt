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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import com.davils.kiro.gallery.theme

private const val WIDTH: Float = 1600f
private const val HEIGHT: Float = 1000f
private const val SUN_X: Float = 0.72f
private const val SUN_Y: Float = 0.3f
private const val SUN_RADIUS: Float = 0.11f
private const val FAR_RIDGE: String = "0.62 0.5 0.58 0.44 0.55 0.6 0.5 0.57 0.66"
private const val NEAR_RIDGE: String = "0.8 0.72 0.78 0.84 0.7 0.74 0.82 0.76 0.86"

internal class SampleLandscape(private val sky: Color, private val sun: Color, private val hills: Pair<Color, Color>) :
    Painter() {
    override val intrinsicSize: Size = Size(width = WIDTH, height = HEIGHT)

    override fun DrawScope.onDraw() {
        drawRect(color = sky)
        drawCircle(
            color = sun,
            radius = size.minDimension * SUN_RADIUS,
            center = Offset(x = size.width * SUN_X, y = size.height * SUN_Y),
        )
        drawPath(path = ridgeOf(heights = FAR_RIDGE), color = hills.first)
        drawPath(path = ridgeOf(heights = NEAR_RIDGE), color = hills.second)
    }

    private fun DrawScope.ridgeOf(heights: String): Path {
        val points = heights.split(' ').map(String::toFloat)
        val step = size.width / (points.size - 1)
        val path = Path()
        path.moveTo(x = 0f, y = size.height)
        points.forEachIndexed { index, height -> path.lineTo(x = step * index, y = size.height * height) }
        path.lineTo(x = size.width, y = size.height)
        path.close()
        return path
    }
}

@Composable
internal fun rememberSampleLandscape(isGraded: Boolean = true): Painter {
    val colors = theme.colors
    return remember(colors, isGraded) {
        val graded = SampleLandscape(
            sky = colors.status.info.soft,
            sun = colors.status.warning.solid,
            hills = colors.status.success.solid to colors.status.success.content,
        )
        val flat = SampleLandscape(
            sky = colors.surface.sunken,
            sun = colors.stroke.default,
            hills = colors.stroke.strong to colors.content.subtle,
        )
        graded.takeIf { isGraded } ?: flat
    }
}
