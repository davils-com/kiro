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

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.picture.kitty.internal.KittyPictures
import com.davils.kiro.platform.terminal.picture.sixel.internal.SixelReader
import com.davils.kiro.platform.terminal.picture.sixel.internal.SixelRegisters

private const val GEOMETRY: Int = 2

private const val SUCCESS: Int = 0

private const val WRONG_ITEM: Int = 1

private const val TRANSPARENT: Int = 1

internal class PictureCommands(private val machine: Machine, feed: () -> Unit) {
    private val settings = machine.settings
    private val desk: PictureDesk = PictureDesk(machine, feed)
    private val kitty: KittyPictures = KittyPictures(machine, desk)

    val reader: PictureReader = PictureReader(machine, desk)

    val files: PictureFiles = PictureFiles(machine, desk)

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "?S" to { given -> ask(given.number(index = 0, default = 0)) },
    )

    fun application(bytes: SequenceBytes) {
        if (bytes.size > 0 && bytes.byteAt(0) == 'G'.code) kitty.run(bytes)
    }

    fun sixel(parameters: SequenceParameters, bytes: SequenceBytes) {
        if (!settings.isPictureShown) return
        val isClear = parameters.number(index = 1, default = 0) == TRANSPARENT
        val reader = SixelReader(bytes = bytes, limit = settings.pictureBytes)
        val palette = machine.colors.base
        val background = palette.background.takeIf { !isClear }
        reader.read(registers = SixelRegisters(palette), background = background)?.let(::show)
    }

    private fun show(data: PictureData) {
        val cut = PictureCut(x = 0, y = 0, width = data.width, height = data.height)
        val size = desk.natural(cut) ?: return
        val stored = machine.keep(data) ?: return
        place(stored = stored, cut = cut, size = size)
    }

    private fun place(stored: StoredPicture, cut: PictureCut, size: PictureSize) {
        val isFixed = machine.modes[Mode.SixelFixed]
        val column = machine.cursor.x.takeIf { !isFixed } ?: 0
        val placement = Placement(stored = stored, cut = cut, size = size, column = column, isCovered = true)
        if (isFixed) {
            stored.add(placement)
            return desk.stay(placement, top = 0)
        }
        desk.put(placement, AfterPicture.Behind.takeIf { machine.modes[Mode.SixelBehind] } ?: AfterPicture.Left)
    }

    private fun ask(item: Int) {
        val isKnown = item in 1..GEOMETRY && settings.isPictureShown
        if (!isKnown) return machine.replies.sequence(ReplyForm.PictureItemUnknown, item, WRONG_ITEM)
        if (item == GEOMETRY) return geometry()
        machine.replies.sequence(ReplyForm.PictureItem, item, SUCCESS, SixelRegisters.COUNT)
    }

    private fun geometry() {
        val width = machine.columns * desk.cellWidth
        val height = machine.rows * desk.cellHeight
        machine.replies.sequence(ReplyForm.PictureSize, width, height)
    }
}
