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

internal class TerminalRow(private val line: String, private val part: List<AnsiSpan>?) {
    val spans: List<AnsiSpan> get() = part ?: ansiSpansOf(line)
}

internal fun terminalRowsOf(line: String, length: Int): List<TerminalRow> {
    if (line.length <= length) return listOf(TerminalRow(line = line, part = null))
    val pieces = mutableListOf(mutableListOf<AnsiSpan>())
    var room = length
    ansiSpansOf(line).forEach { span ->
        var start = 0
        while (start < span.text.length) {
            if (room <= 0) {
                pieces += mutableListOf<AnsiSpan>()
                room = length
            }
            val end = endOfRow(text = span.text, start = start, room = room)
            val text = span.text.substring(startIndex = start, endIndex = end)
            pieces.last() += AnsiSpan(text = text, format = span.format)
            room -= end - start
            start = end
        }
    }
    return pieces.map { piece -> TerminalRow(line = line, part = piece) }
}

private fun endOfRow(text: String, start: Int, room: Int): Int {
    val end = minOf(a = start + room, b = text.length)
    val isSplit = end < text.length && text[end - 1].isHighSurrogate() && text[end].isLowSurrogate()
    return end + (1.takeIf { isSplit } ?: 0)
}
