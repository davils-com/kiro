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

private val Fences: List<String> = listOf("```", "~~~")

internal object ListContinuation {
    fun edited(text: String, selection: TextRange): TextEdit? {
        val start = text.lastIndexOf(char = '\n', startIndex = selection.start - 1) + 1
        val before = text.substring(startIndex = start, endIndex = selection.start)
        val quote = quoteOf(before)
        val line = LineStart.of(before.substring(quote.length))
        val isListed = quote.isNotEmpty() || line.next.isNotEmpty()
        val isContinued = selection.collapsed && isListed && !isInCode(text.substring(startIndex = 0, endIndex = start))
        if (!isContinued) return null
        val end = text.indexOf(char = '\n', startIndex = selection.start).takeIf { index -> index >= 0 } ?: text.length
        val content = text.substring(startIndex = start + quote.length + line.length, endIndex = end)
        val removed = TextEdit(start = start, end = end, text = "", selection = TextRange(start))
        return removed.takeIf { content.isBlank() }
            ?: continued(position = selection.start, written = "\n$quote${line.indent}${line.next}")
    }

    private fun continued(position: Int, written: String): TextEdit = TextEdit(
        start = position,
        end = position,
        text = written,
        selection = TextRange(position + written.length),
    )

    private fun quoteOf(line: String): String {
        val marks = line.takeWhile { character -> character == '>' || character == ' ' }
        val quote = marks.substring(startIndex = 0, endIndex = marks.lastIndexOf('>') + 1)
        val gap = marks.drop(quote.length).take(1)
        return (quote + gap).takeIf { quote.isNotEmpty() }.orEmpty()
    }

    private fun isInCode(above: String): Boolean {
        var open: String? = null
        above.lineSequence().forEach { line ->
            val mark = Fences.firstOrNull { fence -> line.trimStart().startsWith(fence) }
            val isClosing = mark != null && mark == open
            open = (open ?: mark).takeUnless { isClosing }
        }
        return open != null
    }
}
