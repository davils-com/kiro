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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import kotlin.math.PI
import kotlin.math.cos

internal class Synthesis {
    private val memory = FloatArray(SIZE)
    private var start = 0

    fun apply(bands: FloatArray, time: Int, into: FloatArray, offset: Int, step: Int) {
        start = start - STEP and MASK
        for (place in 0..<STEP) {
            var sum = 0f
            for (band in 0..<BANDS) sum += bands[band * Hybrid.LINES + time] * cosines[place * BANDS + band]
            memory[start + place] = sum
        }
        val weights = SynthesisWindow.weights
        for (index in 0..<BANDS) {
            var sum = 0f
            for (part in 0..<PARTS) {
                val at = start + part * STEP * 2 + index
                sum += memory[at and MASK] * weights[part * STEP + index]
                sum += memory[at + BANDS * Bands.WINDOWS and MASK] * weights[part * STEP + BANDS + index]
            }
            into[offset + index * step] = sum
        }
    }

    private companion object {
        const val SIZE: Int = 1_024
        const val MASK: Int = 1_023
        const val STEP: Int = 64
        const val BANDS: Int = 32
        const val PARTS: Int = 8
        const val QUARTER: Int = 16

        val cosines = FloatArray(STEP * BANDS) { index ->
            val place = index / BANDS
            val band = index % BANDS
            cos((QUARTER + place) * (2 * band + 1) * PI / STEP).toFloat()
        }
    }
}
