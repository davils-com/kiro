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

package com.davils.kiro.ui.markdown.parser.internal.block

private const val DIGITS: Int = 9
private const val SPACES: Int = 5

internal object ListStart : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val isPossible = !cursor.isIndented && !blocks.isDeep
        val isInParagraph = blocks.container is ParagraphNode
        val start = cursor.takeIf { isPossible }
        val marker = start?.let { line -> markerAt(cursor = line, isInParagraph = isInParagraph) } ?: return false
        blocks.closeUnmatched()
        val list = blocks.container as? ListNode
        val isSame = list != null && list.marker.isLike(marker)
        if (!isSame) blocks.open(ListNode(line = blocks.line, marker = marker))
        blocks.open(ItemNode(line = blocks.line, marker = marker))
        return true
    }

    private fun markerAt(cursor: LineCursor, isInParagraph: Boolean): ListMarker? {
        val line = cursor.text.substring(cursor.next)
        val digits = line.takeWhile { character -> character in '0'..'9' }
        val mark = line.getOrNull(digits.length)
        val marks = setOf('.', ')').takeIf { digits.isNotEmpty() } ?: setOf('-', '+', '*')
        val rest = line.drop(digits.length + 1)
        val isEnded = rest.isEmpty() || isSpace(rest.first())
        val number = digits.toIntOrNull()
        val isInterrupting = rest.isNotBlank() && (number == null || number == 1)
        val isMarker = mark in marks && isEnded && digits.length <= DIGITS && (!isInParagraph || isInterrupting)
        if (mark == null || !isMarker) return null
        val offset = cursor.indent
        val padding = paddingAfter(cursor = cursor, width = digits.length + 1)
        return ListMarker(mark = mark, number = number, offset = offset, padding = padding)
    }

    private fun paddingAfter(cursor: LineCursor, width: Int): Int {
        cursor.skipIndent()
        cursor.skip(width)
        val mark = cursor.mark()
        val start = cursor.column
        while (cursor.column - start < SPACES && cursor.isAtSpace()) cursor.skipColumns(1)
        val spaces = cursor.column - start
        val isText = spaces in 1 until SPACES && !cursor.isBlank
        if (isText) return width + spaces
        cursor.reset(mark)
        if (cursor.isAtSpace()) cursor.skipColumns(1)
        return width + 1
    }
}
