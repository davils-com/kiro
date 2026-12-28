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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

private const val WING: Float = 0.36f
private const val NOTCH: Float = 0.46f
private const val TIP_ROUNDING: Float = 0.08f
private const val WING_ROUNDING: Float = 0.16f
private const val NOTCH_ROUNDING: Float = 0.2f

@Composable
internal fun CursorArrow(size: Dp, color: Color, outline: Color, outlineWidth: Dp, modifier: Modifier = Modifier) {
    val drawn = Modifier
        .size(size)
        .drawWithCache {
            val path = arrowOf(this.size)
            val stroke = Stroke(width = outlineWidth.toPx() * 2f, join = StrokeJoin.Round)
            onDrawBehind {
                drawPath(path = path, color = outline, style = stroke)
                drawPath(path = path, color = color)
            }
        }
    Spacer(modifier = modifier.then(drawn))
}

internal fun arrowOf(size: Size): Path {
    val tip = Offset.Zero
    val right = Offset(x = size.width, y = size.height * WING)
    val notch = Offset(x = size.width * NOTCH, y = size.height * NOTCH)
    val bottom = Offset(x = size.width * WING, y = size.height)
    val path = Path()
    val start = lerp(start = tip, stop = right, fraction = TIP_ROUNDING)
    path.moveTo(x = start.x, y = start.y)
    path.roundCorner(from = tip, corner = right, to = notch, rounding = WING_ROUNDING)
    path.roundCorner(from = right, corner = notch, to = bottom, rounding = NOTCH_ROUNDING)
    path.roundCorner(from = notch, corner = bottom, to = tip, rounding = WING_ROUNDING)
    path.roundCorner(from = bottom, corner = tip, to = right, rounding = TIP_ROUNDING)
    path.close()
    return path
}

private fun Path.roundCorner(from: Offset, corner: Offset, to: Offset, rounding: Float) {
    val before = lerp(start = corner, stop = from, fraction = rounding)
    val after = lerp(start = corner, stop = to, fraction = rounding)
    lineTo(x = before.x, y = before.y)
    quadraticTo(x1 = corner.x, y1 = corner.y, x2 = after.x, y2 = after.y)
}
