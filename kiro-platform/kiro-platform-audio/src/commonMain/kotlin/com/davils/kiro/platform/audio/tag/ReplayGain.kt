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

package com.davils.kiro.platform.audio.tag

/**
 * How much louder or quieter a sound has to be played to be as loud as others, by ReplayGain.
 *
 * @property track the change for this sound alone, in decibels, or `null` when the file does not say it.
 * @property album the change that keeps the differences within an album, in decibels, or `null`.
 * @property trackPeak the highest sample of the sound, `1` for full scale, or `null`.
 * @property albumPeak the highest sample of the album, `1` for full scale, or `null`.
 * @since 1.0.0
 */
public class ReplayGain(
    public val track: Float? = null,
    public val album: Float? = null,
    public val trackPeak: Float? = null,
    public val albumPeak: Float? = null,
) {
    override fun equals(other: Any?): Boolean = other is ReplayGain && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ReplayGain(" +
        "track=${track ?: UNKNOWN}, " +
        "album=${album ?: UNKNOWN}, " +
        "trackPeak=${trackPeak ?: UNKNOWN}, " +
        "albumPeak=${albumPeak ?: UNKNOWN})"

    private fun values(): List<Any?> = listOf(track, album, trackPeak, albumPeak)

    /**
     * Holds the value of a file that says nothing.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val UNKNOWN: String = "unknown"

        /**
         * A file that says nothing about its loudness.
         *
         * @since 1.0.0
         */
        public val None: ReplayGain = ReplayGain()
    }
}
