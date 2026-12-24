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

private const val TAB: Int = 4

internal class LineCursor(val text: String) {
    private var isInsideTab: Boolean = false

    var offset: Int = 0
        private set

    var column: Int = 0
        private set

    var next: Int = 0
        private set

    var indent: Int = 0
        private set

    val isBlank: Boolean get() = next >= text.length

    val isIndented: Boolean get() = indent >= TAB

    init {
        seek()
    }

    fun peek(): Char? = text.getOrNull(next)

    fun isAtSpace(): Boolean = text.getOrNull(offset)?.let(::isSpace) == true

    fun skipIndent() {
        column += indent
        offset = next
        isInsideTab = false
        seek()
    }

    fun skip(characters: Int) {
        repeat(characters) { step() }
        seek()
    }

    fun skipColumns(count: Int) {
        var left = count
        while (left > 0 && offset < text.length) left -= stepColumns(left)
        seek()
    }

    fun rest(): String {
        if (!isInsideTab) return text.substring(offset)
        return " ".repeat(TAB - column % TAB) + text.substring(offset + 1)
    }

    fun mark(): LineMark = LineMark(offset = offset, column = column, isInsideTab = isInsideTab)

    fun reset(mark: LineMark) {
        offset = mark.offset
        column = mark.column
        isInsideTab = mark.isInsideTab
        seek()
    }

    private fun step() {
        if (offset >= text.length) return
        column += widthAt(index = offset, column = column)
        offset += 1
        isInsideTab = false
    }

    private fun stepColumns(limit: Int): Int {
        val width = widthAt(index = offset, column = column)
        isInsideTab = width > limit
        val taken = width.coerceAtMost(limit)
        column += taken
        if (!isInsideTab) offset += 1
        return taken
    }

    private fun seek() {
        var index = offset
        var reached = column
        while (index < text.length && isSpace(text[index])) {
            reached += widthAt(index = index, column = reached)
            index += 1
        }
        next = index
        indent = reached - column
    }

    private fun widthAt(index: Int, column: Int): Int = (TAB - column % TAB).takeIf { text[index] == '\t' } ?: 1
}

internal fun isSpace(character: Char): Boolean = character == ' ' || character == '\t'
