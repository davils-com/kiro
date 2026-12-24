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

import kotlin.math.abs
import kotlin.math.pow

internal object Dequantizer {
    private const val LARGEST: Int = 8_207
    private const val EXPONENT: Double = 4.0 / 3.0
    private const val QUARTER: Double = 0.25
    private const val NEUTRAL_GAIN: Int = 210
    private const val WINDOW_STEP: Int = 8
    private const val FINE: Int = 2
    private const val COARSE: Int = 4
    private const val LOWEST: Int = -512
    private const val HIGHEST: Int = 64

    private val powers = DoubleArray(LARGEST) { value -> value.toDouble().pow(EXPONENT) }
    private val gains = FloatArray(HIGHEST - LOWEST) { index -> 2.0.pow((index + LOWEST) * QUARTER).toFloat() }
    private val boosts: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 3, 3, 3, 2, 0)

    fun apply(lines: IntArray, granule: Granule, slots: List<Slot>, factors: ScaleFactors, into: FloatArray) {
        val step = COARSE.takeIf { granule.isCoarse } ?: FINE
        slots.forEachIndexed { index, slot ->
            val boost = boosts.getOrNull(index).takeIf { factors.hasBoost && slot.isLong } ?: 0
            val window = granule.windowGains.getOrNull(slot.window) ?: 0
            val gain = granule.gain - NEUTRAL_GAIN - WINDOW_STEP * window - step * (factors.values[index] + boost)
            val scale = gains[gain - LOWEST]
            for (line in slot.start..<slot.end) {
                val value = lines[line]
                val size = (powers[abs(value)] * scale).toFloat()
                into[line] = size.takeIf { value >= 0 } ?: -size
            }
        }
    }
}
