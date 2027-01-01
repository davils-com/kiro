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

private const val PIXEL: Int = 4

private const val SOLID: Byte = -1

private const val BUDGET: Int = 4

private const val RGB: Int = 2

private const val WHOLE: Int = 5

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

internal class SixelPainter(
    private val width: Int,
    private val height: Int,
    private val registers: SixelRegisters,
    background: Int?,
) : SixelBrush {
    private var color: Int = registers[0]
    private var budget: Long = width.toLong() * height * BUDGET

    val pixels: ByteArray = ByteArray(width * height * PIXEL)

    init {
        if (background != null) for (index in 0 until width * height) put(index, background)
    }

    override fun define(numbers: List<Int>) {
        val index = numbers.firstOrNull() ?: return
        if (numbers.size == WHOLE) {
            val [_, kind, first, second, third] = numbers
            if (kind == 1) registers.hls(index = index, hue = first, light = second, saturation = third)
            if (kind == RGB) registers.rgb(index = index, red = first, green = second, blue = third)
        }
        color = registers[index]
    }

    override fun paint(x: Int, band: Int, bits: Int, count: Int): Boolean {
        for (offset in 0 until SixelReader.BAND) {
            val y = band * SixelReader.BAND + offset
            val isSet = bits shr offset and 1 == 1 && y < height
            if (isSet) line(x = x, y = y, count = minOf(a = count, b = width - x))
        }
        budget -= count
        return budget > 0
    }

    private fun line(x: Int, y: Int, count: Int) {
        val start = y * width + x
        for (index in start until start + count) put(index, color)
    }

    private fun put(index: Int, rgb: Int) {
        val place = index * PIXEL
        pixels[place] = (rgb shr RED_SHIFT).toByte()
        pixels[place + 1] = (rgb shr GREEN_SHIFT).toByte()
        pixels[place + 2] = rgb.toByte()
        pixels[place + PIXEL - 1] = SOLID
    }
}
