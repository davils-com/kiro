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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import com.davils.kiro.ui.core.style.Border

internal fun Modifier.cropOverlay(area: () -> Rect, style: ImageCropperStyle, isFocused: () -> Boolean): Modifier =
    drawWithCache {
        onDrawBehind {
            val crop = area()
            clipRect(
                left = crop.left,
                top = crop.top,
                right = crop.right,
                bottom = crop.bottom,
                clipOp = ClipOp.Difference,
            ) {
                drawRect(color = style.scrim)
            }
            drawGuides(crop = crop, style = style)
            drawFrame(crop = crop, border = style.frame)
            CropCorner.entries.forEach { corner -> drawHandle(center = corner.of(crop), style = style) }
            if (isFocused()) drawFrame(crop = crop.inflate(style.frame.width.toPx()), border = style.focusRing)
        }
    }

private fun DrawScope.drawGuides(crop: Rect, style: ImageCropperStyle) {
    val parts = style.guides + 1
    val width = style.guideWidth.toPx()
    for (index in 1..style.guides) {
        val x = crop.left + crop.width * index / parts
        val y = crop.top + crop.height * index / parts
        drawLine(
            color = style.guideColor,
            start = Offset(x = x, y = crop.top),
            end = Offset(x = x, y = crop.bottom),
            strokeWidth = width,
        )
        drawLine(
            color = style.guideColor,
            start = Offset(x = crop.left, y = y),
            end = Offset(x = crop.right, y = y),
            strokeWidth = width,
        )
    }
}

private fun DrawScope.drawFrame(crop: Rect, border: Border) {
    val width = border.width.toPx()
    drawRect(
        color = border.color,
        topLeft = crop.topLeft - Offset(x = width / 2f, y = width / 2f),
        size = Size(width = crop.width + width, height = crop.height + width),
        style = Stroke(width = width),
    )
}

private fun DrawScope.drawHandle(center: Offset, style: ImageCropperStyle) {
    val side = style.handleSize.toPx()
    val border = style.handleBorder.width.toPx()
    val edge = border.coerceAtMost(side / 2f)
    drawShape(bounds = Rect(center = center, radius = side / 2f), style = style, color = style.handleBorder.color)
    drawShape(bounds = Rect(center = center, radius = side / 2f - edge), style = style, color = style.handleColor)
}

private fun DrawScope.drawShape(bounds: Rect, style: ImageCropperStyle, color: Color) {
    val outline = style.handleShape.createOutline(size = bounds.size, layoutDirection = layoutDirection, density = this)
    translate(left = bounds.left, top = bounds.top) { drawOutline(outline = outline, color = color) }
}
