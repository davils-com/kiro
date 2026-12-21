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

package com.davils.kiro.gallery.page

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.davils.kiro.ui.components.codeblock.CodeHighlighter

private const val LITERALS: Int = 4

private val Tokens: Regex = Regex(
    pattern = """(//.*$)|("(?:\\.|[^"\\])*")|(@[A-Za-z_][\w.]*)|(\b\d[\d_]*(?:\.\d+)?[fFL]?\b)|(\b[A-Za-z_]\w*\b)""",
)

private val Keywords: Set<String> = setOf(
    "abstract", "as", "by", "catch", "class", "companion", "const", "data", "do", "enum", "false", "finally", "for",
    "fun", "if", "import", "in", "interface", "internal", "is", "null", "object", "open", "override", "package",
    "private", "public", "return", "sealed", "super", "suspend", "this", "throw", "true", "try", "val", "var", "when",
    "while",
)

internal class KotlinHighlighter(private val palette: CodePalette) : CodeHighlighter {
    override fun highlight(line: String): AnnotatedString = buildAnnotatedString {
        append(line)
        Tokens.findAll(line).forEach { match ->
            colorOf(match)?.let { color ->
                addStyle(style = SpanStyle(color = color), start = match.range.first, end = match.range.last + 1)
            }
        }
    }

    private fun colorOf(match: MatchResult): Color? {
        val groups = match.groupValues
        val literal = (1..LITERALS).firstOrNull { index -> groups[index].isNotEmpty() }
        if (literal != null) return palette.literals[literal - 1]
        val word = match.value
        val keyword = palette.keyword.takeIf { word in Keywords }
        return keyword ?: palette.type.takeIf { word.first().isUpperCase() }
    }
}
