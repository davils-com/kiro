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
import com.davils.kore.core.failure.isolated

private const val SPECIAL: String = "\n\\`*_~[]!<&"
private const val LINK_STARTS: String = "hwfHWF"

internal class InlineParser(private val text: String, private val rules: InlineRules) {
    private val pieces = Pieces()
    private val delimiters = Delimiters(pieces)
    private val brackets = Brackets(text = text, rules = rules, pieces = pieces, delimiters = delimiters)
    private val codes = CodeSpans(text)
    private val html = HtmlScanner(text)
    private var position: Int = 0

    fun parse(): List<MarkdownInline> {
        while (position < text.length) step()
        delimiters.resolve(null)
        val inlines = pieces.all()
        if (!rules.isGitHub) return inlines
        return BareLinks.within(inlines)
    }

    private fun step() {
        val character = text[position]
        val isRead = character in rules.triggers && custom(character)
        if (isRead) return
        when (character) {
            '\n' -> newline()
            '\\' -> escape()
            '`' -> code()
            '*', '_' -> delimiter()
            '~' -> strike()
            '[' -> bracket(isImage = false)
            '!' -> image()
            ']' -> position = brackets.close(position)
            '<' -> angle()
            '&' -> entity()
            !in SPECIAL -> run()
        }
    }

    private fun custom(character: Char): Boolean {
        val match = rules.syntaxes.firstNotNullOfOrNull { syntax ->
            val found = isolated { syntax.takeIf { character in syntax.triggers }?.read(text = text, start = position) }
            found.getOrNull()?.takeIf { read -> read.end in position + 1..text.length }
        }
        if (match == null) return false
        pieces.add(match.inline)
        position = match.end
        return true
    }

    private fun newline() {
        val last = pieces.lastText()
        val before = last?.text.orEmpty()
        val isHard = before.endsWith("  ")
        last?.text = before.trimEnd(' ')
        position += 1
        pieces.add(MarkdownInline.LineBreak().takeIf { isHard } ?: MarkdownInline.SoftBreak())
        skipSpaces()
    }

    private fun escape() {
        val next = text.getOrNull(position + 1)
        val isEscape = next != null && isAsciiPunctuation(next)
        if (next != '\n' && !isEscape) return plain(1)
        position += 2
        if (isEscape) pieces.add(next.toString())
        if (!isEscape) hardBreak()
    }

    private fun hardBreak() {
        pieces.add(MarkdownInline.LineBreak())
        skipSpaces()
    }

    private fun code() {
        val code = codes.codeAt(position) ?: return plain(codes.lengthAt(position))
        pieces.add(MarkdownInline.Code(code.value))
        position = code.end
    }

    private fun delimiter() {
        val run = DelimiterRun.at(text = text, start = position)
        val piece = plainPiece(run.length)
        if (run.isOpening || run.isClosing) delimiters.push(piece = piece, run = run)
    }

    private fun strike() {
        if (rules.isGitHub) return delimiter()
        plain(1)
    }

    private fun bracket(isImage: Boolean) {
        val piece = plainPiece(2.takeIf { isImage } ?: 1)
        brackets.open(piece = piece, index = position, isImage = isImage)
    }

    private fun image() {
        if (text.getOrNull(position + 1) == '[') return bracket(isImage = true)
        plain(1)
    }

    private fun angle() {
        val link = AngleLinks.at(text = text, start = position)
        val end = link?.end ?: html.endOf(position) ?: return plain(1)
        pieces.add(link?.value ?: MarkdownInline.Html(text.substring(startIndex = position, endIndex = end)))
        position = end
    }

    private fun entity() {
        val entity = Entities.at(text = text, start = position) ?: return plain(1)
        pieces.add(entity.value)
        position = entity.end
    }

    private fun run() {
        val link = position.takeIf(::mayLink)?.let { start -> BareLinks.at(text = text, start = start) }
        if (link != null) {
            pieces.add(link.value)
            position = link.end
            return
        }
        var end = position + 1
        while (end < text.length && !isStop(end)) end += 1
        plain(end - position)
    }

    private fun isStop(index: Int): Boolean {
        val character = text[index]
        return character in SPECIAL || character in rules.triggers || mayLink(index)
    }

    private fun mayLink(index: Int): Boolean {
        val isStart = text[index] in LINK_STARTS && text.getOrNull(index - 1)?.isLetterOrDigit() != true
        return isStart && rules.isGitHub && !brackets.isOpen
    }

    private fun plain(length: Int) {
        plainPiece(length)
    }

    private fun plainPiece(length: Int): Piece {
        val start = position
        position += length
        return pieces.add(text.substring(startIndex = start, endIndex = position))
    }

    private fun skipSpaces() {
        while (text.getOrNull(position)?.let { it == ' ' || it == '\t' } == true) position += 1
    }
}
