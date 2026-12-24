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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import kotlinx.io.bytestring.ByteString

internal class Mp4Tags private constructor(private val bytes: ByteArray) {
    private val texts = TagTexts()

    private fun read(): AudioTags {
        val user = child(start = 0, end = bytes.size, name = "udta")
        val meta = user?.let { box -> child(start = box.first, end = box.last + 1, name = "meta") }
        val list = meta?.let { box -> child(start = box.first + WORD, end = box.last + 1, name = "ilst") }
        list?.let { box -> each(start = box.first, end = box.last + 1, action = ::item) }
        return texts.build()
    }

    private fun codec(): AudioCodec? {
        var found: AudioCodec? = null
        each(start = 0, end = bytes.size) { name, range ->
            val sample = sampleOf(range).takeIf { name == "trak" }
            found = found ?: codecs[sample]
        }
        return found
    }

    private fun sampleOf(track: IntRange): String? {
        val table = path.fold(track) { range: IntRange?, name ->
            range?.let { box -> child(start = box.first, end = box.last + 1, name = name) }
        }
        val start = table?.run { (first + HEAD + WORD).takeIf { at -> at + WORD <= last + 1 } }
        return start?.let { at -> bytes.latin(index = at, size = WORD) }
    }

    private fun child(start: Int, end: Int, name: String): IntRange? {
        var found: IntRange? = null
        each(start = start, end = end) { box, range -> if (box == name && found == null) found = range }
        return found
    }

    private fun each(start: Int, end: Int, action: (String, IntRange) -> Unit) {
        var at = start
        var count = 0
        while (at + HEAD <= end && count < Limits.CHUNKS) {
            val size = bytes.big(index = at, size = WORD)
            if (size < HEAD || size > end - at) return
            action(bytes.latin(index = at + WORD, size = WORD), at + HEAD..<at + size.toInt())
            at += size.toInt()
            count++
        }
    }

    private fun item(name: String, range: IntRange) {
        val data = child(start = range.first, end = range.last + 1, name = "data")
        val isWhole = data != null && data.last + 1 - data.first >= HEAD
        if (!isWhole) return
        val kind = bytes.big(index = data.first, size = WORD).toInt()
        val start = data.first + HEAD
        val end = data.last + 1
        names[name]?.let { tag -> texts.add(tag, bytes.decodeToString(startIndex = start, endIndex = end)) }
        when (name) {
            "covr" -> cover(kind = kind, start = start, end = end)
            "trkn" -> texts.add(tag = AudioTag.Track, text = numberOf(start = start, end = end))
            "disk" -> texts.add(tag = AudioTag.Disc, text = numberOf(start = start, end = end))
            "----" -> free(range = range, start = start, end = end)
        }
    }

    private fun numberOf(start: Int, end: Int): String {
        if (end - start < NUMBERS) return ""
        val number = bytes.big(index = start + 2, size = 2)
        val total = bytes.big(index = start + 2 * 2, size = 2)
        val text = "$number/$total".takeIf { total > 0L } ?: "$number"
        return text.takeIf { number > 0L }.orEmpty()
    }

    private fun cover(kind: Int, start: Int, end: Int) {
        val type = "image/png".takeIf { kind == PNG } ?: "image/jpeg"
        texts.addCover(AudioCover(type = type, bytes = ByteString(data = bytes, startIndex = start, endIndex = end)))
    }

    private fun free(range: IntRange, start: Int, end: Int) {
        val name = child(start = range.first, end = range.last + 1, name = "name") ?: return
        val from = minOf(a = name.first + WORD, b = name.last + 1)
        val key = bytes.decodeToString(startIndex = from, endIndex = name.last + 1)
        texts.addNamed(name = key, text = bytes.decodeToString(startIndex = start, endIndex = end))
    }

    companion object {
        private const val WORD: Int = 4
        private const val HEAD: Int = 8
        private const val LONG_HEAD: Int = 16
        private const val NUMBERS: Int = 6
        private const val PNG: Int = 14

        private val NOTHING: Pair<AudioTags, AudioCodec?> = AudioTags.None to null
        private val path: List<String> = listOf("mdia", "minf", "stbl", "stsd")

        private val codecs: Map<String, AudioCodec> = mapOf(
            "mp4a" to AudioCodec.Aac,
            "alac" to AudioCodec.Alac,
            "Opus" to AudioCodec.Opus,
            "fLaC" to AudioCodec.Flac,
            ".mp3" to AudioCodec.Mp3,
        )

        private val names: Map<String, AudioTag> = mapOf(
            "\u00A9nam" to AudioTag.Title,
            "\u00A9ART" to AudioTag.Artist,
            "\u00A9alb" to AudioTag.Album,
            "aART" to AudioTag.AlbumArtist,
            "\u00A9wrt" to AudioTag.Composer,
            "\u00A9gen" to AudioTag.Genre,
            "\u00A9day" to AudioTag.Date,
            "\u00A9cmt" to AudioTag.Comment,
        )

        suspend fun of(feed: ByteFeed): Pair<AudioTags, AudioCodec?> {
            var found: Mp4Tags? = null
            var count = 0
            while (found == null && count < Limits.CHUNKS && feed.fill(LONG_HEAD)) {
                val head = feed.array.copyOfRange(fromIndex = feed.offset, toIndex = feed.offset + LONG_HEAD)
                val isLong = head.big(index = 0, size = WORD) == 1L
                val size = head.big(index = 0, size = WORD).takeUnless { isLong } ?: head.big(index = HEAD, size = HEAD)
                val headSize = LONG_HEAD.takeIf { isLong } ?: HEAD
                if (size < headSize) return NOTHING
                val isFound = head.latin(index = WORD, size = WORD) == "moov" && size <= Limits.TAG
                if (isFound) {
                    feed.skip(headSize)
                    found = Mp4Tags(feed.take(size.toInt() - headSize))
                }
                feed.moveTo(feed.position.takeIf { isFound } ?: (feed.position + size))
                count++
            }
            return found?.let { file -> file.read() to file.codec() } ?: NOTHING
        }
    }
}
