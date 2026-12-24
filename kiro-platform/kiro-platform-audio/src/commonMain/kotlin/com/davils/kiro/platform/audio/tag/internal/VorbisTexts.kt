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
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.tag.AudioTags
import kotlin.io.encoding.Base64

internal object VorbisTexts {
    private const val WORD: Int = 4
    private const val PICTURE: String = "METADATA_BLOCK_PICTURE"

    private val base64: Base64 = Base64.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)

    fun of(bytes: ByteArray, start: Int = 0, texts: TagTexts = TagTexts()): AudioTags {
        val vendor = sizeAt(bytes = bytes, index = start)
        var at = start + WORD + vendor
        val count = sizeAt(bytes = bytes, index = at).coerceAtMost(Limits.TEXTS)
        at += WORD
        repeat(count) {
            val size = sizeAt(bytes = bytes, index = at)
            val end = minOf(a = at + WORD + size, b = bytes.size)
            val line = bytes.decodeToString(startIndex = minOf(a = at + WORD, b = end), endIndex = end)
            if (line.isNotEmpty()) add(line = line, texts = texts)
            at = end
        }
        return texts.build()
    }

    private fun sizeAt(bytes: ByteArray, index: Int): Int {
        val isInside = index >= 0 && index + WORD <= bytes.size
        if (!isInside) return 0
        return minOf(a = bytes.little(index = index, size = WORD), b = bytes.size.toLong()).toInt()
    }

    private fun add(line: String, texts: TagTexts) {
        val name = line.substringBefore('=')
        val value = line.substringAfter(delimiter = '=', missingDelimiterValue = "")
        if (!name.equals(other = PICTURE, ignoreCase = true)) return texts.addNamed(name = name, text = value)
        val picture = runCatching { base64.decode(value) }.getOrNull() ?: return
        PictureBlock.of(picture)?.let(texts::addCover)
    }
}
