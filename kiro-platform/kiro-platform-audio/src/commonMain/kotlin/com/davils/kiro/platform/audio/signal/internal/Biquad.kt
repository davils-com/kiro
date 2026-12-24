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

import com.davils.kiro.platform.audio.play.EqualizerBand
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

internal class Biquad(private val channels: Int, private val sampleRate: Int) {
    private val first = DoubleArray(channels)
    private val second = DoubleArray(channels)
    private var forward = doubleArrayOf(1.0, 0.0, 0.0)
    private var backward = doubleArrayOf(0.0, 0.0)

    fun shape(band: EqualizerBand) {
        val angle = 2 * PI * band.frequency.toDouble().coerceAtMost(sampleRate * HIGHEST) / sampleRate
        val size = 10.0.pow(band.gain / DECIBELS)
        val width = sin(angle) / (2 * band.quality)
        val bottom = 1 + width / size
        val turn = -2 * cos(angle) / bottom
        forward = doubleArrayOf((1 + width * size) / bottom, turn, (1 - width * size) / bottom)
        backward = doubleArrayOf(turn, (1 - width / size) / bottom)
    }

    fun process(samples: FloatArray) {
        for (index in samples.indices) {
            val channel = index % channels
            val input = samples[index].toDouble()
            val output = forward[0] * input + first[channel]
            first[channel] = forward[1] * input - backward[0] * output + second[channel]
            second[channel] = forward[2] * input - backward[1] * output
            samples[index] = output.toFloat()
        }
    }

    fun reset() {
        first.fill(0.0)
        second.fill(0.0)
    }

    private companion object {
        const val DECIBELS: Double = 40.0
        const val HIGHEST: Double = 0.49
    }
}
