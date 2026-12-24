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

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.plainText

internal class Brackets(
    private val text: String,
    private val rules: InlineRules,
    private val pieces: Pieces,
    private val delimiters: Delimiters,
) {
    private val scanner = LinkScanner(text)
    private var last: Bracket? = null
    private var linkedUntil: Int = 0

    val isOpen: Boolean get() = last != null

    fun open(piece: Piece, index: Int, isImage: Boolean) {
        last?.hasInner = true
        last = Bracket(
            piece = piece,
            index = index,
            isImage = isImage,
            previous = last,
            delimiter = delimiters.last,
        )
    }

    fun close(position: Int): Int {
        val opener = last
        last = opener?.previous
        val isActive = opener != null && (opener.isImage || opener.index >= linkedUntil)
        val found = opener?.takeIf { isActive }?.let { bracket -> matched(opener = bracket, position = position) }
        if (found != null) return found
        if (opener?.isDeep == true) opener.previous?.isDeep = true
        pieces.add("]")
        return position + 1
    }

    private fun matched(opener: Bracket, position: Int): Int? {
        val label = inside(opener = opener, end = position).takeUnless { opener.isImage }
        val note = label?.let(rules::footnote)
        if (note != null) return noted(opener = opener, label = note, end = position + 1)
        return targetAt(opener = opener, position = position)?.let { target ->
            linked(opener = opener, target = target.value)
            target.end
        }
    }

    private fun targetAt(opener: Bracket, position: Int): Scanned<LinkTarget>? {
        val target = scanner.target(position + 1) ?: reference(opener = opener, position = position)
        return target?.takeUnless { isTooDeep(opener) }
    }

    private fun isTooDeep(opener: Bracket): Boolean {
        val isKnown = opener.isDeep
        if (!isKnown) opener.isDeep = pieces.depthOf(after = opener.piece, until = null) >= Limits.DEPTH
        return opener.isDeep
    }

    private fun reference(opener: Bracket, position: Int): Scanned<LinkTarget>? {
        val label = scanner.label(position + 1)
        val written = label?.run { value.takeIf { name -> name.isNotEmpty() } }
        val name = written ?: inside(opener = opener, end = position)?.takeIf { shown -> shown.isNotBlank() }
        val target = name?.let(rules::link)
        return target?.let { found -> Scanned(value = found, end = label?.end ?: position.inc()) }
    }

    private fun noted(opener: Bracket, label: String, end: Int): Int {
        delimiters.resolve(opener.delimiter)
        pieces.wrap(after = opener.piece, until = null) { MarkdownInline.FootnoteReference(label) }
        pieces.remove(opener.piece)
        return end
    }

    private fun linked(opener: Bracket, target: LinkTarget) {
        delimiters.resolve(opener.delimiter)
        pieces.wrap(after = opener.piece, until = null) { content ->
            inlineOf(isImage = opener.isImage, target = target, content = content)
        }
        pieces.remove(opener.piece)
        if (!opener.isImage) linkedUntil = opener.index
    }

    private fun inlineOf(isImage: Boolean, target: LinkTarget, content: List<MarkdownInline>): MarkdownInline {
        if (isImage) {
            return MarkdownInline.Image(
                destination = target.destination,
                title = target.title,
                description = content.plainText(),
            )
        }
        return MarkdownInline.Link(destination = target.destination, title = target.title, content = content)
    }

    private fun inside(opener: Bracket, end: Int): String? {
        val isLabel = !opener.hasInner && end - opener.index <= LONGEST
        return text.takeIf { isLabel }?.substring(startIndex = opener.index, endIndex = end)
    }

    private companion object {
        private const val LONGEST: Int = 999
    }
}
