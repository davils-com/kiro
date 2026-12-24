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
 * How a player colors its sound.
 *
 * @property bands the bands it changes.
 * @property gain how much louder the whole sound becomes, in decibels. Players lower it by as much as they raise a
 * band.
 * @throws IllegalArgumentException if there are more than 32 bands or [gain] lies outside of -24 to 24.
 * @since 1.0.0
 */
public class Equalizer(public val bands: List<EqualizerBand> = emptyList(), public val gain: Float = 0f) {
    init {
        require(bands.size <= MOST_BANDS) { "An equalizer has at most $MOST_BANDS bands, not ${bands.size}" }
        require(gain in -MOST_GAIN..MOST_GAIN) { "An equalizer cannot change a sound by $gain decibels" }
    }

    /**
     * Returns a copy of this [Equalizer] with the given values replaced and every other value kept.
     *
     * @param bands the new value of [bands].
     * @param gain the new value of [gain].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(bands: List<EqualizerBand> = this.bands, gain: Float = this.gain): Equalizer =
        Equalizer(bands = bands, gain = gain)

    override fun equals(other: Any?): Boolean = other is Equalizer && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Equalizer(bands=$bands, gain=$gain)"

    private fun values(): List<Any?> = listOf(bands, gain)

    /**
     * Holds the ordinary equalizers.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val MOST_BANDS: Int = 32
        private const val MOST_GAIN: Float = 24f

        /**
         * An equalizer that changes nothing.
         *
         * @since 1.0.0
         */
        public val Flat: Equalizer = Equalizer()

        /**
         * The frequencies of the usual ten bands, one octave apart, in hertz.
         *
         * @since 1.0.0
         */
        public val TenBands: List<Float> =
            listOf(31.25f, 62.5f, 125f, 250f, 500f, 1_000f, 2_000f, 4_000f, 8_000f, 16_000f)
    }
}
