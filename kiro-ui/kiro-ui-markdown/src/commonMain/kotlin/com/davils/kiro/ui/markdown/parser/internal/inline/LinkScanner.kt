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

package com.davils.kiro.ui.markdown.parser.internal.inline

private const val LONGEST_LABEL: Int = 999
private const val NESTED: Int = 32

private val TitleMarks: Map<Char, Char> = mapOf('"' to '"', '\'' to '\'', '(' to ')')

private val Depths: Map<Char, Int> = mapOf('(' to 1, ')' to -1)

internal class LinkScanner(private val text: String) {
    fun label(start: Int): Scanned<String>? {
        if (text.getOrNull(start) != '[') return null
        val limit = minOf(a = text.length, b = start + LONGEST_LABEL + 2)
        var end = start + 1
        while (end < limit && text[end] !in "[]") end += stepAt(end)
        val isClosed = end < limit && text[end] == ']'
        return within(start = start, end = end).takeIf { isClosed }
    }

    fun definitionAt(start: Int): LinkDefinition? {
        val label = label(start)?.takeIf { found -> found.value.isNotBlank() && text.getOrNull(found.end) == ':' }
        val destination = label?.let { found -> destination(afterSpace(found.end + 1)) } ?: return null
        val title = titleAfter(destination)?.takeIf { found -> lineEnd(found.end) != null }
        val end = lineEnd(title?.end ?: destination.end)
        val target = LinkTarget(destination = destination.value, title = title?.value)
        return end?.let { last -> LinkDefinition(label = normalized(label.value), target = target, end = last) }
    }

    private fun titleAfter(destination: Scanned<String>): Scanned<String>? {
        val gap = afterSpace(destination.end)
        return title(gap).takeIf { gap > destination.end }
    }

    private fun within(start: Int, end: Int): Scanned<String> =
        Scanned(value = text.substring(startIndex = start + 1, endIndex = end), end = end + 1)

    private fun unescapedWithin(start: Int, end: Int): Scanned<String> {
        val inside = within(start = start, end = end)
        return Scanned(value = unescaped(inside.value), end = inside.end)
    }

    fun target(start: Int): Scanned<LinkTarget>? {
        val open = text.getOrNull(start)?.takeIf { character -> character == '(' }
        val destination = open?.let { destination(afterSpace(start + 1)) } ?: return null
        val title = titleAfter(destination)
        val end = afterSpace(title?.end ?: destination.end)
        val target = LinkTarget(destination = destination.value, title = title?.value)
        return Scanned(value = target, end = end + 1).takeIf { text.getOrNull(end) == ')' }
    }

    private fun destination(start: Int): Scanned<String>? {
        if (text.getOrNull(start) == '<') return bracketed(start)
        var end = start
        var depth = 0
        while (end < text.length && depth <= NESTED && !isDestinationEnd(character = text[end], depth = depth)) {
            depth += Depths[text[end]] ?: 0
            end += stepAt(end)
        }
        val isEmpty = end == start && text.getOrNull(end) != ')'
        val found = Scanned(value = unescaped(text.substring(startIndex = start, endIndex = end)), end = end)
        return found.takeIf { depth == 0 && !isEmpty }
    }

    private fun bracketed(start: Int): Scanned<String>? {
        var end = start + 1
        while (end < text.length && text[end] !in "<>\n") end += stepAt(end)
        return unescapedWithin(start = start, end = end).takeIf { text.getOrNull(end) == '>' }
    }

    private fun title(start: Int): Scanned<String>? {
        val open = text.getOrNull(start)
        val close = TitleMarks[open] ?: return null
        var end = start + 1
        while (end < text.length && text[end] != close && !isNested(character = text[end], open = open)) {
            end += stepAt(end)
        }
        return unescapedWithin(start = start, end = end).takeIf { text.getOrNull(end) == close }
    }

    private fun isNested(character: Char, open: Char?): Boolean = open == '(' && character == '('

    private fun isDestinationEnd(character: Char, depth: Int): Boolean {
        val isClosing = character == ')' && depth == 0
        return isClosing || character <= ' ' || character == DELETE
    }

    private fun stepAt(index: Int): Int {
        val isEscape = text[index] == '\\' && text.getOrNull(index + 1)?.let(::isAsciiPunctuation) == true
        return 2.takeIf { isEscape } ?: 1
    }

    private fun afterSpace(start: Int): Int {
        val line = afterBlanks(start)
        if (text.getOrNull(line) != '\n') return line
        return afterBlanks(line + 1)
    }

    private fun afterBlanks(start: Int): Int {
        var index = start
        while (text.getOrNull(index) == ' ' || text.getOrNull(index) == '\t') index += 1
        return index
    }

    private fun lineEnd(start: Int): Int? {
        val end = afterBlanks(start)
        return (end + 1).takeIf { text.getOrNull(end) == '\n' } ?: end.takeIf { end >= text.length }
    }

    private companion object {
        private const val DELETE: Char = '\u007F'
    }
}
