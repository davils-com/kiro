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

package com.davils.kiro.platform.foreign

import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

internal object ForeignText {
    private const val NONE: Byte = 0

    fun narrow(memory: MemorySegment): String {
        val letter = ValueLayout.JAVA_BYTE
        val end = endOf(memory.byteSize()) { index -> memory.get(letter, index) == NONE }
        val content = ByteArray(end) { index -> memory.get(letter, index.toLong()) }
        return content.decodeToString()
    }

    fun wide(memory: MemorySegment): String {
        val letter = ValueLayout.JAVA_CHAR_UNALIGNED
        val end = endOf(memory.byteSize() / Char.SIZE_BYTES) { index ->
            memory.getAtIndex(letter, index) == Char.MIN_VALUE
        }
        val content = CharArray(end) { index -> memory.getAtIndex(letter, index.toLong()) }
        return content.concatToString()
    }

    private inline fun endOf(limit: Long, isEnd: (Long) -> Boolean): Int {
        val end = (0L until limit).firstOrNull(isEnd)
        return (end ?: limit).toInt()
    }
}
