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

internal class Pieces {
    private val first = Piece(text = "", inline = null, depth = 0)
    private var last: Piece = first

    fun add(text: String): Piece = insert(piece = Piece(text = text, inline = null, depth = 0), after = last)

    fun add(inline: MarkdownInline, depth: Int = 1): Piece =
        insert(piece = Piece(text = "", inline = inline, depth = depth), after = last)

    fun wrap(after: Piece, until: Piece?, make: (List<MarkdownInline>) -> MarkdownInline) {
        val taken = between(after = after, until = until)
        val depth = taken.maxOfOrNull { piece -> piece.depth } ?: 0
        taken.forEach(::remove)
        insert(piece = Piece(text = "", inline = make(merged(taken)), depth = depth + 1), after = after)
    }

    fun depthOf(after: Piece, until: Piece?): Int =
        between(after = after, until = until).maxOfOrNull { piece -> piece.depth } ?: 0

    fun remove(piece: Piece) {
        val before = piece.previous
        val behind = piece.next
        before?.next = behind
        behind?.previous = before
        if (piece === last && before != null) last = before
    }

    fun lastText(): Piece? = last.takeIf { piece -> piece.inline == null && piece !== first }

    fun all(): List<MarkdownInline> = merged(between(after = first, until = null))

    private fun insert(piece: Piece, after: Piece): Piece {
        val behind = after.next
        piece.previous = after
        piece.next = behind
        after.next = piece
        behind?.previous = piece
        if (after === last) last = piece
        return piece
    }

    private fun between(after: Piece, until: Piece?): List<Piece> {
        val behind = generateSequence(after.next) { piece -> piece.next }
        return behind.takeWhile { piece -> piece !== until }.toList()
    }

    private fun merged(pieces: List<Piece>): List<MarkdownInline> {
        val inlines = mutableListOf<MarkdownInline>()
        val text = StringBuilder()
        pieces.forEach { piece ->
            text.append(piece.text)
            if (piece.inline != null) {
                if (text.isNotEmpty()) inlines += MarkdownInline.Text(text.toString())
                text.clear()
                inlines += piece.inline
            }
        }
        if (text.isNotEmpty()) inlines += MarkdownInline.Text(text.toString())
        return inlines
    }
}
