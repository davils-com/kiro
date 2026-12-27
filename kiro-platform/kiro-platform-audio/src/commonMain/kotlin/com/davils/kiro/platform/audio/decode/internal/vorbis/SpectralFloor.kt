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
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sqrt

internal class SpectralFloor(bits: PackedBits, private val books: List<Codebook>) : Floor {
    private val order = bits.bits(BYTE)
    private val rate = bits.bits(SHORT)
    private val marks = bits.bits(SHORT)
    private val heightBits = bits.bits(HEIGHT_BITS)
    private val offset = bits.bits(BYTE)
    private val choices = IntArray(bits.bits(CHOICE_BITS) + 1) { bits.bits(BYTE) }

    init {
        val isKnown = choices.all { book -> book < books.size && books[book].hasVectors }
        ensure(order > 0 && rate > 0 && marks > 0 && isKnown)
    }

    override fun read(bits: PackedBits): FloorCurve? {
        val height = bits.bits(heightBits)
        if (height == 0) return null
        val choice = bits.bits(bitsFor(choices.size))
        ensure(choice < choices.size)
        val book = books[choices[choice]]
        val factors = FloatArray(order)
        var count = 0
        while (count < order && !bits.isOver) {
            val entry = book.read(bits)
            val last = factors.getOrNull(count - 1) ?: 0f
            val taken = minOf(a = book.dimensions, b = order - count)
            if (entry != PrefixTree.NOTHING) {
                book.add(entry = entry, into = factors, start = count, stride = 1, count = taken)
            }
            for (index in count..<count + taken) factors[index] += last
            count += taken
        }
        val curve = FloorCurve { lines, size -> draw(height = height, factors = factors, lines = lines, size = size) }
        return curve.takeUnless { bits.isOver }
    }

    private fun draw(height: Int, factors: FloatArray, lines: FloatArray, size: Int) {
        val cosines = FloatArray(order) { index -> cos(factors[index]) }
        val top = height * offset / ((1L shl heightBits) - 1).toDouble()
        var mark = -1
        var gain = 0f
        for (line in 0..<size) {
            val place = markOf(line = line, size = size)
            if (place != mark) {
                mark = place
                gain = exp(DECIBEL * (top / sqrt(energyAt(cos(PI * mark / marks), cosines)) - offset)).toFloat()
            }
            lines[line] *= gain
        }
    }

    private fun energyAt(cosine: Double, cosines: FloatArray): Double {
        var odd = 1.0
        var even = 1.0
        cosines.forEachIndexed { index, value ->
            val way = 2 * (value - cosine)
            if (index % 2 == 1) odd *= way * way
            if (index % 2 == 0) even *= way * way
        }
        val isOdd = order % 2 == 1
        val oddWeight = (1 - cosine * cosine).takeIf { isOdd } ?: ((1 - cosine) / 2)
        val evenWeight = QUARTER.takeIf { isOdd } ?: ((1 + cosine) / 2)
        return odd * oddWeight + even * evenWeight
    }

    private fun markOf(line: Int, size: Int): Int {
        val place = bark(rate.toDouble() * line / (2 * size)) * marks / bark(rate / 2.0)
        return place.toInt().coerceAtMost(marks - 1)
    }

    private fun bark(frequency: Double): Double {
        val first = FIRST * atan(FIRST_RATE * frequency)
        val second = SECOND * atan(SECOND_RATE * frequency * frequency)
        return first + second + THIRD_RATE * frequency
    }

    private companion object {
        const val BYTE: Int = 8
        const val SHORT: Int = 16
        const val HEIGHT_BITS: Int = 6
        const val CHOICE_BITS: Int = 4
        const val DECIBEL: Double = 0.11512925
        const val QUARTER: Double = 0.25
        const val FIRST: Double = 13.1
        const val FIRST_RATE: Double = 0.00074
        const val SECOND: Double = 2.24
        const val SECOND_RATE: Double = 0.0000000185
        const val THIRD_RATE: Double = 0.0001
    }
}
