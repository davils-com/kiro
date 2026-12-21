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

package com.davils.kiro.ui.components.listbox

internal class ListboxGrid(sections: List<Int>, private val columns: Int, private val flags: List<Boolean>) {
    private val rows: List<IntRange> = rowsOf(sections = sections, columns = columns.coerceAtLeast(minimumValue = 1))

    val isGrid: Boolean get() = columns > 1

    val rowCount: Int get() = rows.size

    fun target(move: ListboxMove, current: Int): Int? {
        if (current !in flags.indices) return first()
        return when (move) {
            ListboxMove.Next -> (current + 1..flags.lastIndex).firstOrNull(flags::get)
            ListboxMove.Previous -> (current - 1 downTo 0).firstOrNull(flags::get)
            ListboxMove.Above -> stacked(current = current, rows = rows.take(rowOf(current)).reversed())
            ListboxMove.Below -> stacked(current = current, rows = rows.drop(rowOf(current) + 1))
            ListboxMove.First -> first()
            ListboxMove.Last -> flags.indexOfLast { flag -> flag }.takeIf { index -> index >= 0 }
        }
    }

    fun first(): Int? = flags.indexOfFirst { flag -> flag }.takeIf { index -> index >= 0 }

    private fun rowOf(index: Int): Int = rows.indexOfFirst { row -> index in row }

    private fun rowsOf(sections: List<Int>, columns: Int): List<IntRange> {
        var start = 0
        return sections.flatMap { size ->
            val cells = start until start + size
            start += size
            cells.chunked(columns) { chunk -> chunk.first()..chunk.last() }
        }
    }

    private fun stacked(current: Int, rows: List<IntRange>): Int? {
        val column = current - this.rows[rowOf(current)].first
        val cells = rows.map { row -> (row.first + column).coerceAtMost(maximumValue = row.last) }
        return cells.firstOrNull(flags::get)
    }
}
