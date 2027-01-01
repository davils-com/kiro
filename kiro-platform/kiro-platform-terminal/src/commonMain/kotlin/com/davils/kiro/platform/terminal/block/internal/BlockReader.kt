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

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.CellStyle
import com.davils.kiro.platform.terminal.frame.CellArea
import com.davils.kiro.platform.terminal.frame.ShownText
import com.davils.kiro.platform.terminal.frame.internal.RowRuns
import com.davils.kiro.platform.terminal.screen.internal.Screen

internal class BlockReader(private val screen: Screen) {
    fun shown(top: Long, rows: Int): List<ShownText> {
        val pieces = (0 until rows).flatMap { y ->
            val slices = screen.lineAt(top + y)?.blocks.orEmpty()
            slices.map { slice -> y to slice }
        }
        val groups = pieces.groupBy { [y, slice] -> slice.block to y - slice.index }
        return groups.flatMap { [key, parts] ->
            val [block, start] = key
            RowRuns.of(parts.map { [y] -> y }).map { run ->
                textOf(block = block, start = start, rows = run, slice = parts.first().second)
            }
        }
    }

    private fun textOf(block: TextBlock, start: Int, rows: IntRange, slice: TextSlice): ShownText = ShownText(
        text = block.text,
        scale = block.size.scale * block.size.share,
        area = CellArea(
            left = slice.left.toFloat(),
            top = start.toFloat(),
            width = block.width.toFloat(),
            height = block.size.scale.toFloat(),
        ),
        across = block.size.across,
        down = block.size.down,
        rows = rows,
        columns = slice.from until slice.to,
        front = CellColor(block.front),
        back = CellColor(block.back),
        style = CellStyle(block.style),
    )
}
