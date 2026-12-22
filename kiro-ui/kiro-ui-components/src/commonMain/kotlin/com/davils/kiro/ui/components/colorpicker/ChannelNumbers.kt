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
import androidx.compose.ui.graphics.toArgb
import kotlin.math.roundToInt

private const val BYTE_MASK: Int = 0xFF
private const val RED_SHIFT: Int = 16
private const val GREEN_SHIFT: Int = 8
private const val PERCENT: Float = 100f
private const val HALF: Float = 0.5f

internal fun HsvColor.numberOf(channel: ColorChannel): Int = when (channel) {
    ColorChannel.Red -> byteOf(RED_SHIFT)
    ColorChannel.Green -> byteOf(GREEN_SHIFT)
    ColorChannel.Blue -> byteOf(0)
    ColorChannel.Hue -> hue.roundToInt()
    ColorChannel.Saturation -> (strength() * PERCENT).roundToInt()
    ColorChannel.Lightness -> (lightness() * PERCENT).roundToInt()
}

internal fun HsvColor.with(channel: ColorChannel, number: Int): HsvColor {
    val taken = number.coerceIn(minimumValue = 0, maximumValue = channel.highest)
    return when (channel) {
        ColorChannel.Red -> followed(rgb(red = taken))
        ColorChannel.Green -> followed(rgb(green = taken))
        ColorChannel.Blue -> followed(rgb(blue = taken))
        ColorChannel.Hue -> copy(hue = taken.toFloat())
        ColorChannel.Saturation -> shaded(strength = taken / PERCENT, lightness = lightness())
        ColorChannel.Lightness -> shaded(strength = strength(), lightness = taken / PERCENT)
    }
}

private fun HsvColor.byteOf(shift: Int): Int = toColor().toArgb() shr shift and BYTE_MASK

private fun HsvColor.rgb(
    red: Int = byteOf(RED_SHIFT),
    green: Int = byteOf(GREEN_SHIFT),
    blue: Int = byteOf(0),
): Color {
    val solid = Color(red = red, green = green, blue = blue)
    return solid.copy(alpha = alpha)
}

private fun HsvColor.lightness(): Float = value * (1f - saturation / 2)

private fun HsvColor.strength(): Float {
    val light = lightness()
    if (light <= HALF) return saturation / (2 - saturation)
    val bright = value * saturation / 2 / (1f - light)
    return bright.takeIf { light < 1f } ?: 0f
}

private fun HsvColor.shaded(strength: Float, lightness: Float): HsvColor {
    val highest = lightness + strength * minOf(a = lightness, b = 1f - lightness)
    val dark = 2 * strength / (1f + strength)
    val lit = 2 * (1f - lightness / highest)
    return copy(saturation = dark.takeIf { highest <= 0f } ?: lit, value = highest)
}
