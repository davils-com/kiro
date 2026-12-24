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

private const val COMMENT_OPEN: String = "<!--"
private const val COMMENT_CLOSE: String = "-->"
private const val COMMENT: String = "comment"
private const val TAG: String = "tag"
private const val VALUE: String = "value"
private const val CODE: String = "code"
private const val SEPARATOR: Char = '|'
private const val PARTS: Int = 3
private const val QUOTES: String = "\"'"

private val Modes: Set<String> = setOf(COMMENT, TAG, VALUE, CODE)

internal class MarkupScan(private val line: String, private val embedded: Map<String, CodeLanguage>) {
    private val tokens = mutableListOf<CodeToken>()
    private var position: Int = 0
    private var mode: String = ""
    private var element: String = ""
    private var rest: String = ""

    fun run(state: LineState): TokenizedLine {
        val parts = state.value.split(SEPARATOR, limit = PARTS)
        val known = parts.first()
        mode = known.takeIf { known in Modes }.orEmpty()
        element = parts.getOrElse(1) { "" }
        rest = parts.getOrElse(2) { "" }
        while (position < line.length) step()
        val isPlain = mode.isEmpty()
        val open = listOf(mode, element, rest).joinToString(SEPARATOR.toString())
        return TokenizedLine(tokens = tokens, state = LineState(open.takeUnless { isPlain }.orEmpty()))
    }

    private fun step() {
        when (mode) {
            COMMENT -> comment()
            TAG -> tag()
            VALUE -> value()
            CODE -> code()
        }
        if (mode.isEmpty()) content()
    }

    private fun content() {
        val next = line.indexOf(char = '<', startIndex = position)
        if (next < 0) {
            position = line.length
            return
        }
        position = next
        if (line.startsWith(prefix = COMMENT_OPEN, startIndex = next)) {
            mode = COMMENT
            return
        }
        opened()
    }

    private fun opened() {
        val start = position
        position += 1
        advance { character -> character == '/' || character == '!' || character == '?' }
        val nameStart = position
        advance(::isName)
        if (position == nameStart) return
        element = line.substring(startIndex = nameStart, endIndex = position).lowercase()
        val isClosing = line.getOrNull(start + 1) == '/'
        if (isClosing) element = ""
        add(kind = TokenKind.Tag, start = start)
        mode = TAG
    }

    private fun comment() {
        val start = position
        val end = line.indexOf(string = COMMENT_CLOSE, startIndex = position)
        position = (end + COMMENT_CLOSE.length).takeIf { end >= 0 } ?: line.length
        add(kind = TokenKind.Comment, start = start)
        if (end >= 0) mode = ""
    }

    private fun tag() {
        when (val character = line[position]) {
            '>' -> closed()
            in QUOTES -> quoted(character.toString())
            !in QUOTES -> attribute()
        }
    }

    private fun attribute() {
        val start = position
        advance(::isName)
        add(kind = TokenKind.Property, start = start)
        if (position == start) position += 1
    }

    private fun quoted(mark: String) {
        rest = mark
        mode = VALUE
        value(opening = 1)
    }

    private fun closed() {
        val start = position
        val isEmpty = line.getOrNull(position - 1) == '/'
        position += 1
        add(kind = TokenKind.Tag, start = start)
        rest = ""
        mode = CODE.takeIf { element in embedded && !isEmpty }.orEmpty()
    }

    private fun value(opening: Int = 0) {
        val start = position
        val end = line.indexOf(string = rest, startIndex = position + opening)
        position = (end + 1).takeIf { end >= 0 } ?: line.length
        add(kind = TokenKind.Text, start = start)
        if (end >= 0) mode = TAG
    }

    private fun code() {
        val end = line.indexOf(string = "</$element", startIndex = position, ignoreCase = true)
        val stop = end.takeIf { found -> found >= 0 } ?: line.length
        val part = line.substring(startIndex = position, endIndex = stop)
        embedded[element]?.let { language -> embed(language.tokenize(line = part, state = LineState(rest))) }
        position = stop
        if (end >= 0) mode = ""
    }

    private fun embed(inner: TokenizedLine) {
        inner.tokens.forEach { token ->
            tokens += CodeToken(kind = token.kind, start = position + token.start, end = position + token.end)
        }
        rest = inner.state.value
    }

    private fun isName(character: Char): Boolean = character.isLetterOrDigit() || character in "-_:."

    private inline fun advance(isPart: (Char) -> Boolean) {
        while (position < line.length && isPart(line[position])) position += 1
    }

    private fun add(kind: TokenKind, start: Int) {
        if (position > start) tokens += CodeToken(kind = kind, start = start, end = position)
    }
}
