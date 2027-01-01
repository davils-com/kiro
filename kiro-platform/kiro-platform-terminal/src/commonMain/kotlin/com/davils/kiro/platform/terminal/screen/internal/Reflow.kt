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

package com.davils.kiro.platform.terminal.screen.internal

import com.davils.kiro.platform.terminal.cell.LineSize
import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.machine.internal.CursorState

internal class Reflow(private val screen: Screen, private val columns: Int, private val height: Int) {
    private val made: MutableList<Row> = mutableListOf()
    private var row: Row = Row(columns)
    private var x: Int = 0
    private var cursorLine: Int = 0
    private var cursorColumn: Int = 0
    private var isPending: Boolean = false

    fun run(cursor: CursorState) {
        val history = screen.history
        val cursorIndex = history.size + cursor.y
        val end = history.size + maxOf(a = cursor.y, b = lastUsed())
        for (index in 0..end) {
            val source = sourceOf(index)
            add(source = source, mark = cursor.takeIf { index == cursorIndex }, isLast = index == end)
        }
        val first = maxOf(a = 0, b = made.size - height).coerceAtMost(cursorLine)
        val rows = made.subList(fromIndex = first, toIndex = minOf(a = made.size, b = first + height)).toList()
        screen.take(columns = columns, history = made.take(first), rows = rows, height = height)
        cursor.x = cursorColumn
        cursor.y = cursorLine - first
        cursor.isWrapPending = isPending
    }

    private fun sourceOf(index: Int): Row {
        val history = screen.history
        if (index < history.size) return history[index]
        return screen[index - history.size]
    }

    private fun lastUsed(): Int {
        for (y in screen.height - 1 downTo 0) if (screen[y].isUsed) return y
        return 0
    }

    private fun add(source: Row, mark: CursorState?, isLast: Boolean) {
        val isWhole = x + source.used <= columns
        val blocks = source.blocks
        if (!isWhole) blocks.forEach { slice -> slice.block.end() }
        row.join(source)
        val first = row
        val start = x
        if (source.lineSize != LineSize.Normal) row.lineSize = source.lineSize
        val length = lengthOf(source)
        val stop = mark?.x ?: 0
        var from = 0
        while (from < length) from += copy(source = source, from = from, length = length, stop = stop, mark = mark)
        first.slices += source.slices
        if (isWhole) blocks.forEach { slice -> slice.block.hang(first, slice.moved(start)) }
        if (mark != null && stop >= length) keep(x + stop - length, mark.isWrapPending)
        if (!source.isWrapped || isLast) finish(isWrapped = false)
    }

    private fun copy(source: Row, from: Int, length: Int, stop: Int, mark: CursorState?): Int {
        if (x == columns) finish(isWrapped = true)
        val room = columns - x
        var count = minOf(a = room, b = length - from)
        val isCut = from + count < source.columns &&
            count > 0 &&
            source.cells.style[from + count - 1] and StyleBits.WIDE != 0
        if (isCut) count -= 1
        if (count == 0) {
            finish(isWrapped = true)
            return 0
        }
        row.copy(source = source, from = from, to = x, count = count)
        if (mark != null && stop in from until from + count) keep(x + stop - from, mark.isWrapPending)
        x += count
        if (isCut) finish(isWrapped = true)
        return count
    }

    private fun keep(column: Int, isWrapPending: Boolean) {
        cursorLine = made.size
        cursorColumn = column.coerceAtMost(columns - 1)
        isPending = isWrapPending && column == columns - 1
    }

    private fun lengthOf(source: Row): Int {
        if (!source.isWrapped) return source.used
        val last = source.columns - 1
        val isFiller = source.cells.style[last] and StyleBits.FILLER != 0
        return last.takeIf { isFiller } ?: source.columns
    }

    private fun finish(isWrapped: Boolean) {
        row.isWrapped = isWrapped
        made += row
        row = Row(columns)
        x = 0
    }
}
