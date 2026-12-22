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

package com.davils.kiro.ui.data.kanban

internal class KanbanGrid(private val sizes: List<Int>) {
    fun focusStep(from: KanbanTarget, key: KanbanKey): KanbanTarget? {
        val size = sizes.getOrElse(from.column) { 0 }
        return when (key) {
            KanbanKey.Up -> from.copy(index = from.index - 1).takeIf { from.index > 0 }
            KanbanKey.Down -> from.copy(index = from.index + 1).takeIf { from.index + 1 < size }
            KanbanKey.First -> from.copy(index = 0).takeIf { size > 0 }
            KanbanKey.Last -> from.copy(index = size - 1).takeIf { size > 0 }
            KanbanKey.Previous -> beside(from = from, columns = from.column - 1 downTo 0)
            KanbanKey.Next -> beside(from = from, columns = from.column + 1 until sizes.size)
        }
    }

    fun moveStep(origin: KanbanTarget, from: KanbanTarget, key: KanbanKey): KanbanTarget {
        val last = sizes.lastIndex
        val column = when (key) {
            KanbanKey.Previous -> (from.column - 1).coerceAtLeast(minimumValue = 0)
            KanbanKey.Next -> (from.column + 1).coerceAtMost(maximumValue = last)
            KanbanKey.Up, KanbanKey.Down, KanbanKey.First, KanbanKey.Last -> from.column
        }
        val room = capacity(origin = origin, column = column)
        val index = when (key) {
            KanbanKey.Up -> from.index - 1
            KanbanKey.Down -> from.index + 1
            KanbanKey.First -> 0
            KanbanKey.Last -> room
            KanbanKey.Previous, KanbanKey.Next -> from.index
        }
        return KanbanTarget(column = column, index = index.coerceIn(minimumValue = 0, maximumValue = room))
    }

    fun settled(origin: KanbanTarget, target: KanbanTarget): KanbanTarget? {
        val room = capacity(origin = origin, column = target.column)
        val index = target.index.coerceIn(minimumValue = 0, maximumValue = room)
        return target.copy(index = index).takeIf { target.column in sizes.indices }
    }

    private fun capacity(origin: KanbanTarget, column: Int): Int {
        val size = sizes.getOrElse(column) { 0 }
        return (size - 1).takeIf { column == origin.column } ?: size
    }

    private fun beside(from: KanbanTarget, columns: IntProgression): KanbanTarget? {
        val column = columns.firstOrNull { index -> sizes[index] > 0 } ?: return null
        return KanbanTarget(column = column, index = from.index.coerceAtMost(maximumValue = sizes[column] - 1))
    }
}
