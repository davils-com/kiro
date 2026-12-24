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

package com.davils.kiro.platform.audio.signal.internal

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class Fourier(val size: Int) {
    private val cosines = FloatArray(size / 2) { index -> cos(2 * PI * index / size).toFloat() }
    private val sines = FloatArray(size / 2) { index -> sin(2 * PI * index / size).toFloat() }
    private val bits = size.countTrailingZeroBits()

    init {
        require(size.countOneBits() == 1) { "A transform needs a power of two, not $size" }
    }

    fun forward(real: FloatArray, imaginary: FloatArray) {
        reorder(real)
        reorder(imaginary)
        var half = 1
        while (half < size) {
            stage(real = real, imaginary = imaginary, half = half)
            half *= 2
        }
    }

    private fun stage(real: FloatArray, imaginary: FloatArray, half: Int) {
        val stride = size / (half * 2)
        for (start in 0..<size step half * 2) {
            for (index in 0..<half) {
                val low = start + index
                val high = low + half
                val cosine = cosines[index * stride]
                val sine = sines[index * stride]
                val turnedReal = real[high] * cosine + imaginary[high] * sine
                val turnedImaginary = imaginary[high] * cosine - real[high] * sine
                real[high] = real[low] - turnedReal
                imaginary[high] = imaginary[low] - turnedImaginary
                real[low] += turnedReal
                imaginary[low] += turnedImaginary
            }
        }
    }

    private fun reorder(values: FloatArray) {
        if (bits == 0) return
        for (index in 0..<size) {
            val other = index.reversedBits()
            if (other > index) {
                val kept = values[index]
                values[index] = values[other]
                values[other] = kept
            }
        }
    }

    private fun Int.reversedBits(): Int = (0..<bits).fold(0) { value, bit -> value shl 1 or (this shr bit and 1) }
}
