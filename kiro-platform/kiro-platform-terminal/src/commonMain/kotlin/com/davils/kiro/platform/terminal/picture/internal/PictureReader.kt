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

import com.davils.kiro.platform.terminal.frame.CellArea
import com.davils.kiro.platform.terminal.frame.ShownPicture
import com.davils.kiro.platform.terminal.frame.internal.RowRuns
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.picture.PictureLayer
import com.davils.kiro.platform.terminal.picture.kitty.internal.PlaceholderReader

private const val UNDER_BACKGROUND: Int = -1_073_741_824

internal class PictureReader(private val machine: Machine, desk: PictureDesk) {
    private val screen get() = machine.screen

    private val placeholders: PlaceholderReader = PlaceholderReader(machine, desk)

    fun shown(top: Long): List<ShownPicture> {
        val pieces = (0 until machine.rows).flatMap { y -> piecesAt(y, top + y) }
        val groups = pieces.groupBy { [_, slice, start] -> PieceKey.of(slice, start) }
        val placed = groups.entries.sortedBy { [key] -> key.placement.depth }
        val own = placed.flatMap { [key, parts] -> joined(key, parts.map { [y] -> y }) }
        return own + placeholders.shown(top)
    }

    private fun piecesAt(y: Int, line: Long): List<Triple<Int, PictureSlice, Int>> {
        val slices = screen.lineAt(line)?.slices.orEmpty()
        val shown = slices.filter { slice -> slice.placement.isShown }
        return shown.map { slice -> Triple(first = y, second = slice, third = y - slice.index) }
    }

    private fun joined(key: PieceKey, rows: List<Int>): List<ShownPicture> {
        val picture = key.placement.stored.picture ?: return emptyList()
        val size = key.placement.size
        val area = CellArea(
            left = key.placement.column + size.left,
            top = key.start + size.top,
            width = size.width,
            height = size.height,
        )
        return RowRuns.of(rows).map { run ->
            ShownPicture(
                picture = picture,
                cut = key.placement.cut,
                area = area,
                rows = run,
                columns = key.from until key.to,
                layer = layerOf(key.placement.depth),
            )
        }
    }

    private fun layerOf(depth: Int): PictureLayer {
        if (depth >= 0) return PictureLayer.AboveText
        return PictureLayer.BelowText.takeIf { depth >= UNDER_BACKGROUND } ?: PictureLayer.BelowBackground
    }
}
