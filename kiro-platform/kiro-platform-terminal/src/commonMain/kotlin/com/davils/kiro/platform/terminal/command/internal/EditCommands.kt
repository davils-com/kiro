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
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.Writer
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.screen.internal.Region

internal class EditCommands(private val machine: Machine, private val writer: Writer) {
    private val cursor = machine.cursor
    private val isInside: Boolean get() = machine.region.holds(x = cursor.x, y = cursor.y)

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "@" to { given -> if (isInside) insert(row = machine.row, column = cursor.x, count = given.count(0)) },
        "P" to { given -> if (isInside) delete(row = machine.row, column = cursor.x, count = given.count(0)) },
        "L" to { given -> if (isInside) insertLines(given.count(0)) },
        "M" to { given -> if (isInside) deleteLines(given.count(0)) },
        "S" to { given -> machine.screen.scrollUp(region = machine.region, count = given.count(0), back = back()) },
        "T" to { given ->
            if (given.count <= 1) {
                machine.screen.scrollDown(region = machine.region, count = given.count(0), back = back())
            }
        },
        "^" to { given -> machine.screen.scrollDown(region = machine.region, count = given.count(0), back = back()) },
        "'}" to { given -> eachRow { row -> insert(row = row, column = cursor.x, count = given.count(0)) } },
        "'~" to { given -> eachRow { row -> delete(row = row, column = cursor.x, count = given.count(0)) } },
        " @" to { given -> eachRow { row -> delete(row = row, column = machine.region.left, count = given.count(0)) } },
        " A" to { given -> eachRow { row -> insert(row = row, column = machine.region.left, count = given.count(0)) } },
        "b" to { given -> writer.repeat(given.count(0)) },
    )

    private fun back(): Int = cursor.pen.back

    private fun eachRow(action: (Row) -> Unit) {
        if (!isInside) return
        for (y in machine.region.top until machine.region.bottom) action(machine.screen[y])
    }

    private fun insert(row: Row, column: Int, count: Int) {
        val end = machine.region.right
        val steps = count.coerceAtMost(end - column)
        cursor.isWrapPending = false
        row.split(column)
        row.split(end - steps)
        row.split(end)
        row.take(source = row, from = column, to = column + steps, count = end - column - steps)
        row.erase(from = column, to = column + steps, back = back())
    }

    private fun delete(row: Row, column: Int, count: Int) {
        val end = machine.region.right
        val steps = count.coerceAtMost(end - column)
        cursor.isWrapPending = false
        row.split(column)
        row.split(column + steps)
        row.split(end)
        row.take(source = row, from = column + steps, to = column, count = end - column - steps)
        row.erase(from = end - steps, to = end, back = back())
    }

    private fun insertLines(count: Int) {
        machine.screen.scrollDown(region = below(), count = count, back = back())
        writer.carriageReturn()
    }

    private fun deleteLines(count: Int) {
        val region = below()
        machine.screen.scrollUp(region = region, count = count, back = back(), isKept = false)
        writer.carriageReturn()
    }

    private fun below(): Region {
        val region = machine.region
        return Region(top = cursor.y, bottom = region.bottom, left = region.left, right = region.right)
    }
}
