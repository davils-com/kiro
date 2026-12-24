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

package com.davils.kiro.ui.code.highlight.internal

import com.davils.kiro.ui.code.highlight.CodeLanguage
import com.davils.kiro.ui.code.highlight.CodeToken
import com.davils.kiro.ui.code.highlight.LineState
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.TokenizedLine

private const val SHORTEST: Int = 3
private const val DEEPEST: Int = 6
private const val HEADING: Char = '#'
private val Fences: List<Char> = listOf('`', '~')
private val Rules: List<Char> = listOf('-', '*', '_', '=')

internal object MarkdownLanguage : CodeLanguage {
    override val name: String = "markdown"

    override val aliases: Set<String> = setOf("md", "mdown", "mkd")

    override fun tokenize(line: String, state: LineState): TokenizedLine {
        if (state != LineState.Start) return inside(line = line, open = state)
        val fence = fenceOf(line.trimStart())
        val kind = TokenKind.Annotation.takeIf { fence != null }
            ?: TokenKind.Heading.takeIf { isHeading(line) }
            ?: TokenKind.Comment.takeIf { isRule(line) }
        val open = fence?.let(::LineState) ?: LineState.Start
        return kind?.let { found -> whole(line = line, kind = found, state = open) }
            ?: TokenizedLine(MarkdownScan(line).tokens())
    }

    private fun inside(line: String, open: LineState): TokenizedLine {
        val fence = line.trim()
        val isClosed = fence.startsWith(open.value) && fence.all { character -> character == open.value.first() }
        if (isClosed) return whole(line = line, kind = TokenKind.Annotation)
        return whole(line = line, kind = TokenKind.Text, state = open)
    }

    private fun whole(line: String, kind: TokenKind, state: LineState = LineState.Start): TokenizedLine {
        val token = CodeToken(kind = kind, start = 0, end = line.length).takeIf { line.isNotEmpty() }
        return TokenizedLine(tokens = listOfNotNull(token), state = state)
    }

    private fun fenceOf(line: String): String? {
        val mark = line.firstOrNull()?.takeIf { character -> character in Fences }
        val fence = line.takeWhile { character -> character == mark }
        val isBroken = mark == Fences.first() && mark in line.substring(fence.length)
        return fence.takeIf { fence.length >= SHORTEST && !isBroken }
    }

    private fun isHeading(line: String): Boolean {
        val rest = line.trimStart()
        val level = rest.takeWhile { character -> character == HEADING }.length
        return level in 1..DEEPEST && rest.getOrElse(level) { ' ' } == ' '
    }

    private fun isRule(line: String): Boolean {
        val marks = line.filterNot { character -> character == ' ' }
        val mark = marks.firstOrNull()
        return marks.length >= SHORTEST && mark in Rules && marks.all { character -> character == mark }
    }
}
