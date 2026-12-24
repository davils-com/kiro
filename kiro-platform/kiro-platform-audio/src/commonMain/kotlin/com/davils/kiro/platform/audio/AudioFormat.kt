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

/**
 * The shape of a sound: how many samples a second it has in how many channels.
 *
 * Channels lie in the order of WAVE: left, right, center, low frequency, back left, back right, side left, side right.
 *
 * @property sampleRate the samples of one channel in a second, in hertz.
 * @property channels the number of channels.
 * @throws IllegalArgumentException if [sampleRate] lies outside of 1,000 to 768,000 or [channels] outside of 1 to 8.
 * @since 1.0.0
 */
public class AudioFormat(public val sampleRate: Int, public val channels: Int) {
    init {
        require(sampleRate in Limits.LOWEST_RATE..Limits.HIGHEST_RATE) { "No sound has $sampleRate samples a second" }
        require(channels in 1..Limits.CHANNELS) { "No sound has $channels channels" }
    }

    /**
     * Returns a copy of this [AudioFormat] with the given values replaced and every other value kept.
     *
     * @param sampleRate the new value of [sampleRate].
     * @param channels the new value of [channels].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(sampleRate: Int = this.sampleRate, channels: Int = this.channels): AudioFormat =
        AudioFormat(sampleRate = sampleRate, channels = channels)

    override fun equals(other: Any?): Boolean = other is AudioFormat && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioFormat(sampleRate=$sampleRate, channels=$channels)"

    private fun values(): List<Any?> = listOf(sampleRate, channels)
}
