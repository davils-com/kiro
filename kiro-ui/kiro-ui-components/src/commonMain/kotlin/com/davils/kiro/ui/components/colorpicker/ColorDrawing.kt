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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.components.primitive.interaction.TouchClaim
import com.davils.kiro.ui.components.primitive.interaction.awaitGrip
import kotlin.math.ceil

internal fun DrawScope.drawChecker(style: ColorPickerStyle) {
    val cell = style.checkerSize.toPx()
    val columns = ceil(size.width / cell).toInt()
    val rows = ceil(size.height / cell).toInt()
    drawRect(color = style.checkerLight)
    repeat(rows * columns) { index ->
        val row = index / columns
        val column = index % columns
        if ((row + column) % 2 == 1) {
            drawRect(
                color = style.checkerDark,
                topLeft = Offset(x = column * cell, y = row * cell),
                size = Size(width = cell, height = cell),
            )
        }
    }
}

internal fun DrawScope.drawColorThumb(center: Offset, diameter: Dp, color: Color, style: ColorPickerStyle) {
    val radius = diameter.toPx() / 2f
    val inner = radius - style.thumbOutline.width.toPx()
    drawCircle(color = style.thumbOutline.color, radius = radius, center = center)
    drawCircle(color = style.thumbBorder.color, radius = inner, center = center)
    drawCircle(color = color, radius = inner - style.thumbBorder.width.toPx(), center = center)
}

internal fun Modifier.colorFill(color: Color, shape: Shape, style: ColorPickerStyle): Modifier = drawBehind {
    val outline = shape.createOutline(size = size, layoutDirection = layoutDirection, density = this)
    val clip = Path()
    clip.addOutline(outline)
    clipPath(clip) {
        if (color.alpha < 1f) drawChecker(style)
        drawRect(color = color)
    }
}

internal fun Modifier.colorDrag(
    key: Any?,
    enabled: Boolean,
    claim: TouchClaim,
    onPress: () -> Unit,
    onMove: (position: Offset, size: IntSize) -> Unit,
    onRelease: () -> Unit,
): Modifier {
    if (!enabled) return this
    return pointerInput(key) {
        awaitEachGesture {
            val down = awaitFirstDown()
            awaitGrip(down = down, claim = claim)?.let { grip ->
                try {
                    onPress()
                    onMove(grip.position, size)
                    drag(down.id) { moving ->
                        onMove(moving.position, size)
                        moving.consume()
                    }
                } finally {
                    onRelease()
                }
            }
        }
    }
}
