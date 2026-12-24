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

package com.davils.kiro.platform.audio

import kotlin.math.abs

/**
 * A piece of sound: samples between `-1` and `1`, one frame after the other, with one sample of every channel in each.
 *
 * A file may hold anything, so a block never passes on a sample that would ruin what is calculated with it: one that is
 * not a finite number becomes silence, and one beyond the largest whole number of 32 bits becomes that number.
 *
 * @property format the shape of the sound.
 * @property samples the samples. The block holds the array itself, so nobody changes it afterwards.
 * @throws IllegalArgumentException if the last frame lacks a channel.
 * @since 1.0.0
 */
public class AudioBlock(public val format: AudioFormat, internal val samples: FloatArray) {
    init {
        require(samples.size % format.channels == 0) { "The last frame lacks a channel" }
        for (index in samples.indices) {
            val isUsual = abs(samples[index]) <= Limits.LOUDEST
            if (!isUsual) samples[index] = tamed(samples[index])
        }
    }

    /**
     * The number of frames.
     *
     * @since 1.0.0
     */
    public val frames: Int get() = samples.size / format.channels

    /**
     * Returns one sample.
     *
     * @param frame the frame.
     * @param channel the channel.
     * @return the sample, between `-1` and `1` unless the sound is louder than its format allows.
     * @throws IndexOutOfBoundsException if there is no such frame or channel.
     * @since 1.0.0
     */
    public operator fun get(frame: Int, channel: Int): Float = samples[frame * format.channels + channel]

    /**
     * Returns every sample, one frame after the other.
     *
     * @return a new array.
     * @since 1.0.0
     */
    public fun toFloatArray(): FloatArray = samples.copyOf()

    override fun toString(): String = "AudioBlock(format=$format, frames=$frames)"

    private fun tamed(sample: Float): Float {
        if (!sample.isFinite()) return 0f
        return sample.coerceIn(minimumValue = -Limits.LOUDEST, maximumValue = Limits.LOUDEST)
    }
}
