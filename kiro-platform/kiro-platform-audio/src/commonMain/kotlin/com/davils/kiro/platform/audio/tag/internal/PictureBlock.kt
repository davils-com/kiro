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

import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.tag.AudioCover
import kotlinx.io.bytestring.ByteString

internal object PictureBlock {
    private const val WORD: Int = 4
    private const val MEASURES: Int = 16
    private const val LONGEST_TYPE: Int = 256

    fun of(bytes: ByteArray): AudioCover? {
        val typeEnd = endOf(bytes = bytes, index = WORD) ?: return null
        val textEnd = endOf(bytes = bytes, index = typeEnd)
        val dataStart = textEnd?.let { end -> end + MEASURES } ?: bytes.size
        val dataEnd = endOf(bytes = bytes, index = dataStart)
        val typeSize = minOf(a = typeEnd - WORD * 2, b = LONGEST_TYPE)
        return dataEnd?.let { end ->
            AudioCover(
                type = bytes.latin(index = WORD * 2, size = typeSize),
                bytes = ByteString(data = bytes, startIndex = dataStart + WORD, endIndex = end),
            )
        }
    }

    private fun endOf(bytes: ByteArray, index: Int): Int? {
        if (index + WORD > bytes.size) return null
        val end = index + WORD + bytes.big(index = index, size = WORD)
        return end.takeIf { place -> place <= bytes.size }?.toInt()
    }
}
