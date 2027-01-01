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

package com.davils.kiro.platform.terminal.picture.sixel.internal

import com.davils.kiro.platform.terminal.color.TerminalPalette
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PERCENT: Int = 100

private const val FULL: Int = 255

private const val TURN: Int = 360

private const val SECTOR: Float = 60f

private const val BLUE_FIRST: Int = 120

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

internal class SixelRegisters(palette: TerminalPalette) {
    private val colors: IntArray = IntArray(COUNT) { index -> palette.indexed(index) }

    operator fun get(index: Int): Int = colors[index % COUNT]

    fun rgb(index: Int, red: Int, green: Int, blue: Int) {
        colors[index % COUNT] = packed(red = share(red), green = share(green), blue = share(blue))
    }

    fun hls(index: Int, hue: Int, light: Int, saturation: Int) {
        val lightness = share(light)
        val chroma = (1 - abs(2 * lightness - 1)) * share(saturation)
        val place = (hue + TURN - BLUE_FIRST) % TURN / SECTOR
        val middle = chroma * (1 - abs(place % 2 - 1))
        val [red, green, blue] = sectors(chroma, middle)[place.toInt()]
        val base = lightness - chroma / 2
        colors[index % COUNT] = packed(red = red + base, green = green + base, blue = blue + base)
    }

    private fun sectors(most: Float, middle: Float): List<Triple<Float, Float, Float>> = listOf(
        Triple(first = most, second = middle, third = 0f),
        Triple(first = middle, second = most, third = 0f),
        Triple(first = 0f, second = most, third = middle),
        Triple(first = 0f, second = middle, third = most),
        Triple(first = middle, second = 0f, third = most),
        Triple(first = most, second = 0f, third = middle),
    )

    private fun share(percent: Int): Float = percent.coerceAtMost(PERCENT).toFloat() / PERCENT

    private fun packed(red: Float, green: Float, blue: Float): Int =
        channel(red) shl RED_SHIFT or (channel(green) shl GREEN_SHIFT) or channel(blue)

    private fun channel(share: Float): Int = (share * FULL).roundToInt().coerceIn(minimumValue = 0, maximumValue = FULL)

    companion object {
        const val COUNT: Int = 256
    }
}
