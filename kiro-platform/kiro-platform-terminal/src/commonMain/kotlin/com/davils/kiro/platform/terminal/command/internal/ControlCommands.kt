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

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.Writer
import com.davils.kiro.platform.terminal.mode.internal.Mode

private const val BELL: Int = 0x07

private const val BACKSPACE: Int = 0x08

private const val TAB: Int = 0x09

private const val LINE_FEED: Int = 0x0A

private const val FORM_FEED: Int = 0x0C

private const val CARRIAGE_RETURN: Int = 0x0D

private const val SHIFT_OUT: Int = 0x0E

private const val SHIFT_IN: Int = 0x0F

internal class ControlCommands(
    private val machine: Machine,
    private val writer: Writer,
    private val moves: CursorCommands,
) {
    private val cursor = machine.cursor

    fun run(code: Int) {
        when (code) {
            BELL -> machine.tell(TerminalEvent.Bell)
            BACKSPACE -> backspace()
            TAB -> moves.nextTab()
            in LINE_FEED..FORM_FEED -> lineFeed()
            CARRIAGE_RETURN -> writer.carriageReturn()
            SHIFT_OUT -> cursor.charsets.shift(1)
            SHIFT_IN -> cursor.charsets.shift(0)
        }
    }

    private fun lineFeed() {
        writer.index()
        if (machine.modes[Mode.NewLine]) writer.carriageReturn()
    }

    private fun backspace() {
        val isReversed = machine.modes[Mode.ReverseWrap] && machine.modes[Mode.Wrap]
        val left = machine.region.left.takeIf { edge -> cursor.x >= edge } ?: 0
        if (isReversed && cursor.isWrapPending) {
            cursor.isWrapPending = false
            return
        }
        val isAtStart = cursor.x == left && cursor.y > machine.region.top
        if (isReversed && isAtStart && machine.screen[cursor.y - 1].isWrapped) {
            return cursor.move(x = machine.region.right - 1, y = cursor.y - 1)
        }
        moves.left(1)
    }
}
