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

import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters

private const val OTHER_KEYS: Int = 4

private const val LAST_SHAPE: Int = 6

internal class SettingCommands(private val machine: Machine) {
    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "r" to { given ->
            val bottom = given.number(index = 1, default = machine.rows).coerceAtMost(machine.rows)
            machine.limitRows(top = given.count(0) - 1, bottom = bottom.takeIf { row -> row > 0 } ?: machine.rows)
        },
        "s" to { given -> sides(given) },
        " q" to { given -> shape(given.number(index = 0, default = 0)) },
        "\"q" to { given -> protect(given.number(index = 0, default = 0) == 1) },
        "m" to { given -> StyleCommands.run(machine.cursor.pen, given) },
        ">m" to { given ->
            if (given.number(index = 0, default = 0) == OTHER_KEYS) {
                machine.keyboard.otherKeys = given.number(index = 1, default = 0)
            }
        },
        ">n" to { given -> if (given.number(index = 0, default = 0) == OTHER_KEYS) machine.keyboard.otherKeys = 0 },
        "?m" to { given ->
            if (given.number(index = 0, default = 0) == OTHER_KEYS) {
                machine.replies.sequence(ReplyForm.OtherKeys, machine.keyboard.otherKeys)
            }
        },
        ">u" to { given -> machine.keyboard.push(given.number(index = 0, default = 0)) },
        "<u" to { given -> machine.keyboard.pop(given.count(0)) },
        "=u" to { given ->
            val how = given.number(index = 1, default = 1)
            machine.keyboard.change(flags = given.number(index = 0, default = 0), how = how)
        },
        "?u" to { _ -> machine.replies.sequence(ReplyForm.KeyboardFlags, machine.keyboard.flags) },
    )

    fun shapeNumber(): Int {
        val isSteady = !machine.modes[Mode.CursorBlink]
        return machine.shape.ordinal * 2 + (2.takeIf { isSteady } ?: 1)
    }

    private fun sides(given: SequenceParameters) {
        if (!machine.modes[Mode.Margins]) return machine.save()
        val right = given.number(index = 1, default = machine.columns).coerceAtMost(machine.columns)
        machine.limitColumns(left = given.count(0) - 1, right = right.takeIf { edge -> edge > 0 } ?: machine.columns)
    }

    private fun shape(number: Int) {
        if (number == 0) {
            machine.shape = machine.settings.cursorShape
            machine.modes[Mode.CursorBlink] = machine.settings.isCursorBlinking
            return
        }
        if (number > LAST_SHAPE) return
        machine.shape = CursorShape.entries[(number - 1) / 2]
        machine.modes[Mode.CursorBlink] = number % 2 == 1
    }

    private fun protect(isOn: Boolean) {
        val pen = machine.cursor.pen
        val cleared = pen.style and StyleBits.PROTECTED.inv()
        pen.style = cleared or (StyleBits.PROTECTED.takeIf { isOn } ?: 0)
    }
}
