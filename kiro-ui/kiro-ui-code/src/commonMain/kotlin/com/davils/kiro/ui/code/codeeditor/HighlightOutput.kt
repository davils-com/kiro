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

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.ui.text.AnnotatedString
import com.davils.kiro.ui.components.codeblock.CodeHighlighter

private const val NEWLINE: Char = '\n'

internal class HighlightOutput(private val highlighter: CodeHighlighter) : OutputTransformation {
    private var known: Map<String, AnnotatedString> = emptyMap()

    override fun TextFieldBuffer.transformOutput() {
        val lines = asCharSequence().split(NEWLINE)
        val offsets = lines.runningFold(initial = 0) { offset, line -> offset + line.length + 1 }
        known = lines.toSet().associateWith { line -> known[line] ?: highlighter.highlight(line) }
        lines.forEachIndexed { index, line ->
            addStyles(line = line, styled = known.getValue(line), offset = offsets[index])
        }
    }

    private fun TextFieldBuffer.addStyles(line: String, styled: AnnotatedString, offset: Int) {
        styled.spanStyles.forEach { range ->
            val start = offset + range.start.coerceAtMost(maximumValue = line.length)
            val end = offset + range.end.coerceAtMost(maximumValue = line.length)
            if (start < end) addStyle(spanStyle = range.item, start = start, end = end)
        }
    }
}
