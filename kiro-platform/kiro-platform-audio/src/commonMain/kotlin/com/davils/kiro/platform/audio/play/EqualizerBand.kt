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

package com.davils.kiro.platform.audio.play

/**
 * One band of an equalizer.
 *
 * @property frequency the frequency in its middle, in hertz.
 * @property gain how much louder the band becomes, in decibels.
 * @property quality how narrow the band is. `1.41` is one octave wide.
 * @throws IllegalArgumentException if [frequency] or [quality] is not positive or [gain] lies outside of -24 to 24.
 * @since 1.0.0
 */
public class EqualizerBand(
    public val frequency: Float,
    public val gain: Float,
    public val quality: Float = ONE_OCTAVE,
) {
    init {
        require(frequency > 0f) { "No band lies at $frequency hertz" }
        require(gain in -MOST_GAIN..MOST_GAIN) { "A band cannot change by $gain decibels" }
        require(quality > 0f) { "No band has a quality of $quality" }
    }

    /**
     * Returns a copy of this [EqualizerBand] with the given values replaced and every other value kept.
     *
     * @param frequency the new value of [frequency].
     * @param gain the new value of [gain].
     * @param quality the new value of [quality].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        frequency: Float = this.frequency,
        gain: Float = this.gain,
        quality: Float = this.quality,
    ): EqualizerBand = EqualizerBand(frequency = frequency, gain = gain, quality = quality)

    override fun equals(other: Any?): Boolean = other is EqualizerBand && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "EqualizerBand(frequency=$frequency, gain=$gain, quality=$quality)"

    private fun values(): List<Any?> = listOf(frequency, gain, quality)

    private companion object {
        const val ONE_OCTAVE: Float = 1.41f
        const val MOST_GAIN: Float = 24f
    }
}
