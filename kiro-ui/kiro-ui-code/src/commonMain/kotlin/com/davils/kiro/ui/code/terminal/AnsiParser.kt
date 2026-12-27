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

package com.davils.kiro.ui.code.terminal

private const val ESCAPE: Char = '\u001B'
private const val BRACKET: Char = '['
private const val EXTENDED_FOREGROUND: Int = 38
private const val EXTENDED_BACKGROUND: Int = 48
private const val INDEXED: Int = 5
private const val DIRECT: Int = 2
private const val DIRECT_LENGTH: Int = 4
private const val INDEXED_LENGTH: Int = 2
private const val PALETTE_SIZE: Int = 16
private const val BELL: Char = '\u0007'
private const val TERMINATOR: Char = '\\'
private const val CHARSET_LENGTH: Int = 3
private val finals: CharRange = '@'..'~'
private val parameters: CharRange = ' '..'?'
private val strings: Set<Char?> = setOf(']', 'P', 'X', '^', '_')
private val charsets: Set<Char?> = setOf('(', ')', '*', '+', '-', '.', '/', '#', ' ')
private val singles: Set<Char?> = setOf('7', '8', '=', '>', 'c', 'D', 'E', 'H', 'M', 'N', 'O', 'Z', '\\')
private val lengths: Map<Int, Int> = mapOf(INDEXED to INDEXED_LENGTH, DIRECT to DIRECT_LENGTH)

internal fun ansiSpansOf(line: String): List<AnsiSpan> {
    val spans = mutableListOf<AnsiSpan>()
    val text = StringBuilder()
    var format = AnsiFormat()
    var index = 0
    while (index < line.length) {
        val sequence = sequenceAt(line = line, index = index)
        if (sequence == null) {
            text.append(line[index])
            index += 1
            continue
        }
        val next = sequence.apply(format)
        if (next !== format && text.isNotEmpty()) {
            spans += AnsiSpan(text = text.toString(), format = format)
            text.clear()
        }
        format = next
        index = sequence.end
    }
    if (text.isNotEmpty()) spans += AnsiSpan(text = text.toString(), format = format)
    return spans
}

internal fun plainTextOf(line: String): String = ansiSpansOf(line).joinToString(separator = "") { span -> span.text }

private fun sequenceAt(line: String, index: Int): AnsiSequence? {
    if (line[index] != ESCAPE) return null
    return controlAt(line = line, index = index) ?: skippedAt(line = line, index = index)
}

private fun skippedAt(line: String, index: Int): AnsiSequence {
    val kind = line.getOrNull(index + 1)
    val ends = listOf(
        kind.takeIf { found -> found in strings }?.let { endOfString(line = line, start = index + 2) },
        (index + CHARSET_LENGTH).takeIf { kind in charsets },
        (index + 2).takeIf { kind in singles },
    )
    val end = ends.firstNotNullOfOrNull { found -> found } ?: index + 1
    return AnsiSequence(end = end.coerceAtMost(line.length), final = ESCAPE, codes = emptyList())
}

private fun endOfString(line: String, start: Int): Int {
    val end = (start until line.length).firstOrNull { at -> line[at] == BELL || line[at] == ESCAPE }
        ?: return line.length
    val isLong = line[end] == ESCAPE && line.getOrNull(end + 1) == TERMINATOR
    return end + (2.takeIf { isLong } ?: 1.takeIf { line[end] == BELL } ?: 0)
}

private fun controlAt(line: String, index: Int): AnsiSequence? {
    val start = index + 2
    val end = (start until line.length).firstOrNull { at -> line[at] !in parameters }
    if (line.getOrNull(index + 1) != BRACKET || end == null || line[end] !in finals) return null
    val parts = line.substring(startIndex = start, endIndex = end).split(';')
    return AnsiSequence(end = end + 1, final = line[end], codes = parts.map { part -> part.toIntOrNull() ?: 0 })
}

internal fun selectedFormatOf(format: AnsiFormat, codes: List<Int>): AnsiFormat {
    var result = format
    var index = 0
    while (index < codes.size) {
        val code = codes[index]
        val isExtended = code == EXTENDED_FOREGROUND || code == EXTENDED_BACKGROUND
        if (!isExtended) {
            result = result.with(code)
            index += 1
            continue
        }
        result = extended(format = result, codes = codes, index = index)
        index += 1 + lengthOf(mode = codes.getOrNull(index + 1))
    }
    return result
}

private fun extended(format: AnsiFormat, codes: List<Int>, index: Int): AnsiFormat {
    val isIndexed = codes.getOrNull(index + 1) == INDEXED
    val value = codes.getOrNull(index + 2)
    val color = value?.takeIf { isIndexed && value in 0 until PALETTE_SIZE } ?: return format
    return format.withForeground(color).takeIf { codes[index] == EXTENDED_FOREGROUND } ?: format.withBackground(color)
}

private fun lengthOf(mode: Int?): Int = mode?.let { known -> lengths[known] ?: 1 } ?: 0
