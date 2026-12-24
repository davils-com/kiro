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

internal class InverseCosine(private val size: Int) {
    private val half = size / 2
    private val quarter = size / QUARTERS
    private val fourier = Fourier(quarter)
    private val cosines = FloatArray(quarter) { index -> cos(angleOf(index)).toFloat() }
    private val sines = FloatArray(quarter) { index -> sin(angleOf(index)).toFloat() }
    private val real = FloatArray(quarter)
    private val imaginary = FloatArray(quarter)
    private val folded = FloatArray(half)

    fun transform(lines: FloatArray, into: FloatArray) {
        for (index in 0..<quarter) {
            val even = lines[index * 2]
            val odd = lines[half - 1 - index * 2]
            real[index] = even * cosines[index] + odd * sines[index]
            imaginary[index] = odd * cosines[index] - even * sines[index]
        }
        fourier.forward(real = real, imaginary = imaginary)
        for (index in 0..<quarter) {
            folded[index * 2] = real[index] * cosines[index] + imaginary[index] * sines[index]
            folded[half - 1 - index * 2] = real[index] * sines[index] - imaginary[index] * cosines[index]
        }
        unfold(into)
    }

    private fun unfold(into: FloatArray) {
        for (index in 0..<quarter) {
            into[index] = folded[index + quarter]
            into[size - 1 - index] = -folded[quarter - 1 - index]
        }
        for (index in 0..<half) into[index + quarter] = -folded[half - 1 - index]
    }

    private fun angleOf(index: Int): Double = PI * (EIGHTHS * index + 1) / (EIGHTHS * half)

    private companion object {
        const val QUARTERS: Int = 4
        const val EIGHTHS: Int = 8
    }
}
