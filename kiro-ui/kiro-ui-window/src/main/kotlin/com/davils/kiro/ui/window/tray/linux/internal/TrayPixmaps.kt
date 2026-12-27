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

package com.davils.kiro.ui.window.tray.linux.internal

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

private val sizes: List<Int> = listOf(16, 22, 24, 32, 48, 64)

internal object TrayPixmaps {
    fun of(painter: Painter): List<TrayPixmap> = sizes.map { size -> drawn(painter, size) }

    private fun drawn(painter: Painter, size: Int): TrayPixmap {
        val image = ImageBitmap(width = size, height = size)
        val area = Size(width = size.toFloat(), height = size.toFloat())
        val fitted = fittedIn(area, painter.intrinsicSize)
        val scope = CanvasDrawScope()
        val canvas = Canvas(image)
        scope.draw(density = Density(1f), layoutDirection = LayoutDirection.Ltr, canvas = canvas, size = area) {
            val left = (area.width - fitted.width) / 2
            val top = (area.height - fitted.height) / 2
            translate(left = left, top = top) { with(painter) { draw(fitted) } }
        }
        val pixels = IntArray(size * size)
        image.readPixels(pixels)
        canvas.skiaCanvas.close()
        image.asSkiaBitmap().close()
        return TrayPixmap(size = size, pixels = pixels)
    }

    private fun fittedIn(area: Size, intrinsic: Size): Size {
        val isMeasured = intrinsic.isSpecified && intrinsic.minDimension > 0f && intrinsic.maxDimension.isFinite()
        if (!isMeasured) return area
        return intrinsic * (area.width / intrinsic.maxDimension)
    }
}
