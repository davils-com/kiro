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

private const val QUOTE: String = "> "
private const val DEEPEST: Int = 3
private const val FENCE: Int = 3

internal class LineFormatting(text: String, private val selection: TextRange) {
    private val start: Int = text.lastIndexOf(char = '\n', startIndex = selection.min - 1) + 1
    private val end: Int = endOf(text = text, last = maxOf(a = selection.max - 1, b = selection.min))
    private val lines: List<String> = text.substring(startIndex = start, endIndex = end).split('\n')
    private val isSingle: Boolean = lines.size == 1

    fun heading(): TextEdit {
        val first = LineStart.of(lines.first())
        val level = first.mark.count { character -> character == '#' }
        val next = (level + 1).takeIf { value -> value <= DEEPEST } ?: 0
        return changed { line, _ -> "#".repeat(next) + " ".take(next) + contentOf(line) }
    }

    fun list(kind: LineKind): TextEdit {
        val isListed = written().all { line -> LineStart.of(line).kind == kind }
        if (isListed) return changed { line, _ -> LineStart.of(line).indent + contentOf(line) }
        return changed { line, number -> LineStart.of(line).indent + markOf(kind, number) + contentOf(line) }
    }

    fun quote(): TextEdit {
        val isQuoted = written().all { line -> line.startsWith('>') }
        if (isQuoted) return changed { line, _ -> line.removePrefix(">").removePrefix(" ") }
        return quoted()
    }

    fun codeBlock(): TextEdit {
        val body = lines.joinToString("\n")
        val fence = "`".repeat(maxOf(a = FENCE, b = longestRunOf(text = body, character = '`') + 1))
        val isOpened = lines.size > 1 && lines.first().startsWith("```")
        val isFenced = isOpened && lines.last().isNotBlank() && lines.last().all { character -> character == '`' }
        if (isFenced) return replaced(lines.subList(fromIndex = 1, toIndex = lines.lastIndex).joinToString("\n"))
        val written = "$fence\n$body\n$fence"
        val inside = start + fence.length + 1
        val kept = TextRange(start = inside, end = inside + body.length)
        val cursor = TextRange(selection.start - start + inside)
        return TextEdit(
            start = start,
            end = end,
            text = written,
            selection = cursor.takeIf { selection.collapsed } ?: kept,
        )
    }

    private fun quoted(): TextEdit {
        val written = lines.joinToString("\n") { line -> "$QUOTE${line.trimEnd()}".trimEnd() }
        return replaced(written)
    }

    private fun written(): List<String> = lines.filter { line -> isSingle || line.isNotBlank() }

    private fun contentOf(line: String): String = line.substring(LineStart.of(line).length)

    private fun markOf(kind: LineKind, number: Int): String = when (kind) {
        LineKind.Text, LineKind.Heading -> ""
        LineKind.Bullet -> "- "
        LineKind.Number -> "$number. "
        LineKind.Task -> "- [ ] "
    }

    private fun changed(change: (line: String, number: Int) -> String): TextEdit {
        var number = 0
        val changed = lines.joinToString("\n") { line ->
            val isWritten = isSingle || line.isNotBlank()
            if (isWritten) number += 1
            line.takeUnless { isWritten } ?: change(line, number)
        }
        return replaced(changed)
    }

    private fun replaced(written: String): TextEdit {
        val limit = start + written.length
        val moved = selection.start + written.length - (end - start)
        val cursor = TextRange(moved.coerceIn(minimumValue = start, maximumValue = limit))
        return TextEdit(
            start = start,
            end = end,
            text = written,
            selection = cursor.takeIf { selection.collapsed } ?: TextRange(start = start, end = limit),
        )
    }
}

private fun endOf(text: String, last: Int): Int =
    text.indexOf(char = '\n', startIndex = last).takeIf { index -> index >= 0 } ?: text.length
