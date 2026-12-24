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
import com.davils.kiro.ui.code.highlight.TokenKind

private const val SPACES: String = " \t"
private const val BULLETS: String = "-*+"
private const val NUMBER_ENDS: String = ".)"
private const val EMPHASIS: String = "*_~"
private const val SPECIAL: String = "\\`[!<|*_~"
private const val BOX: Int = 3
private const val ESCAPE: Char = '\\'
private const val TICK: Char = '`'

internal class MarkdownScan(private val line: String) {
    private val tokens = mutableListOf<CodeToken>()
    private val missing = mutableSetOf<String>()
    private var position: Int = 0

    fun tokens(): List<CodeToken> {
        start()
        while (position < line.length) inline()
        return tokens
    }

    private fun start() {
        skipSpaces()
        while (line.getOrNull(position) == '>') {
            add(kind = TokenKind.Comment, length = 1)
            skipSpaces()
        }
        val length = markLength()
        if (length == 0) return
        add(kind = TokenKind.Keyword, length = length)
        skipSpaces()
        val isBox = line.getOrNull(position) == '[' && line.getOrNull(position + 2) == ']'
        if (isBox) add(kind = TokenKind.Annotation, length = BOX)
    }

    private fun markLength(): Int {
        var end = position
        while (line.getOrNull(end)?.isDigit() == true) end += 1
        val digits = end - position
        val marks = NUMBER_ENDS.takeIf { digits > 0 } ?: BULLETS
        val isMark = line.getOrNull(end)?.let { character -> character in marks } == true
        val isFollowed = line.getOrElse(end + 1) { ' ' } == ' '
        return (digits + 1).takeIf { isMark && isFollowed } ?: 0
    }

    private fun inline() {
        when (line[position]) {
            ESCAPE -> position = minOf(a = position + 2, b = line.length)
            TICK -> code()
            '[', '!' -> link()
            '<' -> span(close = ">", kind = TokenKind.Tag)
            in EMPHASIS -> emphasis()
            '|' -> add(kind = TokenKind.Comment, length = 1)
            !in SPECIAL -> position += 1
        }
    }

    private fun code() {
        val mark = runAt(position)
        span(close = mark, kind = TokenKind.Text)
    }

    private fun emphasis() {
        val mark = runAt(position)
        val isOpening = line.getOrNull(position + mark.length)?.isWhitespace() == false
        val isInWord = mark.first() == '_' && line.getOrNull(position - 1)?.isLetterOrDigit() == true
        if (isInWord || !isOpening) {
            position += mark.length
            return
        }
        span(close = mark, kind = TokenKind.Type)
    }

    private fun link() {
        val open = position.inc().takeIf { line[position] == '!' } ?: position
        val middle = indexOf(mark = "](", from = open).takeIf { line.getOrNull(open) == '[' }
        val end = middle?.let { from -> indexOf(mark = ")", from = from) }
        if (middle == null || end == null) {
            position += 1
            return
        }
        add(kind = TokenKind.Function, length = middle + 1 - position)
        add(kind = TokenKind.Text, length = end + 1 - position)
    }

    private fun span(close: String, kind: TokenKind) {
        val start = position + close.length
        val end = indexOf(mark = close, from = start)
        if (end == null) position = start
        if (end != null) add(kind = kind, length = end + close.length - position)
    }

    private fun indexOf(mark: String, from: Int): Int? {
        if (mark in missing) return null
        val found = line.indexOf(string = mark, startIndex = from).takeIf { index -> index >= 0 }
        if (found == null) missing += mark
        return found
    }

    private fun runAt(index: Int): String {
        var end = index
        while (end < line.length && line[end] == line[index]) end += 1
        return line.substring(startIndex = index, endIndex = end)
    }

    private fun add(kind: TokenKind, length: Int) {
        tokens += CodeToken(kind = kind, start = position, end = position + length)
        position += length
    }

    private fun skipSpaces() {
        while (line.getOrNull(position)?.let { character -> character in SPACES } == true) position += 1
    }
}
