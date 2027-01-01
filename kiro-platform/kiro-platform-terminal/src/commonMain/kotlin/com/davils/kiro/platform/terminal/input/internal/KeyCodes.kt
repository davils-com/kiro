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

import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.unicode.internal.codeAt

private const val FIRST_LATE_FUNCTION: Int = 57_376

private const val FIRST_KEYPAD: Int = 57_399

private const val FIRST_LOCK: Int = 57_358

private const val FIRST_LEFT: Int = 57_441

private const val FIRST_RIGHT: Int = 57_447

private val LETTERS: List<IntRange> = listOf(0x61..0x7A, 0x41..0x5A)

internal object KeyCodes {
    val letters: Map<TerminalKey, Char> = mapOf(
        TerminalKey.Up to 'A',
        TerminalKey.Down to 'B',
        TerminalKey.Right to 'C',
        TerminalKey.Left to 'D',
        TerminalKey.Home to 'H',
        TerminalKey.End to 'F',
        TerminalKey.F1 to 'P',
        TerminalKey.F2 to 'Q',
        TerminalKey.F3 to 'R',
        TerminalKey.F4 to 'S',
    )

    val numbers: Map<TerminalKey, Int> = mapOf(
        TerminalKey.Insert to 2,
        TerminalKey.Delete to 3,
        TerminalKey.PageUp to 5,
        TerminalKey.PageDown to 6,
        TerminalKey.F5 to 15,
        TerminalKey.F6 to 17,
        TerminalKey.F7 to 18,
        TerminalKey.F8 to 19,
        TerminalKey.F9 to 20,
        TerminalKey.F10 to 21,
        TerminalKey.F11 to 23,
        TerminalKey.F12 to 24,
        TerminalKey.F13 to 25,
        TerminalKey.F14 to 26,
        TerminalKey.F15 to 28,
        TerminalKey.F16 to 29,
        TerminalKey.F17 to 31,
        TerminalKey.F18 to 32,
        TerminalKey.F19 to 33,
        TerminalKey.F20 to 34,
    )

    val controls: Map<TerminalKey, Int> = mapOf(
        TerminalKey.Enter to 13,
        TerminalKey.Tab to 9,
        TerminalKey.Backspace to 127,
        TerminalKey.Escape to 27,
    )

    private val signLetters: Map<TerminalKey, Char> = mapOf(
        TerminalKey.KeypadMultiply to 'j',
        TerminalKey.KeypadAdd to 'k',
        TerminalKey.KeypadSubtract to 'm',
        TerminalKey.KeypadDecimal to 'n',
        TerminalKey.KeypadDivide to 'o',
        TerminalKey.KeypadEnter to 'M',
        TerminalKey.KeypadEqual to 'X',
    )

    private val signTexts: Map<TerminalKey, String> = mapOf(
        TerminalKey.KeypadMultiply to "*",
        TerminalKey.KeypadAdd to "+",
        TerminalKey.KeypadSubtract to "-",
        TerminalKey.KeypadDecimal to ".",
        TerminalKey.KeypadDivide to "/",
        TerminalKey.KeypadEnter to "\r",
        TerminalKey.KeypadEqual to "=",
    )

    val keypadLetters: Map<TerminalKey, Char> = signLetters + digits { digit -> 'p' + digit }

    val keypadTexts: Map<TerminalKey, String> = signTexts + digits(Int::toString)

    val kitty: Map<TerminalKey, Int> = controls +
        between(from = TerminalKey.F13, to = TerminalKey.F24, first = FIRST_LATE_FUNCTION) +
        between(from = TerminalKey.Keypad0, to = TerminalKey.KeypadEqual, first = FIRST_KEYPAD) +
        between(from = TerminalKey.CapsLock, to = TerminalKey.Menu, first = FIRST_LOCK) +
        between(from = TerminalKey.ShiftLeft, to = TerminalKey.SuperLeft, first = FIRST_LEFT) +
        between(from = TerminalKey.ShiftRight, to = TerminalKey.SuperRight, first = FIRST_RIGHT)

    private val controlled: Map<Int, Int> = mapOf(
        ' '.code to 0, '2'.code to 0, '@'.code to 0,
        '3'.code to 27, '['.code to 27, '{'.code to 27,
        '4'.code to 28, '\\'.code to 28, '|'.code to 28,
        '5'.code to 29, ']'.code to 29, '}'.code to 29,
        '6'.code to 30, '^'.code to 30, '~'.code to 30, '`'.code to 0,
        '7'.code to 31, '/'.code to 31, '_'.code to 31, '-'.code to 31,
        '8'.code to 127, '?'.code to 127,
    )

    fun isModifier(key: TerminalKey?): Boolean = key != null && key >= TerminalKey.ShiftLeft

    fun controlOf(text: String, code: Int): Int? {
        val written = text.takeIf(String::isNotEmpty)?.codeAt(0) ?: code
        return letterOf(written) ?: controlled[written] ?: letterOf(code)
    }

    private fun letterOf(code: Int): Int? {
        val place = LETTERS.indexOfFirst { range -> code in range }
        return LETTERS.getOrNull(place)?.let { range -> code - range.first + 1 }
    }

    fun modifierNumber(modifiers: KeyModifiers, isWithLocks: Boolean): Int {
        val bits = listOf(
            1 to modifiers.isShift,
            2 to modifiers.isAlt,
            4 to modifiers.isControl,
            8 to modifiers.isSuper,
            64 to (modifiers.isCapsLock && isWithLocks),
            128 to (modifiers.isNumLock && isWithLocks),
        )
        return 1 + bits.filter { [_, isHeld] -> isHeld }.sumOf { [bit, _] -> bit }
    }

    private fun <T> digits(value: (Int) -> T): Map<TerminalKey, T> =
        (TerminalKey.Keypad0.ordinal..TerminalKey.Keypad9.ordinal).associate { place ->
            TerminalKey.entries[place] to value(place - TerminalKey.Keypad0.ordinal)
        }

    private fun between(from: TerminalKey, to: TerminalKey, first: Int): Map<TerminalKey, Int> =
        (from.ordinal..to.ordinal).associate { place -> TerminalKey.entries[place] to first + place - from.ordinal }
}
