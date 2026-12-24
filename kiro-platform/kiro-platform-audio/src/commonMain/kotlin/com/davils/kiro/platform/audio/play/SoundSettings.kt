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
 * How a player sounds.
 *
 * @property volume the volume between `0` and `1`.
 * @property isMuted whether nothing is heard.
 * @property speed how fast the player plays, `1` being the ordinary speed. The pitch stays.
 * @property equalizer how the sound is colored.
 * @property loudness whether all sounds are made equally loud.
 * @throws IllegalArgumentException if [volume] lies outside of 0 to 1 or [speed] outside of 0.25 to 4.
 * @since 1.0.0
 */
public class SoundSettings(
    public val volume: Float = 1f,
    public val isMuted: Boolean = false,
    public val speed: Float = 1f,
    public val equalizer: Equalizer = Equalizer.Flat,
    public val loudness: Loudness = Loudness.Original,
) {
    init {
        require(volume in 0f..1f) { "A volume lies between 0 and 1, not at $volume" }
        require(speed in SLOWEST..FASTEST) { "No player plays $speed times as fast" }
    }

    /**
     * Returns a copy of this [SoundSettings] with the given values replaced and every other value kept.
     *
     * @param volume the new value of [volume].
     * @param isMuted the new value of [isMuted].
     * @param speed the new value of [speed].
     * @param equalizer the new value of [equalizer].
     * @param loudness the new value of [loudness].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        volume: Float = this.volume,
        isMuted: Boolean = this.isMuted,
        speed: Float = this.speed,
        equalizer: Equalizer = this.equalizer,
        loudness: Loudness = this.loudness,
    ): SoundSettings = SoundSettings(
        volume = volume,
        isMuted = isMuted,
        speed = speed,
        equalizer = equalizer,
        loudness = loudness,
    )

    override fun equals(other: Any?): Boolean = other is SoundSettings && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SoundSettings(" +
        "volume=$volume, " +
        "isMuted=$isMuted, " +
        "speed=$speed, " +
        "equalizer=$equalizer, " +
        "loudness=$loudness)"

    private fun values(): List<Any?> = listOf(volume, isMuted, speed, equalizer, loudness)

    private companion object {
        const val SLOWEST: Float = 0.25f
        const val FASTEST: Float = 4f
    }
}
