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

package com.davils.kiro.ui.code.highlight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import com.davils.kiro.ui.components.codeblock.CodeHighlighter

private const val LONGEST_LINE: Int = 10_000

/**
 * Colors code by the rules of a [CodeLanguage].
 *
 * A line of more than ten thousand characters, as in a minified file, stays plain, and what is open before it is open
 * after it.
 *
 * @property language the language of the code.
 * @property style how the parts of a line look.
 * @since 1.0.0
 */
public class LanguageHighlighter(
    public val language: CodeLanguage,
    public val style: HighlightStyle,
) : CodeHighlighter {
    override fun highlight(line: String): AnnotatedString =
        styled(line = line, tokens = tokenized(line = line, state = LineState.Start).tokens)

    override fun highlightAll(lines: List<String>): List<AnnotatedString> {
        var state = LineState.Start
        return lines.map { line ->
            val tokenized = tokenized(line = line, state = state)
            state = tokenized.state
            styled(line = line, tokens = tokenized.tokens)
        }
    }

    override fun equals(other: Any?): Boolean =
        other is LanguageHighlighter && language == other.language && style == other.style

    override fun hashCode(): Int = listOf(language, style).hashCode()

    override fun toString(): String = "LanguageHighlighter(language=${language.name})"

    private fun tokenized(line: String, state: LineState): TokenizedLine {
        if (line.length > LONGEST_LINE) return TokenizedLine(tokens = emptyList(), state = state)
        return language.tokenize(line = line, state = state)
    }

    private fun styled(line: String, tokens: List<CodeToken>): AnnotatedString = buildAnnotatedString {
        append(line)
        tokens.forEach { token ->
            val span = style.spans[token.kind]
            val end = token.end.coerceAtMost(line.length)
            if (span != null && token.start < end) addStyle(style = span, start = token.start, end = end)
        }
    }
}

/**
 * Remembers a highlighter for a language in the highlight style of the current theme.
 *
 * @param language the name of the language, or `null` if it is not known.
 * @param languages where the language is looked up.
 * @return the highlighter, or [CodeHighlighter.Plain] if [languages] do not have the language.
 * @since 1.0.0
 */
@Composable
public fun rememberCodeHighlighter(
    language: String?,
    languages: CodeLanguages = CodeLanguages.Default,
): CodeHighlighter {
    val style = highlightStyle()
    return remember(language, languages, style) {
        val found = language?.let { name -> languages[name] }
        found?.let { known -> LanguageHighlighter(language = known, style = style) } ?: CodeHighlighter.Plain
    }
}
