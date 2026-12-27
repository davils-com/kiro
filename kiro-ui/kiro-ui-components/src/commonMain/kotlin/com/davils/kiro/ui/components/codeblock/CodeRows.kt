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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.ui.text.AnnotatedString

private const val LINE_BREAK: String = "\n"

internal class CodeRows(val shown: List<CodeRow>, val hidden: Long)

internal fun codeRowsOf(code: String, highlighter: CodeHighlighter, limit: Long, length: Int): CodeRows {
    val wanted = limit.coerceAtLeast(minimumValue = 1L)
    val room = length.coerceAtLeast(minimumValue = 1)
    val lines = mutableListOf<String>()
    var total = 0L
    val source = code.removeSuffix(LINE_BREAK).splitToSequence(LINE_BREAK)
    source.forEach { line ->
        if (total < wanted) lines += line
        total += piecesIn(length = line.length, room = room)
    }
    val rows = highlighter.highlightAll(lines).flatMapIndexed { index, line -> rowsOf(line, index, room) }
    val shown = rows.take(minOf(a = wanted, b = rows.size.toLong()).toInt())
    return CodeRows(shown = shown, hidden = total - shown.size)
}

private fun piecesIn(length: Int, room: Int): Int = ((length - 1) / room + 1).takeIf { length > 0 } ?: 1

private fun rowsOf(line: AnnotatedString, index: Int, room: Int): List<CodeRow> {
    if (line.length <= room) return listOf(CodeRow(line = index, isFirst = true, text = line))
    return List(piecesIn(length = line.length, room = room)) { part ->
        val start = line.boundaryAt(part.toLong() * room)
        val end = line.boundaryAt((part + 1L) * room)
        CodeRow(line = index, isFirst = part == 0, text = line.subSequence(startIndex = start, endIndex = end))
    }
}

private fun AnnotatedString.boundaryAt(offset: Long): Int {
    if (offset >= length) return length
    val place = offset.toInt()
    return (place - 1).takeIf { place > 1 && this[place].isLowSurrogate() } ?: place
}
