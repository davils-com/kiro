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

import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.picture.PictureFormat
import com.davils.kiro.platform.terminal.picture.internal.PictureData

private const val PIXEL: Int = 4

private const val BASE: Int = 10

private const val MOST_NUMBERS: Int = 8

private const val RASTER_WIDTH: Int = 2

private const val RASTER: Int = 4

private val DIGITS: IntRange = '0'.code..'9'.code

private val SIXELS: IntRange = '?'.code..'~'.code

internal class SixelReader(private val bytes: SequenceBytes, private val limit: Int) {
    private var place: Int = 0
    private var x: Int = 0
    private var band: Int = 0
    private var raster: List<Int> = emptyList()

    fun read(registers: SixelRegisters, background: Int?): PictureData? {
        val ruler = SixelRuler(limit / PIXEL)
        val isFine = walk(ruler)
        val [width, height] = sizeOf(ruler)
        if (!isFine || width == 0 || height == 0) return null
        val painter = SixelPainter(width = width, height = height, registers = registers, background = background)
        val _ = walk(painter)
        return PictureData(format = PictureFormat.Pixels, width = width, height = height, bytes = painter.pixels)
    }

    private fun sizeOf(ruler: SixelRuler): Pair<Int, Int> {
        val width = maxOf(a = ruler.width, b = raster.getOrNull(RASTER_WIDTH) ?: 0)
        val height = maxOf(a = ruler.height, b = raster.getOrNull(RASTER - 1) ?: 0)
        val isFine = width <= LARGEST && height <= LARGEST && width.toLong() * height <= limit / PIXEL
        return (width to height).takeIf { isFine } ?: (ruler.width to ruler.height)
    }

    private fun walk(brush: SixelBrush): Boolean {
        place = 0
        x = 0
        band = 0
        var isGoing = true
        while (isGoing && place < bytes.size) isGoing = step(brush)
        return isGoing
    }

    private fun step(brush: SixelBrush): Boolean {
        val byte = bytes.byteAt(place)
        place += 1
        when (byte) {
            '$'.code -> x = 0
            '-'.code -> nextBand()
            '#'.code -> brush.define(numbers())
            '"'.code -> raster = numbers()
            '!'.code -> return repeated(brush)
        }
        return byte !in SIXELS || paint(brush = brush, byte = byte, count = 1)
    }

    private fun nextBand() {
        x = 0
        band += 1
    }

    private fun repeated(brush: SixelBrush): Boolean {
        val count = numbers().firstOrNull() ?: 1
        if (place >= bytes.size) return true
        val byte = bytes.byteAt(place)
        place += 1
        return byte !in SIXELS || paint(brush = brush, byte = byte, count = count.coerceAtLeast(1))
    }

    private fun paint(brush: SixelBrush, byte: Int, count: Int): Boolean {
        val start = x
        x = (x + count).coerceAtMost(LARGEST + 1)
        val bits = byte - SIXELS.first
        return bits == 0 || start > LARGEST || brush.paint(x = start, band = band, bits = bits, count = x - start)
    }

    private fun numbers(): List<Int> {
        val found = mutableListOf<Int>()
        var number = 0
        while (place < bytes.size && found.size < MOST_NUMBERS) {
            val byte = bytes.byteAt(place)
            if (byte !in DIGITS && byte != ';'.code) break
            place += 1
            if (byte in DIGITS) number = (number * BASE + byte - DIGITS.first).coerceAtMost(LARGEST + 1)
            if (byte == ';'.code) {
                found += number
                number = 0
            }
        }
        return found + number
    }

    companion object {
        const val BAND: Int = 6

        const val LARGEST: Int = 10_000
    }
}
