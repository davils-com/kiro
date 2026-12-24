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

package com.davils.kiro.ui.math.tex.internal

private const val ESCAPE: Char = '\\'
private const val COMMENT: Char = '%'

private val Signs: Map<Char, TexTokenKind> = mapOf(
    '{' to TexTokenKind.GroupStart,
    '}' to TexTokenKind.GroupEnd,
    '^' to TexTokenKind.Superscript,
    '_' to TexTokenKind.Subscript,
    '\'' to TexTokenKind.Prime,
    '&' to TexTokenKind.Column,
)

internal class TexScanner(private val source: String) {
    private var position: Int = 0

    fun tokens(): List<TexToken> {
        val tokens = mutableListOf<TexToken>()
        skipGaps()
        while (position < source.length) {
            tokens += next()
            skipGaps()
        }
        tokens += token(kind = TexTokenKind.End, end = position)
        return tokens
    }

    private fun next(): TexToken {
        val character = source[position]
        if (character == ESCAPE) return command()
        val kind = Signs[character] ?: TexTokenKind.Character
        val isPair = character.isHighSurrogate() && source.getOrNull(position + 1)?.isLowSurrogate() == true
        val length = 2.takeIf { isPair } ?: 1
        return token(kind = kind, end = position + length)
    }

    private fun command(): TexToken {
        var end = position + 1
        while (end < source.length && isLetter(source[end])) end += 1
        val isSign = end == position + 1
        val limit = minOf(a = source.length, b = position + 2)
        val name = source.substring(startIndex = position + 1, endIndex = end.takeUnless { isSign } ?: limit)
        val kind = TexTokenKind.Row.takeIf { name == ESCAPE.toString() } ?: TexTokenKind.Command
        val found = TexToken(kind = kind, text = name, start = position, end = position + 1 + name.length)
        position = found.end
        return found
    }

    private fun token(kind: TexTokenKind, end: Int): TexToken {
        val text = source.substring(startIndex = position, endIndex = end)
        val found = TexToken(kind = kind, text = text, start = position, end = end)
        position = end
        return found
    }

    private fun skipGaps() {
        while (position < source.length && isGap(source[position])) {
            val isComment = source[position] == COMMENT
            position += 1
            while (isComment && position < source.length && source[position] != '\n') position += 1
        }
    }

    private fun isGap(character: Char): Boolean = character.isWhitespace() || character == COMMENT

    private fun isLetter(character: Char): Boolean = character in 'a'..'z' || character in 'A'..'Z'
}
