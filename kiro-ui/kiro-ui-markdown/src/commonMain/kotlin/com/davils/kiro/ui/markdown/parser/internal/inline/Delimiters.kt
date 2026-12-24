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

internal class Delimiters(private val pieces: Pieces) {
    private var pushed: Int = 0

    var last: Delimiter? = null
        private set

    fun push(piece: Piece, run: DelimiterRun) {
        pushed += 1
        val delimiter = Delimiter(
            place = pushed,
            piece = piece,
            mark = run.mark,
            length = run.length,
            isOpening = run.isOpening,
            isClosing = run.isClosing,
            previous = last,
        )
        last?.next = delimiter
        last = delimiter
    }

    fun resolve(bottom: Delimiter?) {
        val ground = bottom?.place ?: 0
        val floors = mutableMapOf<Int, Int>()
        var closer = firstAbove(bottom)
        while (closer != null) {
            val current = closer
            val opener = openerOf(closer = current, floor = floors.getOrElse(current.key) { ground })
            if (opener == null) closer = next(closer = current, floors = floors)
            if (opener != null) closer = joined(opener = opener, closer = current)
        }
        while (last != null && last !== bottom) last?.let(::remove)
    }

    private fun firstAbove(bottom: Delimiter?): Delimiter? {
        var delimiter = last?.takeIf { top -> top !== bottom }
        while (delimiter?.previous != null && delimiter.previous !== bottom) delimiter = delimiter.previous
        return delimiter
    }

    private fun openerOf(closer: Delimiter, floor: Int): Delimiter? {
        if (!closer.isClosing) return null
        var opener = closer.previous
        while (opener != null && opener.place > floor && !opener.opens(closer)) opener = opener.previous
        val found = opener?.takeIf { candidate -> candidate.place > floor }
        return found?.takeIf { pieces.depthOf(after = found.piece, until = closer.piece) < Limits.DEPTH }
    }

    private fun next(closer: Delimiter, floors: MutableMap<Int, Int>): Delimiter? {
        val next = closer.next
        if (!closer.isClosing) return next
        floors[closer.key] = closer.place - 1
        if (!closer.isOpening) remove(closer)
        return next
    }

    private fun joined(opener: Delimiter, closer: Delimiter): Delimiter? {
        val isStrike = closer.mark == Delimiter.STRIKE
        val isDouble = opener.left >= 2 && closer.left >= 2
        val used = closer.left.takeIf { isStrike } ?: 2.takeIf { isDouble } ?: 1
        while (closer.previous !== opener) closer.previous?.let(::remove)
        pieces.wrap(after = opener.piece, until = closer.piece) { content ->
            styled(content = content, isStrike = isStrike, isStrong = isDouble)
        }
        opener.consume(used)
        closer.consume(used)
        if (opener.left == 0) drop(opener)
        val next = closer.next
        if (closer.left == 0) drop(closer)
        return next.takeIf { closer.left == 0 } ?: closer.takeIf { closer.left > 0 }
    }

    private fun styled(content: List<MarkdownInline>, isStrike: Boolean, isStrong: Boolean): MarkdownInline {
        val struck = MarkdownInline.Strikethrough(content).takeIf { isStrike }
        val strong = MarkdownInline.Strong(content).takeIf { isStrong }
        return struck ?: strong ?: MarkdownInline.Emphasis(content)
    }

    private fun Delimiter.consume(count: Int) {
        left -= count
        piece.text = piece.text.dropLast(count)
    }

    private fun drop(delimiter: Delimiter) {
        pieces.remove(delimiter.piece)
        remove(delimiter)
    }

    private fun remove(delimiter: Delimiter) {
        val before = delimiter.previous
        val behind = delimiter.next
        before?.next = behind
        behind?.previous = before
        if (delimiter === last) last = before
    }
}
