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

package com.davils.kiro.platform.audio.tag.internal

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.ReplayGain

internal class TagTexts {
    private val texts = mutableMapOf<AudioTag, String>()
    private val gains = mutableMapOf<String, Float>()
    private var cover: AudioCover? = null

    val hasCover: Boolean get() = cover != null

    val isEmpty: Boolean get() = texts.isEmpty() && gains.isEmpty() && cover == null

    fun add(tag: AudioTag?, text: String) {
        val clean = text.take(Limits.TEXT).trim { char -> char <= ' ' }
        if (tag != null && clean.isNotEmpty() && tag !in texts) texts[tag] = clean
    }

    fun addNamed(name: String, text: String) {
        if (name.length > longest) return
        val key = name.uppercase()
        add(tag = names[key], text = text)
        val number = text.takeIf { key in loudness }?.let(::numberOf)
        if (number != null && number.isFinite()) gains[key] = number
    }

    private fun numberOf(text: String): Float? {
        val clean = text.take(Limits.TEXT).trim()
        return clean.substringBefore(' ').toFloatOrNull()
    }

    fun addCover(found: AudioCover) {
        if (cover == null && found.bytes.size > 0) cover = found
    }

    fun build(): AudioTags {
        val gain = ReplayGain(
            track = gains[TRACK_GAIN],
            album = gains[ALBUM_GAIN],
            trackPeak = gains[TRACK_PEAK],
            albumPeak = gains[ALBUM_PEAK],
        )
        return AudioTags(texts = texts.toMap(), cover = cover, gain = gain)
    }

    private companion object {
        const val TRACK_GAIN: String = "REPLAYGAIN_TRACK_GAIN"
        const val ALBUM_GAIN: String = "REPLAYGAIN_ALBUM_GAIN"
        const val TRACK_PEAK: String = "REPLAYGAIN_TRACK_PEAK"
        const val ALBUM_PEAK: String = "REPLAYGAIN_ALBUM_PEAK"

        val loudness: Set<String> = setOf(TRACK_GAIN, ALBUM_GAIN, TRACK_PEAK, ALBUM_PEAK)

        val names: Map<String, AudioTag> = mapOf(
            "TITLE" to AudioTag.Title,
            "ARTIST" to AudioTag.Artist,
            "ALBUM" to AudioTag.Album,
            "ALBUMARTIST" to AudioTag.AlbumArtist,
            "ALBUM ARTIST" to AudioTag.AlbumArtist,
            "COMPOSER" to AudioTag.Composer,
            "GENRE" to AudioTag.Genre,
            "DATE" to AudioTag.Date,
            "YEAR" to AudioTag.Date,
            "TRACKNUMBER" to AudioTag.Track,
            "DISCNUMBER" to AudioTag.Disc,
            "COMMENT" to AudioTag.Comment,
            "DESCRIPTION" to AudioTag.Comment,
        )

        val longest: Int = (names.keys + loudness).maxOf(String::length)
    }
}
