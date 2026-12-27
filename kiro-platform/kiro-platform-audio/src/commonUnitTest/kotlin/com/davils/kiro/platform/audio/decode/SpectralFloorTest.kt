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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.vorbis.Codebook
import com.davils.kiro.platform.audio.decode.internal.vorbis.FloorCurve
import com.davils.kiro.platform.audio.decode.internal.vorbis.PackedBits
import com.davils.kiro.platform.audio.decode.internal.vorbis.SpectralFloor
import com.davils.kiro.platform.audio.fixture.packed
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class SpectralFloorTest : FunSpec({
    context("the curve follows the formula of the specification") {
        val orders = listOf(2, 3, 4)
        withTests(orders) { order ->
            val packet = packed {
                bits(value = HEIGHT, count = 8)
                bits(value = 0L, count = 1)
                repeat(order) { index -> bits(value = index % 2L, count = 1) }
            }
            val lines = FloatArray(SIZE) { 1f }
            val curve = curveOf(order = order, packet = packet).shouldNotBeNull()
            curve.apply(lines = lines, size = SIZE)
            val angles = List(order) { index -> (0..index).sumOf { place -> VALUES[place % 2] } }
            val expected = List(SIZE) { line -> expected(line = line, angles = angles) }
            val largest = lines.indices.maxOf { line -> abs(ln(lines[line]) - expected[line]) }
            largest shouldBeLessThan REACH
        }
    }

    test("a height of zero is silence, and so is a packet that ends too early") {
        curveOf(order = 2, packet = ByteArray(2)).shouldBeNull()
        curveOf(order = 2, packet = byteArrayOf(1)).shouldBeNull()
    }

    test("a curve costs no more with a book of many dimensions") {
        val floor = SpectralFloor(bits = head(4), books = listOf(book(0xFFFFL)))
        val packet = packed { bits(value = HEIGHT, count = 32) }
        val time = measureTime { repeat(60_000) { floor.read(PackedBits(packet)).shouldNotBeNull() } }
        time shouldBeLessThan 5.seconds
    }

    test("a floor without an order or without a known book is refused") {
        shouldThrow<AudioException> { floor(0) }
        shouldThrow<AudioException> { SpectralFloor(bits = head(2), books = emptyList()) }
    }
}) {
    private companion object {
        const val SIZE: Int = 32
        const val RATE: Int = 8_000
        const val MARKS: Int = 64
        const val OFFSET: Int = 60
        const val HEIGHT: Long = 40L
        const val REACH: Double = 0.0001
        val VALUES: List<Double> = listOf(0.5, 1.0)

        fun head(order: Int): PackedBits = PackedBits(
            packed {
                bits(value = order.toLong(), count = 8)
                bits(value = RATE.toLong(), count = 16)
                bits(value = MARKS.toLong(), count = 16)
                bits(value = 8L, count = 6)
                bits(value = OFFSET.toLong(), count = 8)
                bits(value = 0L, count = 4)
                bits(value = 0L, count = 8)
            },
        )

        fun floor(order: Int): SpectralFloor = SpectralFloor(bits = head(order), books = listOf(book()))

        fun curveOf(order: Int, packet: ByteArray): FloorCurve? = floor(order).read(PackedBits(packet))

        fun book(dimensions: Long = 1L): Codebook {
            val half = 787L shl 21 or 1L
            val bytes = packed {
                bits(value = 0x564342L, count = 24)
                bits(value = dimensions, count = 16)
                bits(value = 2L, count = 24)
                bits(value = 0L, count = 2)
                bits(value = 0L, count = 5)
                bits(value = 0L, count = 5)
                bits(value = 1L, count = 4)
                bits(value = half, count = 32)
                bits(value = half, count = 32)
                bits(value = 0L, count = 4)
                bits(value = 0L, count = 1)
                bits(value = 0L, count = 1)
                bits(value = 1L, count = 1)
            }
            return Codebook(PackedBits(bytes))
        }

        fun bark(value: Double): Double {
            val first = 13.1 * atan(0.00074 * value)
            val second = 2.24 * atan(0.0000000185 * value * value)
            val third = 0.0001 * value
            return first + second + third
        }

        fun product(angles: List<Double>, start: Int, cosine: Double): Double {
            val own = angles.filterIndexed { index, _ -> index % 2 == start }
            return own.fold(1.0) { all, angle -> all * (2 * (cos(angle) - cosine)).pow(2) }
        }

        fun expected(line: Int, angles: List<Double>): Double {
            val place = floor(bark(RATE.toDouble() * line / (2 * SIZE)) * MARKS / bark(RATE / 2.0))
            val cosine = cos(PI * minOf(a = place, b = MARKS - 1.0) / MARKS)
            val isOdd = angles.size % 2 == 1
            val oddShare = (1 - cosine * cosine).takeIf { isOdd } ?: ((1 - cosine) / 2)
            val evenShare = 0.25.takeIf { isOdd } ?: ((1 + cosine) / 2)
            val odd = product(angles = angles, start = 1, cosine = cosine) * oddShare
            val even = product(angles = angles, start = 0, cosine = cosine) * evenShare
            val decibels = HEIGHT.toDouble() * OFFSET / (255.0 * sqrt(odd + even)) - OFFSET
            val scale = 0.11512925
            return scale * decibels
        }
    }
}
