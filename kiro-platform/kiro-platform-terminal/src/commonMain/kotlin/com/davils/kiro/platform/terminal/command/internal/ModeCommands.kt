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
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters

private const val UNKNOWN: Int = 0

private const val SET: Int = 1

private const val CLEARED: Int = 2

private const val ALWAYS_SET: Int = 3

internal class ModeCommands(private val machine: Machine) {
    private val modes = machine.modes

    private val effects: Map<Mode, (Boolean) -> Unit> = mapOf(
        Mode.Origin to ::origin,
        Mode.Columns to { _ -> columns() },
        Mode.Margins to { isOn -> if (!isOn) machine.freeColumns() },
        Mode.Alternate to ::show,
        Mode.AlternateOld to ::show,
        Mode.CursorSaved to ::keep,
        Mode.AlternateSaved to ::showSaved,
        Mode.SizeTold to { isOn -> if (isOn) tellSize() },
    )

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "h" to { given -> each(given, isPrivate = false) { mode -> change(mode, isOn = true) } },
        "l" to { given -> each(given, isPrivate = false) { mode -> change(mode, isOn = false) } },
        "?h" to { given -> each(given, isPrivate = true) { mode -> change(mode, isOn = true) } },
        "?l" to { given -> each(given, isPrivate = true) { mode -> change(mode, isOn = false) } },
        "?s" to { given -> each(given, isPrivate = true, action = modes::save) },
        "?r" to { given -> each(given, isPrivate = true) { mode -> change(mode, modes.savedOf(mode)) } },
        "\$p" to { given -> ask(given, isPrivate = false) },
        "?\$p" to { given -> ask(given, isPrivate = true) },
        "!p" to { _ -> machine.soften() },
    )

    private fun each(given: SequenceParameters, isPrivate: Boolean, action: (Mode) -> Unit) {
        for (index in 0 until given.count) {
            Mode.of(given.number(index = index, default = 0), isPrivate)?.let(action)
        }
    }

    private fun ask(given: SequenceParameters, isPrivate: Boolean) {
        val number = given.number(index = 0, default = 0)
        val mode = Mode.of(number, isPrivate)
        val form = ReplyForm.PrivateMode.takeIf { isPrivate } ?: ReplyForm.Mode
        machine.replies.sequence(form, number, mode?.let(::stateOf) ?: UNKNOWN)
    }

    private fun stateOf(mode: Mode): Int {
        if (mode.isFixed) return ALWAYS_SET
        return SET.takeIf { modes[mode] } ?: CLEARED
    }

    private fun change(mode: Mode, isOn: Boolean) {
        if (mode.isFixed) return
        modes[mode] = isOn
        if (mode in MOUSE) only(MOUSE, mode, isOn)
        if (mode in PLACES) only(PLACES, mode, isOn)
        effects[mode]?.invoke(isOn)
    }

    fun tellSize() {
        val size = machine.size
        val height = size.rows * size.cellHeight
        val width = size.columns * size.cellWidth
        machine.replies.sequence(ReplyForm.SizeTold, size.rows, size.columns, height, width)
    }

    private fun only(group: Set<Mode>, mode: Mode, isOn: Boolean) {
        group.forEach { other -> modes[other] = isOn && other == mode }
    }

    private fun origin(isOn: Boolean) {
        machine.cursor.isOrigin = isOn
        machine.place(x = 0, y = 0)
    }

    private fun columns() {
        if (!modes[Mode.ColumnsAllowed]) return
        machine.limitRows(top = 0, bottom = machine.rows)
        machine.clearScreen()
    }

    private fun keep(isOn: Boolean) {
        if (isOn) return machine.save()
        machine.restore()
    }

    private fun show(isOn: Boolean) {
        if (isOn == machine.isAlternate) return
        if (!isOn) machine.screen.clear(0)
        machine.show(isAlternate = isOn)
    }

    private fun showSaved(isOn: Boolean) {
        if (isOn == machine.isAlternate) return
        if (isOn) {
            machine.save()
            machine.show(isAlternate = true)
            machine.screen.clear(0)
            return
        }
        machine.show(isAlternate = false)
        machine.restore()
    }

    private companion object {
        val MOUSE: Set<Mode> = setOf(Mode.MousePress, Mode.MouseClicks, Mode.MouseDrags, Mode.MouseMoves)
        val PLACES: Set<Mode> = setOf(Mode.MouseUtf8, Mode.MouseNumbers, Mode.MouseDecimal, Mode.MousePixels)
    }
}
