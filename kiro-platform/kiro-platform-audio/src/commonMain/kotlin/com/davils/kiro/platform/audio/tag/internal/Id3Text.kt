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
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class Id3Text private constructor(val text: String, val end: Int) {
    companion object {
        private const val WITH_MARK: Int = 1
        private const val BIG: Int = 2
        private const val UTF8: Int = 3
        private const val MARK: String = "\uFEFF"
        private const val SWAPPED: Long = 0xFFFEL

        fun of(bytes: ByteArray, start: Int): Id3Text {
            val coding = bytes.unsigned(0)
            val isWide = coding == WITH_MARK || coding == BIG
            val from = start.coerceAtMost(bytes.size)
            if (isWide) return wide(bytes = bytes, start = from)
            var end = from
            while (end < bytes.size && bytes.unsigned(end) != 0) end++
            val last = minOf(a = end, b = from + Limits.TEXT)
            val text = bytes.takeIf { coding == UTF8 }?.decodeToString(startIndex = from, endIndex = last)
                ?: bytes.latin(index = from, size = last - from)
            return Id3Text(text = text, end = minOf(a = end + 1, b = bytes.size))
        }

        private fun wide(bytes: ByteArray, start: Int): Id3Text {
            var end = start
            while (end + 1 < bytes.size && bytes.big(index = end, size = 2) != 0L) end += 2
            val size = minOf(a = (end - start) / 2, b = Limits.TEXT)
            val isSwapped = size > 0 && bytes.big(index = start, size = 2) == SWAPPED
            val chars = CharArray(size) { index ->
                val at = start + index * 2
                val unit = bytes.little(index = at, size = 2).takeIf { isSwapped } ?: bytes.big(index = at, size = 2)
                unit.toInt().toChar()
            }
            return Id3Text(text = chars.concatToString().removePrefix(MARK), end = minOf(a = end + 2, b = bytes.size))
        }
    }
}
