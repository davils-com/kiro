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

package com.davils.kiro.platform.terminal.block.internal

import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.Writer
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.unicode.internal.forEachCode

private const val LONGEST: Int = 4_096

internal class BlockTexts(private val machine: Machine, private val writer: Writer) {
    private val cursor = machine.cursor
    private val clusters: TextClusters = TextClusters(machine.settings.isAmbiguousWide)

    fun run(text: String) {
        val end = text.indexOf(';')
        val size = TextSize.of(text.take(end.coerceAtLeast(0)))
        val content = text.substring(end + 1)
        val isFine = end >= 0 && content.length <= LONGEST
        if (size != null && isFine) write(content.filterNot(Char::isISOControl), size)
    }

    private fun write(text: String, size: TextSize) {
        if (size.isUsual) return text.forEachCode { _, code -> writer.print(code) }
        val whole = listOf(text to size.width).takeIf { size.width > 0 && text.isNotEmpty() }
        val parts = whole ?: clusters.of(text)
        parts.forEach { [part, width] -> put(text = part, size = size, width = width) }
    }

    private fun put(text: String, size: TextSize, width: Int) {
        val whole = width * size.scale
        val columns = size.columnsOf(whole)
        val rows = size.rows()
        if (columns > machine.lineEnd || rows > machine.region.height) return
        makeRoom(columns, rows)
        val block = TextBlock(text = text, size = size, width = whole, pen = cursor.pen)
        for (index in 0 until rows) hang(block = block, index = index, columns = columns)
        val end = machine.lineEnd
        val column = cursor.x + columns
        cursor.x = column.coerceAtMost(end - 1)
        cursor.isWrapPending = column >= end && machine.modes[Mode.Wrap]
    }

    private fun makeRoom(columns: Int, rows: Int) {
        if (cursor.isWrapPending) writer.wrap()
        val isOver = cursor.x + columns > machine.lineEnd
        if (isOver && machine.modes[Mode.Wrap]) writer.wrap()
        if (isOver && !machine.modes[Mode.Wrap]) cursor.x = machine.lineEnd - columns
        val bottom = machine.region.bottom.takeIf { edge -> cursor.y < edge } ?: machine.rows
        val missing = (cursor.y + rows - bottom).coerceAtLeast(0)
        if (missing == 0) return
        machine.screen.scrollUp(region = machine.region, count = missing, back = cursor.pen.back)
        cursor.y -= missing
    }

    private fun hang(block: TextBlock, index: Int, columns: Int) {
        val row = machine.screen[cursor.y + index]
        val from = cursor.x
        val to = from + columns
        row.split(from)
        row.split(to)
        for (column in from until to) {
            row.put(column = column, code = 0, pen = cursor.pen, bits = StyleBits.SECOND_HALF or StyleBits.SCALED)
        }
        val isFirst = index + block.size.y == 0 && block.size.x == 0
        if (isFirst) {
            row.put(column = from, code = block.text[0].code, pen = cursor.pen, bits = StyleBits.SCALED)
            row.cluster(from, block.text)
        }
        block.hang(row, TextSlice(block = block, index = index + block.size.y, from = from, to = to))
    }
}
