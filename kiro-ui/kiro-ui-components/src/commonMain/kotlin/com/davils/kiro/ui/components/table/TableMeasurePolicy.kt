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

package com.davils.kiro.ui.components.table

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.core.layout.drawableLength
import com.davils.kiro.ui.core.layout.fittingConstraints
import com.davils.kiro.ui.core.layout.isDrawable

internal class TableMeasurePolicy(
    private val keys: List<ItemKey>,
    private val minRowHeights: List<Int>,
    private val extents: MutableMap<ItemKey, IntSize>,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val cells = measurables.mapNotNull { measurable ->
            (measurable.layoutId as? TableSlot.Cell)?.let { slot -> slot to measurable }
        }
        val backgrounds = measurables.mapNotNull { measurable ->
            (measurable.layoutId as? TableSlot.Background)?.let { slot -> slot to measurable }
        }
        val widths = columnWidthsOf(cells = cells, minWidth = constraints.minWidth)
        val starts = widths.runningFold(0) { start, width -> start + width }
        val tableWidth = starts.last()
        val placedCells = cells.map { [slot, measurable] ->
            val width = starts[slot.column + slot.span] - starts[slot.column]
            slot to measurable.measure(fittingConstraints(minWidth = width, maxWidth = width))
        }
        val rows = placedCells.groupBy { [slot, _] -> slot.row }
        val heights = minRowHeights.mapIndexed { row, minimum ->
            maxOf(a = minimum, b = rows[row]?.maxOfOrNull { [_, placeable] -> placeable.height } ?: 0)
        }
        val tops = heights.runningFold(0) { top, height -> top + height }
        val placedBackgrounds = backgrounds.map { [slot, measurable] ->
            val size = IntSize(width = tableWidth, height = heights[slot.row])
            slot to measurable.measure(rowConstraints(row = slot.row, size = size))
        }
        val height = drawableLength(heights.sumOf(Int::toLong))
        return layout(width = drawableLength(tableWidth.toLong()), height = height) {
            placedBackgrounds.forEach { [slot, placeable] -> placeable.placeRelative(x = 0, y = tops[slot.row]) }
            placedCells.forEach { [slot, placeable] ->
                placeable.placeRelative(
                    x = starts[slot.column],
                    y = tops[slot.row] + centered(placeable, heights[slot.row]),
                )
            }
        }
    }

    private fun rowConstraints(row: Int, size: IntSize): Constraints {
        if (isDrawable(width = size.width, height = size.height)) {
            return Constraints.fixed(width = size.width, height = size.height)
        }
        extents[keys[row]] = size
        return Constraints()
    }

    private fun centered(placeable: Placeable, height: Int): Int = (height - placeable.height) / 2
}

internal fun columnWidthsOf(cells: List<Pair<TableSlot.Cell, Measurable>>, minWidth: Int): List<Int> {
    val slots = cells.map { [slot, _] -> slot }
    val count = slots.maxOfOrNull { [_, column, span] -> column + span } ?: 0
    val intrinsic = cells.map { [_, measurable] -> measurable.maxIntrinsicWidth(Constraints.Infinity) }
    val single = MutableList(count) { 0 }
    slots.forEachIndexed { index, [_, column, span] ->
        if (span == 1) single[column] = maxOf(a = single[column], b = intrinsic[index])
    }
    slots.forEachIndexed { index, [_, column, span] ->
        val last = column + span - 1
        val covered = (column..last).sumOf { place -> single[place] }
        single[last] += maxOf(a = intrinsic[index] - covered, b = 0)
    }
    return stretched(widths = single.toList(), minWidth = minWidth)
}

internal fun stretched(widths: List<Int>, minWidth: Int): List<Int> {
    val total = widths.sum()
    val extra = minWidth - total
    if (extra <= 0 || widths.isEmpty()) return widths
    val shares = widths.map { width -> width.toLong() * extra / maxOf(a = total, b = 1) }
    val evenShares = List(widths.size) { (extra / widths.size).toLong() }
    val used = shares.takeIf { total > 0 } ?: evenShares
    val rest = extra - used.sum().toInt()
    return widths.mapIndexed { index, width ->
        width +
            used[index].toInt() +
            rest.takeIf { index == widths.lastIndex }.orZero()
    }
}

private fun Int?.orZero(): Int = this ?: 0
