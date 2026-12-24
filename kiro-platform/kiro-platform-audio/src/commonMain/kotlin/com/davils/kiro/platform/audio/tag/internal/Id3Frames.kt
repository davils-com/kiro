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

import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.unsigned
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import kotlinx.io.bytestring.ByteString

internal object Id3Frames {
    private const val LANGUAGE: Int = 4
    private const val SHORT_TYPE: Int = 3
    private const val LONGEST_TYPE: Int = 256

    private val names: Map<String, AudioTag> = mapOf(
        "TIT2" to AudioTag.Title,
        "TT2" to AudioTag.Title,
        "TPE1" to AudioTag.Artist,
        "TP1" to AudioTag.Artist,
        "TALB" to AudioTag.Album,
        "TAL" to AudioTag.Album,
        "TPE2" to AudioTag.AlbumArtist,
        "TP2" to AudioTag.AlbumArtist,
        "TCOM" to AudioTag.Composer,
        "TCM" to AudioTag.Composer,
        "TCON" to AudioTag.Genre,
        "TCO" to AudioTag.Genre,
        "TDRC" to AudioTag.Date,
        "TYER" to AudioTag.Date,
        "TYE" to AudioTag.Date,
        "TRCK" to AudioTag.Track,
        "TRK" to AudioTag.Track,
        "TPOS" to AudioTag.Disc,
        "TPA" to AudioTag.Disc,
    )

    fun read(name: String, body: ByteArray, texts: TagTexts) {
        if (body.isEmpty()) return
        when (name) {
            "TXXX", "TXX" -> named(body = body, texts = texts)
            "COMM", "COM" -> comment(body = body, texts = texts)
            "APIC" -> picture(body = body, texts = texts)
            "PIC" -> shortPicture(body = body, texts = texts)
            in names -> texts.add(tag = names[name], text = Id3Text.of(bytes = body, start = 1).text)
        }
    }

    private fun named(body: ByteArray, texts: TagTexts) {
        val name = Id3Text.of(bytes = body, start = 1)
        val value = Id3Text.of(bytes = body, start = name.end)
        texts.addNamed(name = name.text, text = value.text)
    }

    private fun comment(body: ByteArray, texts: TagTexts) {
        val about = Id3Text.of(bytes = body, start = LANGUAGE)
        val value = Id3Text.of(bytes = body, start = about.end)
        texts.add(tag = AudioTag.Comment.takeIf { about.text.isEmpty() }, text = value.text)
    }

    private fun picture(body: ByteArray, texts: TagTexts) {
        val end = (1..<minOf(a = body.size, b = LONGEST_TYPE)).firstOrNull { index -> body.unsigned(index) == 0 }
        if (end == null) return
        val about = Id3Text.of(bytes = body, start = end + 2)
        val type = body.latin(index = 1, size = end - 1)
        texts.addCover(coverOf(type = type, body = body, start = about.end))
    }

    private fun shortPicture(body: ByteArray, texts: TagTexts) {
        if (body.size <= LANGUAGE) return
        val type = body.latin(index = 1, size = SHORT_TYPE)
        val about = Id3Text.of(bytes = body, start = LANGUAGE + 1)
        val media = "image/png".takeIf { type == "PNG" } ?: "image/jpeg"
        texts.addCover(coverOf(type = media, body = body, start = about.end))
    }

    private fun coverOf(type: String, body: ByteArray, start: Int): AudioCover =
        AudioCover(type = type, bytes = ByteString(data = body, startIndex = start, endIndex = body.size))
}
