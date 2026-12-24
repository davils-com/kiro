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

import com.davils.kiro.ui.markdown.document.MarkdownInline

private const val WEB: String = "www."
private const val PLAIN: String = "http"
private const val TRAILING: String = "?!.,:*_~'\""
private const val BEFORE_WEB: String = "*_~("
private const val NOTHING: Char = '\u0000'
private const val LOCAL: String = ".-_+"
private const val LONGEST_HOST: Int = 253

private val Pairs: List<Pair<Char, Char>> = listOf('(' to ')', '[' to ']')
private val Schemes: List<String> = listOf(PLAIN, "https", "ftp").map { name -> "$name://" }

internal object BareLinks {
    fun at(text: String, start: Int): Scanned<MarkdownInline.Link>? {
        val scheme = Schemes.firstOrNull { mark -> text.startsWith(mark, startIndex = start, ignoreCase = true) }
        val before = text.getOrNull(start - 1)
        val isWeb = text.startsWith(prefix = WEB, startIndex = start, ignoreCase = true)
        val isApart = before == null || before.isWhitespace() || before in BEFORE_WEB
        val hasScheme = scheme != null && before?.isLetterOrDigit() != true
        val isPlain = isWeb && isApart
        val host = start.takeIf { hasScheme || isPlain }?.plus(scheme.orEmpty().length)
        val hostEnd = host?.let { from -> hostEnd(text = text, start = from, isShort = scheme != null) } ?: return null
        val end = trimmedEnd(text = text, start = start, end = pathEnd(text = text, start = hostEnd))
        val address = text.substring(startIndex = start, endIndex = end)
        val destination = address.takeIf { scheme != null } ?: "$PLAIN://$address"
        return Scanned(value = linkOf(text = address, destination = destination), end = end)
    }

    fun within(inlines: List<MarkdownInline>): List<MarkdownInline> = inlines.flatMap { inline ->
        when (inline) {
            is MarkdownInline.Text -> split(inline)
            is MarkdownInline.Strong -> listOf(MarkdownInline.Strong(within(inline.content)))
            is MarkdownInline.Emphasis -> listOf(MarkdownInline.Emphasis(within(inline.content)))
            is MarkdownInline.Strikethrough -> listOf(MarkdownInline.Strikethrough(within(inline.content)))
            is MarkdownInline.Link, is MarkdownInline.Image, is MarkdownInline.Code -> listOf(inline)
            is MarkdownInline.Html, is MarkdownInline.Custom -> listOf(inline)
            is MarkdownInline.LineBreak, is MarkdownInline.SoftBreak -> listOf(inline)
            is MarkdownInline.FootnoteReference -> listOf(inline)
        }
    }

    private fun split(inline: MarkdownInline.Text): List<MarkdownInline> {
        val text = inline.text
        val found = mutableListOf<MarkdownInline>()
        var taken = 0
        var index = 0
        while (index < text.length) {
            val link = linkAt(text = text, index = index, taken = taken)
            if (link != null) {
                val start = link.end - link.value.length
                if (start > taken) found += MarkdownInline.Text(text.substring(startIndex = taken, endIndex = start))
                found += link.value.link
                taken = link.end
            }
            index = maxOf(a = index + 1, b = taken)
        }
        if (found.isEmpty()) return listOf(inline)
        if (taken < text.length) found += MarkdownInline.Text(text.substring(taken))
        return found
    }

    private fun linkAt(text: String, index: Int, taken: Int): Scanned<BareLink>? {
        if (text[index] == '@') return mailAt(text = text, index = index, taken = taken)
        val link = at(text = text, start = index).takeIf { text[index] in "hwfHWF" }
        return link?.let { found ->
            Scanned(value = BareLink(link = found.value, length = found.end - index), end = found.end)
        }
    }

    private fun mailAt(text: String, index: Int, taken: Int): Scanned<BareLink>? {
        var start = index
        while (start > taken && isLocal(text[start - 1])) start -= 1
        var end = index + 1
        while (end < text.length && (isAsciiLetterOrDigit(text[end]) || text[end] in "-_.")) end += 1
        while (end > index + 1 && text[end - 1] == '.') end -= 1
        val domain = text.substring(startIndex = index + 1, endIndex = end)
        val isDomain = '.' in domain && domain.last() !in "-_" && domain.split('.').none { part -> part.isEmpty() }
        if (start == index || !isDomain) return null
        val address = text.substring(startIndex = start, endIndex = end)
        val link = linkOf(text = address, destination = "mailto:$address")
        return Scanned(value = BareLink(link = link, length = end - start), end = end)
    }

    private fun isLocal(character: Char): Boolean = isAsciiLetterOrDigit(character) || character in LOCAL

    private fun hostEnd(text: String, start: Int, isShort: Boolean): Int? {
        val limit = minOf(a = text.length, b = start + LONGEST_HOST + 1)
        var end = start
        while (end < limit && isHost(text[end])) end += 1
        val host = text.substring(startIndex = start, endIndex = end).trimEnd('.')
        val lastDot = host.lastIndexOf('.')
        val domain = host.substring(host.lastIndexOf(char = '.', startIndex = lastDot - 1) + 1)
        val isNamed = host.isNotEmpty() && !host.startsWith('.') && ".." !in host && '_' !in domain
        val isBound = end - start <= LONGEST_HOST
        return end.takeIf { isNamed && isBound && (isShort || lastDot > 0) }
    }

    private fun isHost(character: Char): Boolean = character.isLetterOrDigit() || character in "-_."

    private fun pathEnd(text: String, start: Int): Int {
        var end = start
        while (end < text.length && !text[end].isWhitespace() && text[end] != '<') end += 1
        return end
    }

    private fun trimmedEnd(text: String, start: Int, end: Int): Int {
        val address = text.substring(startIndex = start, endIndex = end)
        val surplus = Pairs.associate { [open, close] -> close to address.countOf(close) - address.countOf(open) }
        val closing = surplus.toMutableMap()
        var length = address.length
        var cut = cutOf(address = address, length = length, closing = closing)
        while (cut > 0) {
            val last = address[length - 1]
            closing[last]?.let { count -> closing[last] = count - 1 }
            length -= cut
            cut = cutOf(address = address, length = length, closing = closing)
        }
        return start + length
    }

    private fun String.countOf(character: Char): Int = count { other -> other == character }

    private fun cutOf(address: String, length: Int, closing: Map<Char, Int>): Int {
        val last = address.getOrElse(length - 1) { NOTHING }
        val isSurplus = closing.getOrElse(last) { 0 } > 0
        val entity = entityLength(address = address, length = length).takeIf { last == ';' }
        val single = 1.takeIf { isSurplus || last in TRAILING }
        return entity ?: single ?: 0
    }

    private fun entityLength(address: String, length: Int): Int {
        var start = length - 2
        while (start > 0 && isAsciiLetterOrDigit(address[start])) start -= 1
        val isEntity = start < length - 2 && address[start.coerceAtLeast(0)] == '&'
        return (length - start).takeIf { isEntity } ?: 0
    }
}
