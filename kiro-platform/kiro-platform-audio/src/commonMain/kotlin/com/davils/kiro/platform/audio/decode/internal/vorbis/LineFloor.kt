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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.decode.internal.PrefixTree
import kotlin.math.abs
import kotlin.math.pow

internal class LineFloor(bits: PackedBits, private val books: List<Codebook>) : Floor {
    private val partitions: IntArray = IntArray(bits.bits(PARTITION_BITS)) { bits.bits(CLASS_BITS) }
    private val classes: List<LineClass> =
        List((partitions.maxOrNull() ?: -1) + 1) { LineClass(bits = bits, books = books.size) }
    private val step: Int = bits.bits(2) + 1
    private val places: IntArray
    private val order: List<Int>
    private val lower: IntArray
    private val upper: IntArray

    init {
        val placeBits = bits.bits(CLASS_BITS)
        val inner = partitions.flatMap { kind -> List(classes[kind].dimensions) { bits.bits(placeBits) } }
        places = intArrayOf(0, 1 shl placeBits) + inner
        ensure(places.size <= MOST_PLACES && places.toSet().size == places.size && !bits.isOver)
        order = places.indices.sortedBy { index -> places[index] }
        lower = IntArray(places.size) { index -> lowerOf(index) }
        upper = IntArray(places.size) { index -> upperOf(index) }
    }

    private fun lowerOf(index: Int): Int {
        val below = (0..<index).filter { other -> places[other] < places[index] }
        return below.maxByOrNull { other -> places[other] } ?: 0
    }

    private fun upperOf(index: Int): Int {
        val above = (0..<index).filter { other -> places[other] > places[index] }
        return above.minByOrNull { other -> places[other] } ?: 0
    }

    override fun read(bits: PackedBits): FloorCurve? {
        if (!bits.isSet()) return null
        val range = ranges[step - 1]
        val values = IntArray(places.size)
        values[0] = bits.bits(bitsFor(range - 1))
        values[1] = bits.bits(bitsFor(range - 1))
        var at = 2
        partitions.forEach { kind ->
            at = partition(bits = bits, kind = classes[kind], values = values, start = at)
        }
        val isWhole = !bits.isOver
        return curveOf(values = values, range = range).takeIf { isWhole }
    }

    private fun partition(bits: PackedBits, kind: LineClass, values: IntArray, start: Int): Int {
        var choice = kind.master?.let { book -> books[book].read(bits) } ?: 0
        repeat(kind.dimensions) { index ->
            val book = kind.bookOf(choice.coerceAtLeast(0))
            choice = choice shr kind.choiceBits
            val value = book?.let { found -> books[found].read(bits) } ?: 0
            values[start + index] = value.takeIf { read -> read != PrefixTree.NOTHING } ?: 0
        }
        return start + kind.dimensions
    }

    private fun curveOf(values: IntArray, range: Int): FloorCurve {
        val used = BooleanArray(places.size) { index -> index < 2 }
        val heights = values.copyOf()
        for (index in 2..<places.size) {
            val low = lower[index]
            val high = upper[index]
            val expected = pointOn(
                fromX = places[low],
                toX = places[high],
                fromY = heights[low],
                toY = heights[high],
                place = places[index],
            )
            val value = values[index]
            heights[index] = expected
            if (value != 0) {
                used[low] = true
                used[high] = true
                used[index] = true
                heights[index] = unwrapped(value = value, expected = expected, range = range)
            }
        }
        return FloorCurve { lines, size -> draw(heights = heights, used = used, lines = lines, size = size) }
    }

    private fun unwrapped(value: Int, expected: Int, range: Int): Int {
        val above = range - expected
        val room = minOf(a = above, b = expected) * 2
        val far = value.takeIf { above > expected } ?: (expected - value + above - 1)
        val near = (expected - (value + 1) / 2).takeIf { value % 2 == 1 } ?: (expected + value / 2)
        return far.takeIf { value >= room } ?: near
    }

    private fun draw(heights: IntArray, used: BooleanArray, lines: FloatArray, size: Int) {
        var fromPlace = 0
        var fromHeight = heights[0] * step
        order.drop(1).forEach { index ->
            if (used[index]) {
                val height = heights[index] * step
                line(
                    fromX = fromPlace,
                    fromY = fromHeight,
                    toX = places[index],
                    toY = height,
                    lines = lines,
                    size = size,
                )
                fromPlace = places[index]
                fromHeight = height
            }
        }
        for (place in fromPlace..<size) lines[place] *= gainOf(fromHeight)
    }

    private fun line(fromX: Int, fromY: Int, toX: Int, toY: Int, lines: FloatArray, size: Int) {
        val rise = toY - fromY
        val run = toX - fromX
        val base = rise / run
        val slope = (base - 1).takeIf { rise < 0 } ?: (base + 1)
        val rest = abs(rise) - abs(base) * run
        var height = fromY
        var error = 0
        for (place in fromX..<minOf(a = toX, b = size)) {
            lines[place] *= gainOf(height)
            error += rest
            height += slope.takeIf { error >= run } ?: base
            if (error >= run) error -= run
        }
    }

    private companion object {
        const val PARTITION_BITS: Int = 5
        const val CLASS_BITS: Int = 4
        const val MOST_PLACES: Int = 65
        const val LAST_GAIN: Int = 255
        const val DECIBELS: Double = 140.0 / 256.0
        const val TEN: Double = 10.0
        const val TWENTY: Double = 20.0
        val ranges: List<Int> = listOf(256, 128, 86, 64)
        val gains = FloatArray(LAST_GAIN + 1) { index -> TEN.pow((index - LAST_GAIN) * DECIBELS / TWENTY).toFloat() }

        fun gainOf(height: Int): Float = gains[height.coerceIn(minimumValue = 0, maximumValue = LAST_GAIN)]

        fun pointOn(fromX: Int, toX: Int, fromY: Int, toY: Int, place: Int): Int {
            val rise = toY - fromY
            val offset = abs(rise) * (place - fromX) / (toX - fromX)
            return (fromY - offset).takeIf { rise < 0 } ?: (fromY + offset)
        }
    }
}
