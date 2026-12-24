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
import kotlin.math.sin
import kotlin.math.sqrt

internal class Hybrid {
    private val overlap = FloatArray(MpegHead.GRANULE)
    private val raw = FloatArray(LONG)

    fun apply(spectrum: FloatArray, granule: Granule, into: FloatArray) {
        smooth(spectrum = spectrum, granule = granule)
        for (band in 0..<BANDS) {
            val isPlain = granule.isMixed && band < MIXED
            val kind = 0.takeIf { isPlain } ?: granule.kind
            raw.fill(0f)
            if (kind == SHORT) short(spectrum = spectrum, start = band * LINES)
            if (kind != SHORT) long(spectrum = spectrum, start = band * LINES, window = windows[kind])
            overlap(band = band, into = into)
        }
    }

    private fun smooth(spectrum: FloatArray, granule: Granule) {
        val pure = 1.takeUnless { granule.isMixed } ?: MIXED
        val limit = pure.takeIf { granule.isShort } ?: BANDS
        for (band in 1..<limit) {
            val border = band * LINES
            for (index in straight.indices) {
                val below = spectrum[border - 1 - index]
                val above = spectrum[border + index]
                spectrum[border - 1 - index] = below * straight[index] - above * crossed[index]
                spectrum[border + index] = above * straight[index] + below * crossed[index]
            }
        }
    }

    private fun long(spectrum: FloatArray, start: Int, window: FloatArray) {
        for (time in 0..<LONG) {
            var sum = 0f
            for (line in 0..<LINES) sum += spectrum[start + line] * longCosines[time * LINES + line]
            raw[time] = sum * window[time]
        }
    }

    private fun short(spectrum: FloatArray, start: Int) {
        for (window in 0..<Bands.WINDOWS) {
            for (time in 0..<TWELVE) {
                var sum = 0f
                for (line in 0..<SIX) {
                    sum += spectrum[start + line * Bands.WINDOWS + window] * shortCosines[time * SIX + line]
                }
                raw[SIX + SIX * window + time] += sum * shortWindow[time]
            }
        }
    }

    private fun overlap(band: Int, into: FloatArray) {
        val start = band * LINES
        for (time in 0..<LINES) {
            val value = raw[time] + overlap[start + time]
            val isTurned = band and time and 1 == 1
            into[start + time] = (-value).takeIf { isTurned } ?: value
            overlap[start + time] = raw[LINES + time]
        }
    }

    companion object {
        const val BANDS: Int = 32
        const val LINES: Int = 18
        private const val LONG: Int = 36
        private const val TWELVE: Int = 12
        private const val SIX: Int = 6
        private const val EIGHTEEN: Int = 18
        private const val TWENTY_FOUR: Int = 24
        private const val THIRTY: Int = 30
        private const val SHORT: Int = 2
        private const val MIXED: Int = 2
        private const val HALF: Double = 0.5

        private val slopes: List<Double> = listOf(-0.6, -0.535, -0.33, -0.185, -0.095, -0.041, -0.0142, -0.0037)
        private val straight = FloatArray(slopes.size) { index -> (1 / rootOf(slopes[index])).toFloat() }
        private val crossed = FloatArray(slopes.size) { index -> (slopes[index] / rootOf(slopes[index])).toFloat() }
        private val shortWindow = FloatArray(TWELVE) { time -> sine(time = time, size = TWELVE) }
        private val longCosines = cosines(size = LONG)
        private val shortCosines = cosines(size = TWELVE)

        private val windows: List<FloatArray> = listOf(
            FloatArray(LONG) { time -> sine(time = time, size = LONG) },
            FloatArray(LONG, ::falling),
            FloatArray(LONG),
            FloatArray(LONG) { time -> falling(LONG - 1 - time) },
        )

        private fun rootOf(slope: Double): Double = sqrt(1 + slope * slope)

        private fun sine(time: Int, size: Int): Float = sin(PI / size * (time + HALF)).toFloat()

        private fun falling(time: Int): Float {
            if (time < EIGHTEEN) return sine(time = time, size = LONG)
            val end = sine(time = time - EIGHTEEN, size = TWELVE).takeIf { time < THIRTY } ?: 0f
            return end.takeIf { time >= TWENTY_FOUR } ?: 1f
        }

        private fun cosines(size: Int): FloatArray {
            val lines = size / 2
            return FloatArray(size * lines) { index ->
                val time = index / lines
                val line = index % lines
                cos(PI / (2 * size) * (2 * time + 1 + lines) * (2 * line + 1)).toFloat()
            }
        }
    }
}
