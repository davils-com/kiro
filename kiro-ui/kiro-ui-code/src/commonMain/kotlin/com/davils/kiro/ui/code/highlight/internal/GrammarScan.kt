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

import com.davils.kiro.ui.code.highlight.CodeToken
import com.davils.kiro.ui.code.highlight.LineState
import com.davils.kiro.ui.code.highlight.RegionStart
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.TokenizedLine

private const val DOT: Char = '.'
private const val CALL: Char = '('
private const val PATH: Char = '/'

internal class GrammarScan(private val grammar: Grammar, private val line: String) {
    private val tokens = mutableListOf<CodeToken>()
    private val indent: Int = line.indexOfFirst { character -> !character.isWhitespace() }
    private var position: Int = 0

    fun run(state: LineState): TokenizedLine {
        var open = OpenRegion.of(state = state, grammar = grammar)?.let { region -> inside(open = region, start = 0) }
        while (open == null && position < line.length) open = step()
        return TokenizedLine(tokens = tokens, state = open?.toState() ?: LineState.Start)
    }

    private fun step(): OpenRegion? {
        val index = grammar.regions.indexOfFirst(::isStarting)
        if (index >= 0) return entered(index)
        val character = line[position]
        val start = position
        when {
            character == grammar.annotationMark && isWordAt(position + 1) -> annotation()
            character.isDigit() -> number()
            isWordStart(character) -> word()
        }
        if (position == start) position += 1
        return null
    }

    private fun isStarting(region: Region): Boolean =
        line.startsWith(prefix = region.open, startIndex = position) && isPlaced(region.start)

    private fun isPlaced(start: RegionStart): Boolean = when (start) {
        RegionStart.Anywhere -> true
        RegionStart.AfterSpace -> position == 0 || line[position - 1].isWhitespace()
        RegionStart.LineStart -> position == indent
    }

    private fun entered(index: Int): OpenRegion? {
        val start = position
        position += grammar.regions[index].open.length
        return inside(open = OpenRegion(index = index, depth = 1), start = start)
    }

    private fun inside(open: OpenRegion, start: Int): OpenRegion? {
        val region = grammar.regions[open.index]
        var depth = open.depth
        while (depth > 0 && position < line.length) {
            depth += moved(region)
        }
        position = position.coerceAtMost(line.length)
        val isKey = depth == 0 && region.kind == TokenKind.Text && isKeyBefore(position)
        add(kind = TokenKind.Property.takeIf { isKey } ?: region.kind, start = start)
        return OpenRegion(index = open.index, depth = depth).takeIf { depth > 0 && region.isMultiline }
    }

    private fun moved(region: Region): Int {
        val close = region.close
        val isEscape = line[position] == region.escape
        val isClosing = !isEscape && close != null && line.startsWith(prefix = close, startIndex = position)
        val isOpening = !isEscape && region.isNested && line.startsWith(prefix = region.open, startIndex = position)
        var length = 1
        when {
            close == null -> length = line.length
            isEscape -> length = 2
            isClosing -> length = close.length
            isOpening -> length = region.open.length
        }
        position += length
        return depthChange(isOpening = isOpening, isClosing = isClosing)
    }

    private fun depthChange(isOpening: Boolean, isClosing: Boolean): Int {
        if (isClosing) return -1
        return 1.takeIf { isOpening } ?: 0
    }

    private fun annotation() {
        val start = position
        position += 1
        advance { character ->
            val isPath = character == DOT && isWordAt(position + 1)
            isPath || grammar.isWord(character)
        }
        add(kind = TokenKind.Annotation, start = start)
    }

    private fun number() {
        val start = position
        advance { character ->
            val isFraction = character == DOT && line.getOrNull(position + 1)?.isDigit() == true
            character.isLetterOrDigit() || character == '_' || isFraction
        }
        add(kind = TokenKind.Number, start = start)
    }

    private fun word() {
        val start = position
        advance(grammar::isWord)
        val word = line.substring(startIndex = start, endIndex = position)
        kindOf(word)?.let { kind -> add(kind = kind, start = start) }
    }

    private fun kindOf(word: String): TokenKind? {
        val folded = word.takeIf { grammar.isCaseSensitive } ?: word.lowercase()
        val isCapital = grammar.areCapitalsTypes && word.first().isUpperCase()
        val isType = isCapital || folded in grammar.types
        val reserved = TokenKind.Keyword.takeIf { folded in grammar.keywords }
        val named = TokenKind.Type.takeIf { isType }
        val called = TokenKind.Function.takeIf { line.getOrNull(position) == CALL }
        return TokenKind.Property.takeIf { isKeyBefore(position) } ?: reserved ?: named ?: called
    }

    private fun isKeyBefore(index: Int): Boolean {
        val separator = grammar.keySeparator ?: return false
        var next = index
        while (next < line.length && line[next].isWhitespace()) next += 1
        val following = line.getOrNull(next + 1)
        return line.getOrNull(next) == separator && following != separator && following != PATH
    }

    private fun isWordStart(character: Char): Boolean {
        val isSign = !character.isLetter() && character != '_'
        val isNumber = isSign && line.getOrNull(position + 1)?.isDigit() == true
        return grammar.isWord(character) && !isNumber
    }

    private fun isWordAt(index: Int): Boolean = line.getOrNull(index)?.let(grammar::isWord) == true

    private inline fun advance(isPart: (Char) -> Boolean) {
        while (position < line.length && isPart(line[position])) position += 1
    }

    private fun add(kind: TokenKind, start: Int) {
        if (position > start) tokens += CodeToken(kind = kind, start = start, end = position)
    }
}
