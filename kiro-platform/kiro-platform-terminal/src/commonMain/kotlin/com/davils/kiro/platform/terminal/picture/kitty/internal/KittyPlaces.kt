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

package com.davils.kiro.platform.terminal.picture.kitty.internal

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.PictureAnswer
import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import com.davils.kiro.platform.terminal.picture.internal.AfterPicture
import com.davils.kiro.platform.terminal.picture.internal.PictureDesk
import com.davils.kiro.platform.terminal.picture.internal.PictureSize
import com.davils.kiro.platform.terminal.picture.internal.Placement
import com.davils.kiro.platform.terminal.picture.internal.StoredPicture
import com.davils.kiro.platform.terminal.picture.internal.VirtualPlace

private const val MOST_CELLS: Int = 1_000

internal class KittyPlaces(private val machine: Machine, private val desk: PictureDesk) {
    fun put(keys: KittyKeys, stored: StoredPicture): PictureAnswer {
        val cut = stored.picture?.let { picture -> cutOf(keys, picture) }
        val size = cut?.let { part -> sizeOf(keys, part) }
        val isRelative = keys.has("P")
        if (size != null && !isRelative) put(keys = keys, stored = stored, cut = cut, size = size)
        val isWrong = size == null && !isRelative
        return PictureAnswer.Unsupported.takeIf { isRelative }
            ?: PictureAnswer.Invalid.takeIf { isWrong }
            ?: PictureAnswer.Done
    }

    private fun put(keys: KittyKeys, stored: StoredPicture, cut: PictureCut, size: PictureSize) {
        val number = keys.number("p")
        if (keys.number("U") == 1L) {
            return stored.add(number, VirtualPlace(columns = size.columns, rows = size.rows, cut = cut))
        }
        val placement = Placement(
            stored = stored,
            cut = cut,
            size = size,
            column = machine.cursor.x,
            number = number,
            depth = keys.signed("z"),
        )
        desk.put(placement, AfterPicture.Stay.takeIf { keys.number("C") == 1L } ?: AfterPicture.Behind)
    }

    private fun cutOf(keys: KittyKeys, picture: TerminalPicture): PictureCut? {
        val x = keys.pixels("x")
        val y = keys.pixels("y")
        val width = sideOf(wanted = keys.pixels("w"), left = picture.width - x)
        val height = sideOf(wanted = keys.pixels("h"), left = picture.height - y)
        val isFine = width > 0 && height > 0
        return PictureCut(x = x, y = y, width = width, height = height).takeIf { isFine }
    }

    private fun sideOf(wanted: Int, left: Int): Int = wanted.takeIf { side -> side in 1..left } ?: left

    private fun sizeOf(keys: KittyKeys, cut: PictureCut): PictureSize? {
        val left = keys.pixels("X").coerceAtMost(desk.cellWidth - 1)
        val top = keys.pixels("Y").coerceAtMost(desk.cellHeight - 1)
        val columns = keys.pixels("c").coerceAtMost(MOST_CELLS)
        val rows = keys.pixels("r").coerceAtMost(MOST_CELLS)
        val width = (columns * desk.cellWidth - left).toFloat()
        val height = (rows * desk.cellHeight - top).toFloat()
        val ratio = cut.width.toFloat() / cut.height
        val own = cut.width.toFloat().takeIf { rows == 0 } ?: (height * ratio)
        val tall = cut.height.toFloat().takeIf { columns == 0 } ?: (width / ratio)
        return desk.sizeOf(
            width = (width.takeIf { columns > 0 } ?: own) / desk.cellWidth,
            height = (height.takeIf { rows > 0 } ?: tall) / desk.cellHeight,
            left = left,
            top = top,
        )
    }
}
