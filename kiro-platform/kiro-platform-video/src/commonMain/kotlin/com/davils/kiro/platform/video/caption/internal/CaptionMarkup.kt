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

package com.davils.kiro.platform.video.caption.internal

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.caption.CaptionSpan

internal class CaptionMarkup private constructor(private val text: String) {
    private val spans = mutableListOf<CaptionSpan>()
    private val piece = StringBuilder()
    private val open = mutableListOf<CaptionTag>()
    private val lastEnd = text.lastIndexOf('>')
    private var place = 0
    private var left = Limits.LETTERS

    private fun read(): List<CaptionSpan> {
        while (place < text.length && left > 0) step()
        finish()
        return spans
    }

    private fun step() {
        val letter = text[place]
        val isTag = letter == '<' && place < lastEnd
        if (isTag) return tag(text.indexOf(char = '>', startIndex = place))
        val [name, meaning] = entities.entries.firstOrNull { [name, _] ->
            letter == '&' && text.startsWith(prefix = name, startIndex = place)
        } ?: return keep(letter)
        piece.append(meaning)
        place += name.length
        left--
    }

    private fun keep(letter: Char) {
        val isCut = left == 1 && letter.isHighSurrogate()
        if (!isCut) piece.append(letter)
        place++
        left--
    }

    private fun tag(end: Int) {
        val name = text.substring(startIndex = place + 1, endIndex = end)
        place = end + 1
        val isFull = spans.size == Limits.SPANS - 1
        if (isFull) return
        finish()
        val isClosing = name.startsWith('/')
        val letters = name.drop(1).takeIf { isClosing } ?: name
        val word = letters.take(KIND).takeWhile(Char::isLetter)
        val kind = word.lowercase()
        if (isClosing) return close(kind)
        val isKept = kind in kinds && open.size < Limits.SPANS
        if (isKept) open += CaptionTag(kind = kind, voice = voiceOf(name).takeIf { kind == VOICE })
    }

    private fun close(kind: String) {
        val last = open.indexOfLast { tag -> tag.kind == kind }
        if (last >= 0) open.removeAt(last)
    }

    private fun isOpen(kind: String): Boolean = open.any { tag -> tag.kind == kind }

    private fun finish() {
        if (piece.isEmpty()) return
        spans += CaptionSpan(
            text = piece.toString(),
            isBold = isOpen("b"),
            isItalic = isOpen("i"),
            isUnderlined = isOpen("u"),
            voice = open.lastOrNull { tag -> tag.kind == VOICE }?.voice,
        )
        piece.clear()
    }

    private fun voiceOf(name: String): String? {
        val said = name.dropWhile { letter -> !letter.isWhitespace() }.trim()
        return said.take(Limits.VOICE).ifEmpty { null }
    }

    companion object {
        private const val VOICE: String = "v"
        private const val KIND: Int = 2
        private val kinds: Set<String> = setOf("b", "i", "u", VOICE)

        private val entities: Map<String, String> = mapOf(
            "&amp;" to "&",
            "&lt;" to "<",
            "&gt;" to ">",
            "&nbsp;" to "\u00A0",
            "&lrm;" to "\u200E",
            "&rlm;" to "\u200F",
        )

        fun spansOf(text: String): List<CaptionSpan> = CaptionMarkup(text).read()
    }
}
