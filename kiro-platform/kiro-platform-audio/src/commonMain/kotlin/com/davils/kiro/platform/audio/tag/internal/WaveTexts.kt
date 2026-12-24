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
import com.davils.kiro.platform.audio.convert.internal.HeadBytes
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags

internal object WaveTexts {
    private const val NAME: Int = 4
    private const val HEAD: Int = 8
    private const val OLD_TRACK: String = "IPRT"

    private val names: Map<String, AudioTag> = mapOf(
        "INAM" to AudioTag.Title,
        "IART" to AudioTag.Artist,
        "IPRD" to AudioTag.Album,
        "IGNR" to AudioTag.Genre,
        "ICRD" to AudioTag.Date,
        "ITRK" to AudioTag.Track,
        "IPRT" to AudioTag.Track,
        "ICMT" to AudioTag.Comment,
    )

    fun of(bytes: ByteArray): AudioTags? {
        val isInfo = bytes.size >= NAME && bytes.latin(index = 0, size = NAME) == "INFO"
        if (!isInfo) return null
        val texts = TagTexts()
        var at = NAME
        var count = 0
        while (at + HEAD <= bytes.size && count < Limits.TEXTS) {
            val size = minOf(a = bytes.little(index = at + NAME, size = NAME), b = bytes.size.toLong()).toInt()
            val end = minOf(a = at + HEAD + size, b = bytes.size)
            val text = bytes.decodeToString(startIndex = at + HEAD, endIndex = end)
            texts.add(tag = names[bytes.latin(index = at, size = NAME)], text = text.substringBefore('\u0000'))
            at = end + size % 2
            count++
        }
        return texts.build()
    }

    fun keptOf(tags: AudioTags): Map<AudioTag, String> = tags.texts.filterKeys { tag -> tag in names.values }

    fun bytesOf(tags: AudioTags): ByteArray {
        val kept = keptOf(tags)
        if (kept.isEmpty()) return ByteArray(0)
        val body = HeadBytes()
        body.name("INFO")
        names.filterKeys { name -> name != OLD_TRACK }.forEach { [name, tag] ->
            kept[tag]?.let { text -> add(body = body, name = name, text = text) }
        }
        val content = body.toByteArray()
        val head = HeadBytes()
        head.name("LIST")
        head.number(value = content.size.toLong(), size = NAME)
        return head.toByteArray() + content
    }

    private fun add(body: HeadBytes, name: String, text: String) {
        val bytes = text.encodeToByteArray() + 0
        body.name(name)
        body.number(value = bytes.size.toLong(), size = NAME)
        body.bytes(bytes + ByteArray(bytes.size % 2))
    }
}
