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
 * What a file says about its sound in words and pictures.
 *
 * @property texts the texts by what they say.
 * @property cover the picture, or `null` when there is none.
 * @property gain how loud the sound is to be played.
 * @since 1.0.0
 */
public class AudioTags(
    public val texts: Map<AudioTag, String> = emptyMap(),
    public val cover: AudioCover? = null,
    public val gain: ReplayGain = ReplayGain.None,
) {
    /**
     * Returns the text with a meaning.
     *
     * @param tag what the text says.
     * @return the text, or `null` when the file has none.
     * @since 1.0.0
     */
    public operator fun get(tag: AudioTag): String? = texts[tag]

    /**
     * Returns a copy of this [AudioTags] with the given values replaced and every other value kept.
     *
     * @param texts the new value of [texts].
     * @param cover the new value of [cover].
     * @param gain the new value of [gain].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        texts: Map<AudioTag, String> = this.texts,
        cover: AudioCover? = this.cover,
        gain: ReplayGain = this.gain,
    ): AudioTags = AudioTags(texts = texts, cover = cover, gain = gain)

    override fun equals(other: Any?): Boolean = other is AudioTags && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioTags(texts=$texts, cover=${cover ?: "none"}, gain=$gain)"

    private fun values(): List<Any?> = listOf(texts, cover, gain)

    /**
     * Holds the value of a file that says nothing.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A file that says nothing about its sound.
         *
         * @since 1.0.0
         */
        public val None: AudioTags = AudioTags()
    }
}
