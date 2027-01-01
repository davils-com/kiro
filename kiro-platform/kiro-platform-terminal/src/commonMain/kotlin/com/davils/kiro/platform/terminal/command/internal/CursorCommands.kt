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

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters

internal class CursorCommands(private val machine: Machine) {
    private val cursor = machine.cursor

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "A" to { given -> up(given.count(0)) },
        "k" to { given -> up(given.count(0)) },
        "B" to { given -> down(given.count(0)) },
        "e" to { given -> down(given.count(0)) },
        "C" to { given -> right(given.count(0)) },
        "a" to { given -> right(given.count(0)) },
        "D" to { given -> left(given.count(0)) },
        "j" to { given -> left(given.count(0)) },
        "E" to { given ->
            down(given.count(0))
            lineStart()
        },
        "F" to { given ->
            up(given.count(0))
            lineStart()
        },
        "G" to { given -> column(given.count(0) - 1) },
        "`" to { given -> column(given.count(0) - 1) },
        "d" to { given -> machine.place(x = ownColumn(), y = given.count(0) - 1) },
        "H" to { given -> machine.place(x = given.count(1) - 1, y = given.count(0) - 1) },
        "f" to { given -> machine.place(x = given.count(1) - 1, y = given.count(0) - 1) },
        "I" to { given -> repeat(steps(given)) { nextTab() } },
        "Z" to { given -> repeat(steps(given)) { previousTab() } },
        "g" to { given -> clearTab(given.number(index = 0, default = 0)) },
        "?W" to { given -> if (given.number(index = 0, default = 0) == EVERY_EIGHTH) machine.tabs.reset() },
        "u" to { _ -> machine.restore() },
    )

    fun nextTab() {
        val last = (machine.region.right - 1).takeIf { edge -> cursor.x <= edge } ?: machine.columns - 1
        cursor.move(x = machine.tabs.next(cursor.x, last), y = cursor.y)
    }

    fun left(count: Int) {
        val edge = machine.region.left.takeIf { left -> cursor.x >= left } ?: 0
        cursor.move(x = (cursor.x - count).coerceAtLeast(edge), y = cursor.y)
    }

    private fun up(count: Int) {
        val edge = machine.region.top.takeIf { top -> cursor.y >= top } ?: 0
        cursor.move(x = cursor.x, y = (cursor.y - count).coerceAtLeast(edge))
    }

    private fun down(count: Int) {
        val edge = machine.region.bottom.takeIf { bottom -> cursor.y < bottom } ?: machine.rows
        cursor.move(x = cursor.x, y = (cursor.y + count).coerceAtMost(edge - 1))
    }

    private fun right(count: Int) {
        val edge = machine.region.right.takeIf { right -> cursor.x < right } ?: machine.columns
        cursor.move(x = (cursor.x + count).coerceAtMost(edge - 1), y = cursor.y)
    }

    private fun column(column: Int) {
        val top = machine.region.top.takeIf { cursor.isOrigin } ?: 0
        machine.place(x = column, y = cursor.y - top)
    }

    private fun ownColumn(): Int = cursor.x - (machine.region.left.takeIf { cursor.isOrigin } ?: 0)

    private fun lineStart() {
        cursor.move(x = machine.region.left.takeIf { left -> cursor.x >= left } ?: 0, y = cursor.y)
    }

    private fun previousTab() {
        cursor.move(x = machine.tabs.previous(cursor.x), y = cursor.y)
    }

    private fun steps(given: SequenceParameters): Int = given.count(0).coerceAtMost(machine.columns)

    private fun clearTab(kind: Int) {
        if (kind == 0) machine.tabs[cursor.x] = false
        if (kind == EVERY_TAB) machine.tabs.clear()
    }

    private companion object {
        const val EVERY_TAB: Int = 3
        const val EVERY_EIGHTH: Int = 5
    }
}
