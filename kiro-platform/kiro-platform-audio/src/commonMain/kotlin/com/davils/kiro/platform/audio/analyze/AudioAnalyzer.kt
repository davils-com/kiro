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

package com.davils.kiro.platform.audio.analyze

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.signal.internal.Fourier
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Measures pieces of sound, for meters and visualizers. It is used by one coroutine at a time.
 *
 * @property window the number of frames a spectrum looks at, a power of two. More frames tell tones apart better, fewer
 * follow the sound faster.
 * @throws IllegalArgumentException if [window] is no power of two between 256 and 32,768.
 * @since 1.0.0
 */
public class AudioAnalyzer(public val window: Int = DEFAULT_WINDOW) {
    init {
        require(window.countOneBits() == 1 && window in SMALLEST..LARGEST) { "No spectrum looks at $window frames" }
    }

    private val fourier = Fourier(window)
    private val weights = FloatArray(window) { index -> (HALF - HALF * cos(2 * PI * index / window)).toFloat() }
    private val real = FloatArray(window)
    private val imaginary = FloatArray(window)

    /**
     * Measures how loud every channel is.
     *
     * @param block the sound.
     * @return one level for every channel.
     * @since 1.0.0
     */
    public fun levels(block: AudioBlock): List<SoundLevel> = List(block.format.channels) { channel ->
        var peak = 0f
        var sum = 0.0
        for (frame in 0..<block.frames) {
            val sample = block[frame, channel]
            peak = maxOf(a = peak, b = abs(sample))
            sum += sample * sample
        }
        SoundLevel(peak = peak, mean = sqrt(sum / block.frames.coerceAtLeast(1)).toFloat())
    }

    /**
     * Measures how alike the first two channels are.
     *
     * @param block the sound.
     * @return `1` for the same sound on both sides, `0` for unrelated sounds or silence and `-1` for opposite ones. A
     * sound with one channel gives `1`.
     * @since 1.0.0
     */
    public fun correlation(block: AudioBlock): Float {
        if (block.format.channels == 1) return 1f
        var both = 0.0
        var left = 0.0
        var right = 0.0
        for (frame in 0..<block.frames) {
            both += block[frame, 0] * block[frame, 1]
            left += block[frame, 0] * block[frame, 0]
            right += block[frame, 1] * block[frame, 1]
        }
        val size = sqrt(left * right)
        val share = (both / size).takeIf { size > 0.0 } ?: 0.0
        return share.toFloat().coerceIn(minimumValue = -1f, maximumValue = 1f)
    }

    /**
     * Measures how loud the last [window] frames are in every band of frequencies. The bands grow like the steps of a
     * scale, as the ear hears them.
     *
     * @param block the sound, its channels taken together. Silence stands before a block that is too short.
     * @param bands the number of bands.
     * @param lowest the lowest frequency, in hertz.
     * @param highest the highest frequency, in hertz.
     * @return the loudness of every band in decibels, at most about `0` and at least `-120`.
     * @throws IllegalArgumentException if [bands] is not positive or the frequencies do not rise from above `0`.
     * @since 1.0.0
     */
    public fun spectrum(
        block: AudioBlock,
        bands: Int,
        lowest: Float = LOWEST_FREQUENCY,
        highest: Float = HIGHEST_FREQUENCY,
    ): FloatArray {
        require(bands > 0) { "A spectrum needs a band, not $bands" }
        require(0f < lowest && lowest < highest) { "No band lies between $lowest and $highest hertz" }
        fill(block)
        fourier.forward(real = real, imaginary = imaginary)
        val width = block.format.sampleRate.toDouble() / window
        val ratio = highest.toDouble() / lowest
        return FloatArray(bands) { band ->
            val from = lowest * ratio.pow(band.toDouble() / bands) / width
            val to = lowest * ratio.pow((band + 1.0) / bands) / width
            decibels(loudest(from = from, to = to))
        }
    }

    private fun fill(block: AudioBlock) {
        val channels = block.format.channels
        for (index in 0..<window) {
            val frame = block.frames - window + index
            val sum = (0..<channels).takeIf { frame >= 0 }?.sumOf { channel -> block[frame, channel].toDouble() }
            real[index] = ((sum ?: 0.0) / channels).toFloat() * weights[index]
        }
        imaginary.fill(0f)
    }

    private fun loudest(from: Double, to: Double): Double {
        val last = window / 2
        if (from >= last) return 0.0
        val lines = from.toInt()..minOf(a = to.toInt(), b = last)
        val isNarrow = to - from < 1.0
        return between(from).takeIf { isNarrow } ?: lines.maxOf(::magnitude)
    }

    private fun between(place: Double): Double {
        val first = place.toInt()
        val part = place - first
        return magnitude(first) * (1 - part) + magnitude(minOf(a = first + 1, b = window / 2)) * part
    }

    private fun magnitude(line: Int): Double {
        val sum = real[line] * real[line] + imaginary[line] * imaginary[line]
        return sqrt(sum.toDouble()) * SCALE / window
    }

    private fun decibels(value: Double): Float =
        (DECIBEL * log10(value.coerceAtLeast(FAINTEST))).toFloat().coerceAtLeast(SILENCE)

    /**
     * What every analyzer knows.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The loudness of a band without any sound, in decibels.
         *
         * @since 1.0.0
         */
        public const val SILENCE: Float = -120f

        private const val DEFAULT_WINDOW: Int = 4_096
        private const val SMALLEST: Int = 256
        private const val LARGEST: Int = 32_768
        private const val LOWEST_FREQUENCY: Float = 20f
        private const val HIGHEST_FREQUENCY: Float = 20_000f
        private const val HALF: Double = 0.5
        private const val SCALE: Double = 4.0
        private const val DECIBEL: Double = 20.0
        private const val FAINTEST: Double = 1e-6
    }
}
