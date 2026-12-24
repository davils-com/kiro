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

package com.davils.kiro.ui.markdown.editor.internal

import androidx.compose.ui.text.TextRange

private const val TICK: Char = '`'
private const val ADDRESS: String = "https://"
private val Schemes: List<String> = listOf("https", "http").map { name -> "$name://" } + "mailto:"

internal class InlineFormatting(private val text: String, selection: TextRange) {
    private val range: TextRange = wordAt(selection).takeIf { selection.collapsed } ?: trimmed(selection)
    private val start: Int = range.min
    private val end: Int = range.max
    private val cursor: Int = selection.start
    private val isCollapsed: Boolean = selection.collapsed
    private val chosen: String = text.substring(startIndex = start, endIndex = end)

    fun marked(mark: String): TextEdit {
        val character = mark.first()
        val outside = minOf(
            a = text.substring(startIndex = 0, endIndex = start).takeLastWhile { it == character }.length,
            b = text.substring(end).takeWhile { it == character }.length,
        )
        val inside = minOf(
            a = chosen.takeWhile { it == character }.length,
            b = chosen.takeLastWhile { it == character }.length,
        ).takeIf { run -> run * 2 < chosen.length } ?: 0
        val isOutside = isMarked(run = outside, mark = mark)
        val isInside = isMarked(run = inside, mark = mark)
        if (!isOutside && !isInside) return wrapped(before = mark, after = mark)
        val around = mark.length.takeIf { isOutside } ?: 0
        return unwrapped(outside = around, inside = mark.length - around)
    }

    fun code(): TextEdit {
        val longest = longestRunOf(text = chosen, character = TICK)
        val gap = " ".takeIf { chosen.startsWith(TICK) || chosen.endsWith(TICK) }.orEmpty()
        val mark = TICK.toString().repeat(longest + 1)
        if (longest == 0) return marked(mark)
        return wrapped(before = mark + gap, after = gap + mark)
    }

    fun link(): TextEdit {
        val isAddress = Schemes.any { scheme -> chosen.startsWith(scheme) } && chosen.none(Char::isWhitespace)
        if (isAddress) {
            val written = "[]($chosen)"
            return TextEdit(start = start, end = end, text = written, selection = TextRange(start + 1))
        }
        val address = start + chosen.length + LINK_MARKS
        return TextEdit(
            start = start,
            end = end,
            text = "[$chosen]($ADDRESS)",
            selection = TextRange(start = address, end = address + ADDRESS.length),
        )
    }

    private fun isMarked(run: Int, mark: String): Boolean {
        val isSingle = mark.length == 1 && mark.first() != TICK
        return run >= mark.length && (!isSingle || run % 2 == 1)
    }

    private fun wrapped(before: String, after: String): TextEdit =
        replaced(from = start, until = end, written = before + chosen + after, shift = before.length)

    private fun unwrapped(outside: Int, inside: Int): TextEdit {
        val kept = chosen.substring(startIndex = inside, endIndex = chosen.length - inside)
        val shift = -maxOf(a = outside, b = inside)
        return replaced(from = start - outside, until = end + outside, written = kept, shift = shift)
    }

    private fun replaced(from: Int, until: Int, written: String, shift: Int): TextEdit {
        val whole = TextRange(start = maxOf(a = start + shift, b = from), end = maxOf(a = end + shift, b = from))
        val selection = TextRange((cursor + shift).coerceAtLeast(from)).takeIf { isCollapsed } ?: whole
        val limit = from + written.length
        val kept = TextRange(start = minOf(a = selection.start, b = limit), end = minOf(a = selection.end, b = limit))
        return TextEdit(start = from, end = until, text = written, selection = kept)
    }

    private fun wordAt(selection: TextRange): TextRange {
        var from = selection.start
        var until = selection.start
        while (from > 0 && text[from - 1].isLetterOrDigit()) from -= 1
        while (until < text.length && text[until].isLetterOrDigit()) until += 1
        return TextRange(start = from, end = until)
    }

    private fun trimmed(selection: TextRange): TextRange {
        var from = selection.min
        var until = selection.max
        while (from < until && text[from].isWhitespace()) from += 1
        while (until > from && text[until - 1].isWhitespace()) until -= 1
        return TextRange(start = from, end = until)
    }

    private companion object {
        private const val LINK_MARKS: Int = 3
    }
}
