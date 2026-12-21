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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.abs

internal class KanbanHits(private val columns: List<Rect>, private val cards: List<List<Rect>>) {
    fun targetAt(point: Offset): KanbanTarget? {
        val inside = columns.indexOfFirst { column -> point.x >= column.left && point.x <= column.right }
        val nearest = columns.indices.minByOrNull { index -> distance(column = columns[index], x = point.x) }
        val column = inside.takeIf { found -> found >= 0 } ?: nearest ?: return null
        val index = cards.getOrElse(column) { emptyList() }.count { card -> card.center.y < point.y }
        return KanbanTarget(column = column, index = index)
    }

    fun lineOf(target: KanbanTarget, inset: Float, gap: Float): KanbanLine? {
        val column = columns.getOrNull(target.column) ?: return null
        val shown = cards.getOrElse(target.column) { emptyList() }
        val above = shown.getOrNull(target.index - 1)
        val below = shown.getOrNull(target.index)
        val y = above?.let { card -> card.bottom + gap / 2 }
            ?: below?.let { card -> card.top - gap / 2 }
            ?: column.top + inset
        return KanbanLine(left = column.left + inset, right = column.right - inset, y = y)
    }

    private fun distance(column: Rect, x: Float): Float = minOf(a = abs(x - column.left), b = abs(x - column.right))
}
