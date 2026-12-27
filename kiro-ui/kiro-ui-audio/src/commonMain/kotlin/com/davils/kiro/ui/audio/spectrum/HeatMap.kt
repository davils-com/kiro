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

package com.davils.kiro.ui.audio.spectrum

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.skiaCanvas
import com.davils.kiro.ui.audio.signal.Samples
import com.davils.kiro.ui.components.primitive.number.fraction
import kotlin.math.floor
import kotlin.math.max

internal class HeatMap(private val state: SpectrogramState, private val style: SpectrogramStyle) {
    private val paint = Paint()
    private var image: ImageBitmap? = null
    private var brush: Canvas? = null
    private var painted: Long = 0L
    private var generation: Int = state.generation

    fun update(count: Long): ImageBitmap? {
        val newest = (count - 1L).takeIf { latest -> latest >= 0L }?.let(state::columnAt) ?: return null
        val bands = newest.size.coerceAtLeast(minimumValue = 1)
        val isCurrent = generation == state.generation && painted <= count
        val current = image?.takeIf { it.height == bands && isCurrent } ?: fresh(bands = bands, count = count)
        for (index in max(a = painted, b = count - state.capacity) until count) {
            val column = state.columnAt(index) ?: continue
            val x = state.slotOf(index)
            brush?.let { canvas -> paintColumn(canvas = canvas, column = column, x = x, bands = bands) }
        }
        painted = count
        return current
    }

    private fun fresh(bands: Int, count: Long): ImageBitmap {
        val created = ImageBitmap(width = state.capacity, height = bands)
        paint.color = style.ramp.first()
        val canvas = Canvas(created)
        canvas.drawRect(left = 0f, top = 0f, right = state.capacity.toFloat(), bottom = bands.toFloat(), paint = paint)
        brush?.run { skiaCanvas.close() }
        brush = canvas
        image = created
        generation = state.generation
        painted = max(a = 0L, b = count - state.capacity)
        return created
    }

    private fun paintColumn(canvas: Canvas, column: Samples, x: Int, bands: Int) {
        val left = x.toFloat()
        for (row in 0 until bands) {
            val band = (bands - 1L - row) * column.size / bands
            paint.color = colorOf(column = column, band = band.toInt())
            canvas.drawRect(left = left, top = row.toFloat(), right = left + 1f, bottom = row + 1f, paint = paint)
        }
    }

    private fun colorOf(column: Samples, band: Int): Color {
        if (column.isEmpty()) return style.ramp.first()
        val level = column[band.coerceIn(minimumValue = 0, maximumValue = column.size - 1)]
        return rampAt(fraction = style.range.fractionOf(level = level), ramp = style.ramp)
    }
}

internal fun rampAt(fraction: Float, ramp: List<Color>): Color {
    val position = fraction.fraction() * (ramp.size - 1)
    val index = floor(position).toInt()
    val next = ramp.getOrNull(index + 1) ?: return ramp[index]
    return lerp(start = ramp[index], stop = next, fraction = position - index)
}
