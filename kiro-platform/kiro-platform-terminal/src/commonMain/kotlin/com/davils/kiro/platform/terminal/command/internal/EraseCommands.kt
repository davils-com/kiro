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

package com.davils.kiro.platform.terminal.command.internal

import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.screen.internal.Region

private const val HISTORY: Int = 3

private const val INTO_HISTORY: Int = 22

internal class EraseCommands(private val machine: Machine) {
    private val cursor = machine.cursor

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "J" to { given -> screen(given.number(index = 0, default = 0)) },
        "K" to { given -> line(given.number(index = 0, default = 0)) },
        "?J" to { given -> selective(screenRegions(given.number(index = 0, default = 0))) },
        "?K" to { given -> selective(listOf(lineRegion(given.number(index = 0, default = 0)))) },
        "X" to { given ->
            val end = (cursor.x + given.count(0)).coerceAtMost(machine.columns)
            erase(Region(top = cursor.y, bottom = cursor.y + 1, left = cursor.x, right = end))
        },
    )

    fun selective(regions: List<Region>) {
        cursor.isWrapPending = false
        regions.forEach { region ->
            for (y in region.top until region.bottom) selective(machine.screen[y], region)
        }
    }

    private fun selective(row: Row, region: Region) {
        for (column in region.left until region.right) {
            val isKept = row.cells.style[column] and StyleBits.PROTECTED != 0
            if (!isKept) row.erase(from = column, to = column + 1, back = row.cells.back[column])
        }
    }

    private fun screen(kind: Int) {
        if (kind in setOf(2, HISTORY, INTO_HISTORY)) machine.cursorGrid.clear()
        when (kind) {
            HISTORY -> machine.screen.history.clear()
            2, INTO_HISTORY -> whole(kind == INTO_HISTORY || machine.settings.isHistoryKeptOnClear)
            0, 1 -> screenRegions(kind).forEach(::erase)
        }
    }

    private fun whole(isKept: Boolean) {
        cursor.isWrapPending = false
        if (isKept && !machine.isAlternate) keep()
        machine.clearScreen()
    }

    private fun keep() {
        val screen = machine.screen
        val last = screen.rows.indexOfLast { row -> row.isUsed }
        val full = Region.full(columns = machine.columns, rows = machine.rows)
        if (last >= 0) screen.scrollUp(region = full, count = last + 1, back = 0)
    }

    private fun line(kind: Int) {
        erase(lineRegion(kind))
        if (kind != 1) machine.row.isWrapped = false
    }

    private fun erase(region: Region) {
        cursor.isWrapPending = false
        machine.screen.erase(region, cursor.pen.back)
    }

    private fun screenRegions(kind: Int): List<Region> {
        if (kind !in 0..1) return listOf(rowsOf(top = 0, bottom = machine.rows))
        val below = rowsOf(top = cursor.y + 1, bottom = machine.rows)
        val rest = rowsOf(top = 0, bottom = cursor.y).takeIf { kind == 1 } ?: below
        return listOf(rest, lineRegion(kind))
    }

    private fun rowsOf(top: Int, bottom: Int): Region =
        Region(top = top, bottom = bottom, left = 0, right = machine.columns)

    private fun lineRegion(kind: Int): Region {
        val left = cursor.x.takeIf { kind == 0 } ?: 0
        val right = (cursor.x + 1).takeIf { kind == 1 } ?: machine.columns
        return Region(top = cursor.y, bottom = cursor.y + 1, left = left, right = right)
    }
}
