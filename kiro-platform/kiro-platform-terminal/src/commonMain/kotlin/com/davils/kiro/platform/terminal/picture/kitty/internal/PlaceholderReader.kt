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

package com.davils.kiro.platform.terminal.picture.kitty.internal

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.frame.CellArea
import com.davils.kiro.platform.terminal.frame.ShownPicture
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.picture.PictureLayer
import com.davils.kiro.platform.terminal.picture.internal.PictureDesk
import com.davils.kiro.platform.terminal.unicode.internal.forEachCode

private const val HIGH_BYTE: Int = 24

private const val BYTES: Int = 256

internal class PlaceholderReader(private val machine: Machine, private val desk: PictureDesk) {
    fun shown(top: Long): List<ShownPicture> {
        if (!machine.pictures.isVirtual) return emptyList()
        return (0 until machine.rows).flatMap { y ->
            val row = machine.screen.lineAt(top + y)
            val runs = row?.let(::runsOf).orEmpty()
            runs.mapNotNull { [first, last] -> pictureOf(y = y, first = first, last = last) }
        }
    }

    private fun runsOf(row: Row): List<Pair<Placeholder, Placeholder>> {
        val runs = mutableListOf<Pair<Placeholder, Placeholder>>()
        var last: Placeholder? = null
        for (column in 0 until row.used) {
            val next = placeholderAt(row = row, column = column, before = last)
            val isJoined = next != null && last?.let(next::follows) == true
            if (isJoined) runs[runs.lastIndex] = runs.last().first to next
            if (next != null && !isJoined) runs += next to next
            last = next
        }
        return runs
    }

    private fun placeholderAt(row: Row, column: Int, before: Placeholder?): Placeholder? {
        if (row.cells.text[column] != PlaceholderMarks.CODE) return null
        val front = row.cells.front[column]
        val underline = row.cells.underline?.get(column) ?: 0
        val cells = row.cells
        val marks = marksOf(cells.clusters?.get(column).orEmpty())
        val left = before?.takeIf { other -> other.front == front && other.underline == underline }
        val line = marks.getOrNull(0) ?: left?.row ?: 0
        val near = left?.takeIf { other -> other.row == line }
        val place = marks.getOrNull(1) ?: near?.run { this.place + 1 } ?: 0
        val isNext = near != null && near.place + 1 == place
        val high = marks.getOrNull(2) ?: near?.high.takeIf { isNext } ?: 0
        return Placeholder(
            column = column,
            front = front,
            underline = underline,
            row = line,
            place = place,
            high = high,
        )
    }

    private fun marksOf(text: String): List<Int> {
        val marks = mutableListOf<Int>()
        text.forEachCode { _, code -> PlaceholderMarks.numberOf(code)?.let(marks::add) }
        return marks
    }

    private fun pictureOf(y: Int, first: Placeholder, last: Placeholder): ShownPicture? {
        val id = numberOf(first.front) or (first.high.coerceAtMost(BYTES - 1).toLong() shl HIGH_BYTE)
        val stored = machine.pictures.withId(id)
        val virtual = stored?.virtualOf(numberOf(first.underline))
        val picture = stored?.picture
        if (virtual == null || picture == null) return null
        val width = virtual.cut.width.toFloat() / desk.cellWidth
        val height = virtual.cut.height.toFloat() / desk.cellHeight
        val scale = minOf(a = virtual.columns / width, b = virtual.rows / height)
        val area = CellArea(
            left = first.column - first.place + (virtual.columns - width * scale) / 2,
            top = y - first.row + (virtual.rows - height * scale) / 2,
            width = width * scale,
            height = height * scale,
        )
        return ShownPicture(
            picture = picture,
            cut = virtual.cut,
            area = area,
            rows = y..y,
            columns = first.column..last.column,
            layer = PictureLayer.BelowText,
        )
    }

    private fun numberOf(color: Int): Long {
        val cell = CellColor(color)
        return (cell.index ?: cell.rgb ?: 0).toLong()
    }
}
