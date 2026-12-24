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

package com.davils.kiro.gradle.glyph.font

private const val LAST_OPERATOR: Int = 21
private const val ESCAPE: Int = 12
private const val REAL: Int = 30
private const val REAL_END: Int = 0xF

internal class FontDictionary(entry: FontEntry) {
    private val values: Map<Int, List<Int>> = read(entry)

    operator fun get(operator: Int): List<Int>? = values[operator]

    private fun read(entry: FontEntry): Map<Int, List<Int>> = buildMap {
        val operands = mutableListOf<Int>()
        var offset = 0
        while (offset < entry.length) {
            val byte = entry.bytes.byte(offset)
            val isEscaped = byte == ESCAPE
            if (byte <= LAST_OPERATOR) {
                val escaped = ESCAPED + entry.bytes.byte(offset + 1)
                put(key = escaped.takeIf { isEscaped } ?: byte, value = operands.toList())
                operands.clear()
                offset += 2.takeIf { isEscaped } ?: 1
                continue
            }
            val number = realOf(entry = entry, offset = offset) ?: FontNumber.read(bytes = entry.bytes, offset = offset)
            operands += number.value
            offset += number.size
        }
    }

    private fun realOf(entry: FontEntry, offset: Int): FontNumber? {
        if (entry.bytes.byte(offset) != REAL) return null
        val end = generateSequence(offset + 1) { next -> next + 1 }
            .first { index -> entry.bytes.byte(index) and REAL_END == REAL_END }
        return FontNumber(value = 0, size = end - offset + 1)
    }

    companion object {
        const val ESCAPED: Int = 100
    }
}
