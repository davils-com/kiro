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

package com.davils.kiro.platform.audio.session

import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import kotlin.time.Duration

/**
 * What the operating system shows of a sound.
 *
 * @property title how the sound is called.
 * @property artist who made it, or `null` when nobody knows.
 * @property album where it belongs, or `null` when it stands alone.
 * @property length how long it lasts, or `null` when nobody knows, as with a radio.
 * @property cover its picture, or `null` when there is none.
 * @since 1.0.0
 */
public class NowPlaying(
    public val title: String,
    public val artist: String? = null,
    public val album: String? = null,
    public val length: Duration? = null,
    public val cover: AudioCover? = null,
) {
    /**
     * Returns a copy of this [NowPlaying] with the given values replaced and every other value kept.
     *
     * @param title the new value of [title].
     * @param artist the new value of [artist].
     * @param album the new value of [album].
     * @param length the new value of [length].
     * @param cover the new value of [cover].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        title: String = this.title,
        artist: String? = this.artist,
        album: String? = this.album,
        length: Duration? = this.length,
        cover: AudioCover? = this.cover,
    ): NowPlaying = NowPlaying(title = title, artist = artist, album = album, length = length, cover = cover)

    override fun equals(other: Any?): Boolean = other is NowPlaying && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NowPlaying(" +
        "title=$title, " +
        "artist=${artist ?: NONE}, " +
        "album=${album ?: NONE}, " +
        "length=${length ?: NONE}, " +
        "cover=${cover ?: NONE})"

    private fun values(): List<Any?> = listOf(title, artist, album, length, cover)

    /**
     * Reads what to show from the tags of a sound.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val NONE: String = "none"

        /**
         * Returns what the tags of a sound say.
         *
         * @param info the sound.
         * @param fallback the title of a sound without one, such as the name of its file.
         * @return what to show.
         * @since 1.0.0
         */
        public fun of(info: AudioInfo, fallback: String): NowPlaying = NowPlaying(
            title = info.tags[AudioTag.Title] ?: fallback,
            artist = info.tags[AudioTag.Artist] ?: info.tags[AudioTag.AlbumArtist],
            album = info.tags[AudioTag.Album],
            length = info.length,
            cover = info.tags.cover,
        )
    }
}
