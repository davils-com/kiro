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

internal class HtmlScanner(private val text: String) {
    private val missing = mutableSetOf<String>()

    fun endOf(start: Int): Int? {
        val isInstruction = text.startsWith(prefix = "<?", startIndex = start)
        if (isInstruction) return after(mark = "?>", from = start + 2)
        return markupEnd(start) ?: tagEnd(start)
    }

    fun tagEnd(start: Int): Int? {
        val isClosing = text.getOrNull(start + 1) == '/'
        val nameStart = start + (2.takeIf { isClosing } ?: 1)
        val nameEnd = skip(nameStart) { character -> isAsciiLetterOrDigit(character) || character == '-' }
        val isNamed = text.getOrNull(nameStart)?.let(::isAsciiLetter) == true
        val closingEnd = nameEnd.takeIf { isNamed && isClosing }?.let { end -> closed(skipSpace(end)) }
        return closingEnd ?: nameEnd.takeIf { isNamed && !isClosing }?.let(::openTagEnd)
    }

    private fun openTagEnd(start: Int): Int? {
        var end = start
        var attribute = attributeEnd(end)
        while (attribute != null) {
            end = attribute
            attribute = attributeEnd(end)
        }
        val slash = skipSpace(end)
        val isEmpty = text.getOrNull(slash) == '/'
        return closed((slash + 1).takeIf { isEmpty } ?: slash)
    }

    private fun attributeEnd(start: Int): Int? {
        val name = skipSpace(start)
        val end = skip(name) { character -> isAsciiLetterOrDigit(character) || character in "_.:-" }
        val isNamed = text.getOrNull(name)?.let { first -> isAsciiLetter(first) || first in "_:" } == true
        if (name == start || !isNamed) return null
        val equal = skipSpace(end)
        val hasValue = text.getOrNull(equal) == '='
        return valueEnd(skipSpace(equal + 1)).takeIf { hasValue } ?: end.takeUnless { hasValue }
    }

    private fun valueEnd(start: Int): Int? {
        val quote = text.getOrNull(start)
        if (quote == '"' || quote == '\'') return after(mark = quote.toString(), from = start + 1)
        val end = skip(start) { character -> character !in UNQUOTED }
        return end.takeIf { end > start }
    }

    private fun markupEnd(start: Int): Int? {
        val isComment = text.startsWith(prefix = "<!--", startIndex = start)
        val isData = text.startsWith(prefix = "<![CDATA[", startIndex = start)
        val isMarkup = text.startsWith(prefix = "<!", startIndex = start)
        val isDeclaration = isMarkup && text.getOrNull(start + 2)?.let(::isAsciiLetter) == true
        if (isComment) return commentEnd(start)
        val mark = "]]>".takeIf { isData } ?: ">".takeIf { isDeclaration }
        return mark?.let { end -> after(mark = end, from = start) }
    }

    private fun commentEnd(start: Int): Int? {
        val short = listOf("<!-->", "<!--->").firstOrNull { mark -> text.startsWith(prefix = mark, startIndex = start) }
        return short?.let { mark -> start + mark.length } ?: after(mark = "-->", from = start + 2)
    }

    private fun after(mark: String, from: Int): Int? {
        if (mark in missing) return null
        val found = text.indexOf(string = mark, startIndex = from)
        if (found < 0) missing += mark
        return (found + mark.length).takeIf { found >= 0 }
    }

    private fun closed(index: Int): Int? = (index + 1).takeIf { text.getOrNull(index) == '>' }

    private fun skipSpace(start: Int): Int = skip(start) { character -> character in SPACE }

    private inline fun skip(start: Int, isPart: (Char) -> Boolean): Int {
        var index = start
        while (index < text.length && isPart(text[index])) index += 1
        return index
    }

    private companion object {
        private const val SPACE: String = " \t\n"
        private const val UNQUOTED: String = "$SPACE\"'=<>`"
    }
}
