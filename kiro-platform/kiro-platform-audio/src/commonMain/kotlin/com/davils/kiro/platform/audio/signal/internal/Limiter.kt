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

import kotlin.math.abs

internal class Limiter(private val channels: Int, sampleRate: Int) {
    private val release = RELEASES / sampleRate
    private var gain = 1f

    fun process(samples: FloatArray) {
        for (start in samples.indices step channels) {
            val peak = peakOf(samples = samples, start = start)
            val isSound = peak.isFinite()
            if (isSound) soften(samples = samples, start = start, peak = peak)
            if (!isSound) samples.fill(element = 0f, fromIndex = start, toIndex = start + channels)
        }
    }

    fun reset() {
        gain = 1f
    }

    private fun peakOf(samples: FloatArray, start: Int): Float {
        var peak = 1f
        for (channel in 0..<channels) peak = maxOf(a = peak, b = abs(samples[start + channel]))
        return peak
    }

    private fun soften(samples: FloatArray, start: Int, peak: Float) {
        gain = minOf(a = 1 / peak, b = gain + (1 - gain) * release)
        for (channel in 0..<channels) samples[start + channel] *= gain
    }

    private companion object {
        const val RELEASES: Float = 20f
    }
}
