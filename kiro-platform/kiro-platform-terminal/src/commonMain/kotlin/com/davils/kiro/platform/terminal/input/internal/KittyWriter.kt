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

import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.platform.terminal.unicode.internal.codeAt
import com.davils.kiro.platform.terminal.unicode.internal.forEachCode

private const val ESCAPE: String = "\u001B"

private const val EVENTS: Int = 2

private const val ALTERNATES: Int = 4

private const val EVERY_KEY: Int = 8

private const val TEXTS: Int = 16

private const val F3: Int = 13

private const val FIRST_TEXT: Int = 32

internal class KittyWriter(private val modes: TerminalModes) {
    private val isEveryKey: Boolean = has(EVERY_KEY)

    fun write(press: KeyPress): String? {
        val isReleased = press.kind == KeyKind.Release
        val isLegacy = !isEveryKey && isLegacy(press)
        if (isReleased && (isLegacy || !has(EVENTS))) return null
        return when (isLegacy) {
            true -> KeyWriter(modes).write(press)
            false -> full(press)
        }
    }

    private fun full(press: KeyPress): String? {
        val key = press.key ?: return coded(press.code.takeIf { code -> code != 0 } ?: codeOf(press), press)
        return named(key, press)
    }

    private fun named(key: TerminalKey, press: KeyPress): String? {
        val letter = KeyCodes.letters[key].takeIf { key != TerminalKey.F3 }
        val number = KeyCodes.numbers[key].takeIf { key < TerminalKey.F13 } ?: F3.takeIf { key == TerminalKey.F3 }
        return letter?.let { found -> lettered(found, press) }
            ?: number?.let { found -> "$ESCAPE[$found${state(press, isNeeded = false)}~" }
            ?: KeyCodes.kitty[key]?.let { code -> coded(code, press) }
    }

    private fun isLegacy(press: KeyPress): Boolean {
        val modifiers = press.modifiers
        val isPlain = !modifiers.isAlt && !modifiers.isControl && !modifiers.isSuper
        val key = press.key ?: return isPlain && press.text.isNotEmpty()
        val isSilent = KeyCodes.isModifier(key) || key in LOCKS
        val isText = isPlain && key in KeyCodes.keypadTexts && key != TerminalKey.KeypadEnter
        val isSimple = modifiers.isNone && key in SIMPLE
        return isSilent || isText || isSimple
    }

    private fun lettered(letter: Char, press: KeyPress): String {
        val state = state(press, isNeeded = false)
        val first = "1".takeIf { state.isNotEmpty() }.orEmpty()
        return "$ESCAPE[$first$state$letter"
    }

    private fun coded(code: Int, press: KeyPress): String? {
        val shifted = codeOf(press)
        val isOther = shifted != code && shifted != 0
        val isTold = press.modifiers.isShift && has(ALTERNATES) && press.key == null
        val alternate = ":$shifted".takeIf { isTold && isOther }.orEmpty()
        val text = textOf(press)
        return "$ESCAPE[$code$alternate${state(press, isNeeded = text.isNotEmpty())}${text}u".takeIf { code != 0 }
    }

    private fun state(press: KeyPress, isNeeded: Boolean): String {
        val number = KeyCodes.modifierNumber(press.modifiers, isWithLocks = true)
        val event = press.kind.ordinal + 1
        if (has(EVENTS) && event > 1) return ";$number:$event"
        return ";$number".takeIf { number > 1 } ?: ";".takeIf { isNeeded }.orEmpty()
    }

    private fun textOf(press: KeyPress): String {
        val isTold = has(TEXTS) && isEveryKey && press.kind != KeyKind.Release
        val isHeld = press.modifiers.isControl || press.modifiers.isAlt || press.modifiers.isSuper
        val codes = mutableListOf<Int>()
        press.text.forEachCode { _, code -> if (code >= FIRST_TEXT) codes += code }
        val written = codes.joinToString(separator = ":", prefix = ";")
        return written.takeIf { isTold && !isHeld && codes.isNotEmpty() }.orEmpty()
    }

    private fun codeOf(press: KeyPress): Int = press.text.takeIf(String::isNotEmpty)?.codeAt(0) ?: 0

    private fun has(flag: Int): Boolean = modes.keys.kittyFlags and flag != 0

    private companion object {
        val SIMPLE: Set<TerminalKey> = setOf(TerminalKey.Enter, TerminalKey.Tab, TerminalKey.Backspace)
        val LOCKS: Set<TerminalKey> = setOf(TerminalKey.CapsLock, TerminalKey.ScrollLock, TerminalKey.NumLock)
    }
}
