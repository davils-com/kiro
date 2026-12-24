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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.Limits

/**
 * What a sound is converted to.
 *
 * @property depth how one sample is written.
 * @property sampleRate the samples of one channel in a second, or `null` to keep them.
 * @property channels the number of channels, or `null` to keep them.
 * @property limit the most bytes of samples to write, four gibibytes unless something else is given. A small file may
 * hold hours of silence, so whoever converts sounds of strangers names a limit that fits.
 * @throws IllegalArgumentException if [limit] is negative.
 * @since 1.0.0
 */
public class AudioConversion(
    public val depth: SampleDepth = SampleDepth.Bits16,
    public val sampleRate: Int? = null,
    public val channels: Int? = null,
    public val limit: Long = Limits.FILE,
) {
    init {
        require(limit >= 0L) { "A sound cannot be held to $limit bytes" }
    }

    /**
     * Returns a copy of this [AudioConversion] with the given values replaced and every other value kept.
     *
     * @param depth the new value of [depth].
     * @param sampleRate the new value of [sampleRate].
     * @param channels the new value of [channels].
     * @param limit the new value of [limit].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        depth: SampleDepth = this.depth,
        sampleRate: Int? = this.sampleRate,
        channels: Int? = this.channels,
        limit: Long = this.limit,
    ): AudioConversion = AudioConversion(depth = depth, sampleRate = sampleRate, channels = channels, limit = limit)

    override fun equals(other: Any?): Boolean = other is AudioConversion && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioConversion(" +
        "depth=$depth, " +
        "sampleRate=${sampleRate ?: KEPT}, " +
        "channels=${channels ?: KEPT}, " +
        "limit=$limit)"

    private fun values(): List<Any?> = listOf(depth, sampleRate, channels, limit)

    private companion object {
        const val KEPT: String = "kept"
    }
}
