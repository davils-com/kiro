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

package com.davils.kiro.platform.terminal.picture.internal

import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.picture.PictureCut
import kotlin.math.ceil

private const val USUAL_WIDTH: Int = 10

private const val USUAL_HEIGHT: Int = 20

private const val MOST_CELLS: Int = 1_000

private const val MOST_SLICES: Int = 64

internal class PictureDesk(private val machine: Machine, private val feed: () -> Unit) {
    private val cursor = machine.cursor

    val cellWidth: Int get() = machine.size.cellWidth.takeIf { width -> width > 0 } ?: USUAL_WIDTH

    val cellHeight: Int get() = machine.size.cellHeight.takeIf { height -> height > 0 } ?: USUAL_HEIGHT

    fun sizeOf(width: Float, height: Float, left: Int = 0, top: Int = 0): PictureSize? {
        val x = left.toFloat() / cellWidth
        val y = top.toFloat() / cellHeight
        val columns = ceil(x + width)
        val rows = ceil(y + height)
        if (columns !in 1f..MOST_CELLS.toFloat() || rows !in 1f..MOST_CELLS.toFloat()) return null
        return PictureSize(
            left = x,
            top = y,
            width = width,
            height = height,
            columns = columns.toInt(),
            rows = rows.toInt(),
        )
    }

    fun natural(cut: PictureCut): PictureSize? =
        sizeOf(width = cut.width.toFloat() / cellWidth, height = cut.height.toFloat() / cellHeight)

    fun put(placement: Placement, after: AfterPicture) {
        placement.stored.add(placement)
        if (after == AfterPicture.Stay) return stay(placement, cursor.y)
        val x = cursor.x
        for (index in 0 until placement.size.rows) {
            hang(row = machine.row, placement = placement, index = index)
            if (index < placement.size.rows - 1) feed()
        }
        cursor.move(x = x, y = cursor.y)
        if (after == AfterPicture.Behind) moveBehind(x + placement.size.columns)
    }

    fun stay(placement: Placement, top: Int) {
        val end = (top + placement.size.rows).coerceAtMost(machine.rows)
        for (y in top until end) hang(row = machine.screen[y], placement = placement, index = y - top)
    }

    private fun moveBehind(x: Int) {
        if (x < machine.columns) return cursor.move(x = x, y = cursor.y)
        cursor.move(x = 0, y = cursor.y)
        feed()
    }

    private fun hang(row: Row, placement: Placement, index: Int) {
        val end = placement.column + placement.size.columns
        val slice = PictureSlice(placement = placement, index = index, from = placement.column, to = end)
        val shown = row.slices.filter { other -> other.placement.isShown }
        row.slices = shown.takeLast(MOST_SLICES - 1) + slice
    }
}
