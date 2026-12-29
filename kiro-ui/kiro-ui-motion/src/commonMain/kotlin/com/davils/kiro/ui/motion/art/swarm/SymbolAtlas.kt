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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toSize
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val HALF: Float = 0.5f
private const val SHARPNESS: Float = 2f
private const val MARGIN: Float = 0.25f
private const val COLUMNS: Int = 16

internal class SymbolAtlas(private val layouts: List<TextLayoutResult>, density: Density) {
    private val margin = layouts.maxOf { layout -> layout.size.height } * MARGIN
    private val cell = IntSize(
        width = pixelsOf(layouts.maxOf { layout -> layout.size.width } + margin * 2),
        height = pixelsOf(layouts.maxOf { layout -> layout.size.height } + margin * 2),
    )
    private val picture = pictureOf(density)

    val size: Int
        get() = layouts.size

    fun draw(canvas: Canvas, index: Int, center: Offset, magnification: Float, paint: Paint) {
        val factor = magnification / SHARPNESS
        canvas.drawImageRect(
            image = picture,
            srcOffset = placeOf(index),
            srcSize = cell,
            dstOffset = IntOffset(
                x = (center.x - cell.width * factor * HALF).roundToInt(),
                y = (center.y - cell.height * factor * HALF).roundToInt(),
            ),
            dstSize = IntSize(width = (cell.width * factor).roundToInt(), height = (cell.height * factor).roundToInt()),
            paint = paint,
        )
    }

    private fun placeOf(index: Int): IntOffset =
        IntOffset(x = index % COLUMNS * cell.width, y = index / COLUMNS * cell.height)

    @Suppress("MissingUseCall")
    private fun pictureOf(density: Density): ImageBitmap {
        val columns = layouts.size.coerceAtMost(COLUMNS)
        val rows = (layouts.size + COLUMNS - 1) / COLUMNS
        val whole = IntSize(width = columns * cell.width, height = rows * cell.height)
        val picture = ImageBitmap(width = whole.width, height = whole.height, config = ImageBitmapConfig.Alpha8)
        CanvasDrawScope().draw(
            density = density,
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(picture),
            size = whole.toSize(),
        ) {
            scale(scale = SHARPNESS, pivot = Offset.Zero) {
                layouts.forEachIndexed { index, layout ->
                    drawText(textLayoutResult = layout, color = Color.White, topLeft = cornerOf(index, layout))
                }
            }
        }
        val bitmap = picture.asSkiaBitmap()
        val _ = bitmap.setImmutable()
        return picture
    }

    private fun cornerOf(index: Int, layout: TextLayoutResult): Offset {
        val place = placeOf(index)
        return Offset(
            x = (place.x + cell.width * HALF) / SHARPNESS - layout.size.width * HALF,
            y = (place.y + cell.height * HALF) / SHARPNESS - layout.size.height * HALF,
        )
    }
}

private fun pixelsOf(length: Float): Int = ceil(length * SHARPNESS + 1f).toInt()
