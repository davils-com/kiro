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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

private const val SHAFT_X: Float = 0.42f
private const val SHAFT_Y: Float = 0.62f
private const val WING_X: Float = 0.72f
private const val WING_Y: Float = 0.62f
private const val TAIL_X: Float = 0.08f
private const val TAIL_Y: Float = 0.88f

@Composable
internal fun CursorArrow(size: Dp, color: Color, outline: Color, outlineWidth: Dp, modifier: Modifier = Modifier) {
    val drawn = Modifier
        .size(size)
        .drawWithCache {
            val path = arrowOf(this.size)
            val stroke = Stroke(width = outlineWidth.toPx(), join = StrokeJoin.Round)
            onDrawBehind {
                drawPath(path = path, color = color)
                drawPath(path = path, color = outline, style = stroke)
            }
        }
    Spacer(modifier = modifier.then(drawn))
}

internal fun arrowOf(size: Size): Path {
    val path = Path()
    path.moveTo(x = 0f, y = 0f)
    path.lineTo(x = 0f, y = size.height * TAIL_Y)
    path.lineTo(x = size.width * TAIL_X + size.width * SHAFT_X / 2f, y = size.height * SHAFT_Y)
    path.lineTo(x = size.width * SHAFT_X, y = size.height)
    path.lineTo(x = size.width * SHAFT_X + size.width * TAIL_X, y = size.height - size.height * TAIL_X)
    path.lineTo(x = size.width * (SHAFT_X - TAIL_X / 2f), y = size.height * SHAFT_Y)
    path.lineTo(x = size.width * WING_X, y = size.height * WING_Y)
    path.close()
    return path
}
