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

package com.davils.kiro.platform.terminal.input.internal

import com.davils.kiro.platform.terminal.input.MouseAction
import com.davils.kiro.platform.terminal.input.MouseButton
import com.davils.kiro.platform.terminal.input.MouseKind
import com.davils.kiro.platform.terminal.mode.MouseEncoding
import com.davils.kiro.platform.terminal.mode.MouseTracking
import com.davils.kiro.platform.terminal.mode.TerminalModes

private const val ESCAPE: String = "\u001B"

private const val NO_BUTTON: Int = 3

private const val MOVED: Int = 32

private const val OFFSET: Int = 32

private const val LARGEST_BYTE: Int = 223

private const val LARGEST_UTF8: Int = 2_015

private const val SHIFT: Int = 4

private const val ALT: Int = 8

private const val CONTROL: Int = 16

private val CODES: Map<MouseButton, Int> = mapOf(
    MouseButton.Left to 0,
    MouseButton.Middle to 1,
    MouseButton.Right to 2,
    MouseButton.WheelUp to 64,
    MouseButton.WheelDown to 65,
    MouseButton.WheelLeft to 66,
    MouseButton.WheelRight to 67,
    MouseButton.Back to 128,
    MouseButton.Forward to 129,
)

internal class MouseWriter(private val modes: TerminalModes) {
    fun write(action: MouseAction): String? {
        if (!isWanted(action)) return null
        val code = codeOf(action)
        val column = action.column + 1
        val row = action.row + 1
        val end = 'm'.takeIf { action.kind == MouseKind.Release } ?: 'M'
        val last = released(code, action)
        return when (modes.mouse.encoding) {
            MouseEncoding.Numbers -> "$ESCAPE[<$code;$column;$row$end"
            MouseEncoding.Pixels -> "$ESCAPE[<$code;${action.x + 1};${action.y + 1}$end"
            MouseEncoding.Decimal -> "$ESCAPE[${last + OFFSET};$column;${row}M"
            MouseEncoding.Utf8 -> bytes(code = last, column = column, row = row, largest = LARGEST_UTF8)
            MouseEncoding.Bytes -> bytes(code = last, column = column, row = row, largest = LARGEST_BYTE)
        }
    }

    private fun isWanted(action: MouseAction): Boolean = when (modes.mouse.tracking) {
        MouseTracking.None -> false
        MouseTracking.Presses -> action.kind == MouseKind.Press
        MouseTracking.Clicks -> action.kind != MouseKind.Move
        MouseTracking.Drags -> action.kind != MouseKind.Move || action.button != null
        MouseTracking.Moves -> true
    }

    private fun codeOf(action: MouseAction): Int {
        val button = action.button?.let(CODES::getValue) ?: NO_BUTTON
        val moved = MOVED.takeIf { action.kind == MouseKind.Move } ?: 0
        if (modes.mouse.tracking == MouseTracking.Presses) return button
        val modifiers = action.modifiers
        val held = listOf(SHIFT to modifiers.isShift, ALT to modifiers.isAlt, CONTROL to modifiers.isControl)
        return button + moved + held.filter { [_, isHeld] -> isHeld }.sumOf { [bit, _] -> bit }
    }

    private fun released(code: Int, action: MouseAction): Int =
        (code or NO_BUTTON).takeIf { action.kind == MouseKind.Release } ?: code

    private fun bytes(code: Int, column: Int, row: Int, largest: Int): String? {
        if (column > largest || row > largest) return null
        val places = listOf(code, column, row).map { number -> (number + OFFSET).toChar() }
        return "$ESCAPE[M${places.joinToString(separator = "")}"
    }
}
