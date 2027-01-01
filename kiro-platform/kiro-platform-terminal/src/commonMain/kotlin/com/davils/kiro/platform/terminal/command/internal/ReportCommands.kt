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
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters

private const val READY: Int = 5

private const val CURSOR: Int = 6

private const val PRINTER: Int = 15

private const val KEYS: Int = 25

private const val LANGUAGE: Int = 26

private const val LOCATOR: Int = 55

private const val LOOK: Int = 996

private const val WINDOW_STATE: Int = 11

private const val AREA_PIXELS: Int = 14

private const val CELL_PIXELS: Int = 16

private const val AREA: Int = 18

private const val PUSH_TITLE: Int = 22

private const val POP_TITLE: Int = 23

internal class ReportCommands(private val machine: Machine, private val titles: Titles) {
    private val replies = machine.replies

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "c" to { given -> if (given.number(index = 0, default = 0) == 0) machine.tellDevice() },
        ">c" to { given -> plain(given, ReplyForm.SecondaryDevice) },
        "=c" to { given -> plain(given, ReplyForm.TertiaryDevice) },
        ">q" to { given -> plain(given, ReplyForm.Version) },
        "n" to { given -> state(given.number(index = 0, default = 0)) },
        "?n" to { given -> privateState(given.number(index = 0, default = 0)) },
        "x" to { given -> parameters(given.number(index = 0, default = 0)) },
        "t" to { given -> window(given) },
    )

    fun tellLook() {
        val form = ReplyForm.LookDark.takeIf { machine.colors.base.isDark } ?: ReplyForm.LookLight
        replies.sequence(form)
    }

    private fun plain(given: SequenceParameters, form: ReplyForm) {
        if (given.number(index = 0, default = 0) == 0) replies.sequence(form)
    }

    private fun state(kind: Int) {
        if (kind == READY) replies.sequence(ReplyForm.Ready)
        if (kind == CURSOR) replies.sequence(ReplyForm.CursorPlace, line(), column())
    }

    private fun privateState(kind: Int) {
        when (kind) {
            CURSOR -> replies.sequence(ReplyForm.CursorPlaceExtended, line(), column())
            PRINTER -> replies.sequence(ReplyForm.NoPrinter)
            KEYS -> replies.sequence(ReplyForm.KeysUnlocked)
            LANGUAGE -> replies.sequence(ReplyForm.KeyboardLanguage)
            LOCATOR -> replies.sequence(ReplyForm.NoLocator)
            LOOK -> tellLook()
        }
    }

    private fun parameters(kind: Int) {
        if (kind in 0..1) replies.sequence(ReplyForm.Parameters, kind + 2)
    }

    private fun window(given: SequenceParameters) {
        val size = machine.size
        when (given.number(index = 0, default = 0)) {
            WINDOW_STATE -> replies.sequence(ReplyForm.WindowOpen)
            AREA_PIXELS -> pixels(form = ReplyForm.TextAreaPixels, rows = size.rows, columns = size.columns)
            CELL_PIXELS -> pixels(form = ReplyForm.CellPixels, rows = 1, columns = 1)
            AREA -> replies.sequence(ReplyForm.TextArea, size.rows, size.columns)
            PUSH_TITLE -> titles.push()
            POP_TITLE -> titles.pop()
        }
    }

    private fun pixels(form: ReplyForm, rows: Int, columns: Int) {
        val size = machine.size
        if (size.cellHeight == 0 || size.cellWidth == 0) return
        replies.sequence(form, rows * size.cellHeight, columns * size.cellWidth)
    }

    private fun line(): Int = machine.cursor.y + 1 - (machine.region.top.takeIf { machine.cursor.isOrigin } ?: 0)

    private fun column(): Int = machine.cursor.x + 1 - (machine.region.left.takeIf { machine.cursor.isOrigin } ?: 0)
}
