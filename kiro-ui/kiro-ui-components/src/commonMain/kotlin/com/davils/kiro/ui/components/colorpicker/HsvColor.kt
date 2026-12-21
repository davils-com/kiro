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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toArgb

private const val FULL_TURN: Float = 360f
private const val SECTOR: Float = 60f
private const val SECTORS: Float = 6f
private const val GREEN_SECTOR: Float = 2f
private const val BLUE_SECTOR: Float = 4f

internal class HsvColor(val hue: Float, val saturation: Float, val value: Float, val alpha: Float = 1f) {
    fun toColor(): Color = Color.hsv(
        hue = hue.coerceIn(minimumValue = 0f, maximumValue = FULL_TURN),
        saturation = saturation.coerceIn(minimumValue = 0f, maximumValue = 1f),
        value = value.coerceIn(minimumValue = 0f, maximumValue = 1f),
        alpha = alpha.coerceIn(minimumValue = 0f, maximumValue = 1f),
    )

    fun copy(
        hue: Float = this.hue,
        saturation: Float = this.saturation,
        value: Float = this.value,
        alpha: Float = this.alpha,
    ): HsvColor = HsvColor(hue = hue, saturation = saturation, value = value, alpha = alpha)

    fun opaque(): HsvColor = copy(alpha = 1f)

    fun followed(color: Color): HsvColor {
        if (toColor().toArgb() == color.toArgb()) return this
        return of(color = color, fallback = this)
    }

    override fun equals(other: Any?): Boolean = other is HsvColor && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HsvColor(hue=$hue, saturation=$saturation, value=$value, alpha=$alpha)"

    private fun values(): List<Any?> = listOf(hue, saturation, value, alpha)

    companion object {
        fun of(color: Color, fallback: HsvColor? = null): HsvColor {
            val plain = color.convert(ColorSpaces.Srgb)
            val highest = maxOf(a = plain.red, b = plain.green, c = plain.blue)
            val delta = highest - minOf(a = plain.red, b = plain.green, c = plain.blue)
            val isGray = delta <= 0f
            val hue = (fallback?.hue ?: 0f).takeIf { isGray } ?: hueOf(color = plain, highest = highest, delta = delta)
            val kept = (fallback?.saturation ?: 0f).takeIf { highest <= 0f }
            return HsvColor(
                hue = hue,
                saturation = kept ?: delta / highest,
                value = highest,
                alpha = plain.alpha,
            )
        }

        private fun hueOf(color: Color, highest: Float, delta: Float): Float {
            val warm = (color.green - color.blue) / delta
            val red = warm.mod(SECTORS).takeIf { highest == color.red }
            val green = ((color.blue - color.red) / delta + GREEN_SECTOR).takeIf { highest == color.green }
            val blue = (color.red - color.green) / delta + BLUE_SECTOR
            return SECTOR * (red ?: green ?: blue)
        }
    }
}
