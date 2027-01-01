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

package com.davils.kiro.platform.terminal.cell.internal

import com.davils.kiro.platform.terminal.block.internal.TextBlock
import com.davils.kiro.platform.terminal.block.internal.TextSlice
import com.davils.kiro.platform.terminal.cell.LineSize
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.command.internal.Block
import com.davils.kiro.platform.terminal.picture.internal.PictureSlice

internal class Row(val columns: Int, cells: Cells = Cells(columns)) {
    private var shown: TerminalLine? = null

    var cells: Cells = cells
        private set

    var used: Int = 0
        private set

    var isWrapped: Boolean = false
        set(value) {
            if (field != value) own()
            field = value
        }

    var lineSize: LineSize = LineSize.Normal
        set(value) {
            if (field != value) own()
            field = value
        }

    var prompt: Block? = null

    var input: Block? = null

    var output: Block? = null

    var slices: List<PictureSlice> = emptyList()

    var blocks: List<TextSlice> = emptyList()

    val isUsed: Boolean get() = used > 0 || slices.isNotEmpty()

    fun line(): TerminalLine = shown ?: TerminalLine(
        columns = columns,
        cells = cells,
        length = used,
        isWrapped = isWrapped,
        size = lineSize,
    ).also { line -> shown = line }

    fun put(column: Int, code: Int, pen: Pen, bits: Int = 0) {
        cover(from = column, to = column + 1)
        own().put(column = column, code = code, pen = pen, bits = bits)
        grow(column + 1)
    }

    fun putAscii(bytes: ByteArray, from: Int, column: Int, count: Int, pen: Pen) {
        cover(from = column, to = column + count)
        own().putAscii(bytes = bytes, from = from, column = column, count = count, pen = pen)
        grow(column + count)
    }

    fun cluster(column: Int, text: String) {
        own().cluster(column, text)
    }

    fun restyle(column: Int, style: Int) {
        own().style[column] = style
    }

    fun recolor(from: Int, to: Int, change: (Cells, Int) -> Unit) {
        val cells = own()
        for (column in from until to) change(cells, column)
        grow(to)
    }

    fun erase(from: Int, to: Int, back: Int) {
        if (from >= to) return
        cover(from, to)
        own().erase(from = from, to = to, back = back)
        if (back != 0) grow(to)
        if (back == 0 && to >= used && from < used) shrink(from)
    }

    fun take(source: Row, from: Int, to: Int, count: Int) {
        source.endBlocks(from = from, to = from + count)
        copy(source = source, from = from, to = to, count = count)
    }

    fun copy(source: Row, from: Int, to: Int, count: Int) {
        if (count <= 0) return
        cover(from = to, to = to + count)
        own().take(source = source.cells, from = from, to = to, count = count)
        grow(to + count)
        shrink(used)
    }

    fun split(column: Int) {
        if (column !in 1 until columns) return
        if (cells.style[column] and StyleBits.SECOND_HALF == 0) return
        val back = cells.back[column]
        erase(from = column - 1, to = column + 1, back = back)
    }

    fun clear(back: Int) {
        isWrapped = false
        lineSize = LineSize.Normal
        prompt = null
        input = null
        output = null
        slices = emptyList()
        blocks = emptyList()
        erase(from = 0, to = columns, back = back)
    }

    fun join(other: Row) {
        prompt = prompt ?: other.prompt
        input = input ?: other.input
        output = output ?: other.output
    }

    fun drop(block: TextBlock) {
        val [dropped, kept] = blocks.partition { slice -> slice.block === block }
        blocks = kept
        dropped.forEach { slice -> erase(from = slice.from, to = slice.to, back = cells.back[slice.from]) }
    }

    fun resized(columns: Int): Row {
        blocks.filter { slice -> slice.to > columns }.forEach { slice -> slice.block.end() }
        val row = Row(columns = columns, cells = cells.copy(columns))
        row.used = minOf(a = used, b = columns)
        row.lineSize = lineSize
        row.prompt = prompt
        row.input = input
        row.output = output
        row.slices = slices
        blocks.forEach { slice -> slice.block.hang(row, slice) }
        val last = columns - 1
        val isCut = columns < this.columns && row.cells.style[last] and StyleBits.WIDE != 0
        if (isCut) row.erase(from = last, to = columns, back = 0)
        return row
    }

    private fun endBlocks(from: Int, to: Int) {
        if (blocks.isEmpty()) return
        blocks.filter { slice -> slice.meets(from, to) }.forEach { slice -> slice.block.end() }
    }

    private fun cover(from: Int, to: Int) {
        endBlocks(from, to)
        if (slices.isNotEmpty()) slices = slices.flatMap { slice -> slice.without(from, to) }
    }

    private fun own(): Cells {
        if (shown == null) return cells
        shown = null
        cells = cells.copy()
        return cells
    }

    private fun grow(to: Int) {
        if (to > used) used = to
    }

    private fun shrink(to: Int) {
        used = to
        while (used > 0 && isBlank(used - 1)) used -= 1
    }

    private fun isBlank(column: Int): Boolean =
        cells.text[column] == 0 && cells.back[column] == 0 && cells.style[column] and StyleBits.SECOND_HALF == 0
}
