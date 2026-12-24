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

import com.davils.kiro.platform.audio.play.Equalizer
import kotlin.math.pow

internal class EqualizerFilter(private val channels: Int, private val sampleRate: Int) {
    private var current = Equalizer.Flat
    private var filters: List<Biquad> = emptyList()
    private var gain = 1f

    fun shape(equalizer: Equalizer) {
        if (equalizer == current) return
        val kept = filters.takeIf { equalizer.bands.size == current.bands.size }
        filters = kept ?: List(equalizer.bands.size) { Biquad(channels = channels, sampleRate = sampleRate) }
        filters.zip(equalizer.bands).forEach { [filter, band] -> filter.shape(band) }
        gain = 10f.pow(equalizer.gain / DECIBELS)
        current = equalizer
    }

    fun process(samples: FloatArray) {
        if (gain != 1f) samples.indices.forEach { index -> samples[index] *= gain }
        filters.forEach { filter -> filter.process(samples) }
    }

    fun reset() {
        filters.forEach(Biquad::reset)
    }

    private companion object {
        const val DECIBELS: Float = 20f
    }
}
