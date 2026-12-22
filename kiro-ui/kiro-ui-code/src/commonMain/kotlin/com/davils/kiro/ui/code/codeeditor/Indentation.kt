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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.ui.text.TextRange

private const val NEWLINE: Char = '\n'
private const val TAB: Char = '\t'
private const val SPACE: Char = ' '

internal class Indentation(private val unit: String) {
    fun indented(text: String, selection: TextRange): IndentEdit {
        if (selection.collapsed) {
            val at = selection.start
            val inserted = text.substring(startIndex = 0, endIndex = at) + unit + text.substring(startIndex = at)
            return IndentEdit(text = inserted, selection = TextRange(index = at + unit.length))
        }
        val starts = lineStartsOf(text = text, selection = selection)
        val builder = StringBuilder(text)
        starts.asReversed().forEach { start -> builder.insert(start, unit) }
        val from = selection.min + unit.length
        val to = selection.max + unit.length * starts.size
        val moved = TextRange(start = from, end = to).takeUnless { selection.reversed }
            ?: TextRange(start = to, end = from)
        return IndentEdit(text = builder.toString(), selection = moved)
    }

    fun outdented(text: String, selection: TextRange): IndentEdit {
        val starts = lineStartsOf(text = text, selection = selection)
        val removed = starts.map { start -> leadingOf(text = text, start = start) }
        val builder = StringBuilder(text)
        val pairs = starts.zip(removed)
        pairs.asReversed().forEach { (start, count) ->
            builder.deleteRange(startIndex = start, endIndex = start + count)
        }
        val shift = { at: Int ->
            at - pairs.sumOf { (start, count) -> (at - start).coerceIn(minimumValue = 0, maximumValue = count) }
        }
        val moved = TextRange(start = shift(selection.start), end = shift(selection.end))
        return IndentEdit(text = builder.toString(), selection = moved)
    }

    private fun leadingOf(text: String, start: Int): Int {
        if (text.getOrNull(index = start) == TAB) return 1
        val ahead = text.substring(startIndex = start, endIndex = minOf(a = text.length, b = start + unit.length))
        return ahead.takeWhile { character -> character == SPACE }.length
    }

    private fun lineStartsOf(text: String, selection: TextRange): List<Int> {
        val first = text.lastIndexOf(char = NEWLINE, startIndex = selection.min - 1) + 1
        val end = (selection.max - 1).takeIf { !selection.collapsed } ?: selection.max
        val breaks = text.indices.filter { index -> index in first..<end && text[index] == NEWLINE }
        return listOf(first) + breaks.map { index -> index + 1 }
    }
}
