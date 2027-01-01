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
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.platform.terminal.unicode.internal.codeAt

private const val ESCAPE: String = "\u001B"

private const val ALL_KEYS: Int = 2

internal class KeyWriter(private val modes: TerminalModes) {
    fun write(press: KeyPress): String? {
        val key = press.key ?: return text(press)
        return control(key, press.modifiers) ?: lettered(key, press.modifiers) ?: numbered(key, press.modifiers)
            ?: keypad(key, press)
    }

    private fun text(press: KeyPress): String? {
        val modifiers = press.modifiers
        val control = KeyCodes.controlOf(press.text, press.code).takeIf { modifiers.isControl }
        val written = control?.run { toChar().toString() } ?: press.text
        val prefix = ESCAPE.takeIf { modifiers.isAlt }.orEmpty()
        val isWritten = written.isNotEmpty() && !modifiers.isSuper
        val other = otherKey(press, isKnown = control != null || !modifiers.isControl)
        return other ?: "$prefix$written".takeIf { isWritten }
    }

    private fun otherKey(press: KeyPress, isKnown: Boolean): String? {
        val modifiers = press.modifiers
        val code = press.text.takeIf(String::isNotEmpty)?.codeAt(0) ?: press.code
        val isHeld = modifiers.isControl || modifiers.isAlt
        val isUnclear = modes.keys.otherKeys == 1 && !isKnown
        val isTold = isUnclear || modes.keys.otherKeys >= ALL_KEYS
        return "$ESCAPE[27;${numberOf(modifiers)};$code~".takeIf { isTold && isHeld && code != 0 }
    }

    private fun control(key: TerminalKey, modifiers: KeyModifiers): String? {
        val code = KeyCodes.controls[key] ?: return null
        val prefix = ESCAPE.takeIf { modifiers.isAlt }.orEmpty()
        val isOther = modes.keys.otherKeys == ALL_KEYS && !modifiers.isNone && key != TerminalKey.Escape
        val isBackwards = key == TerminalKey.Tab && modifiers.isShift
        val isDeleting = key == TerminalKey.Backspace && modes.keys.isBackspaceControl != modifiers.isControl
        val isBroken = key == TerminalKey.Enter && modes.keys.isNewLine
        val special = "\u001B[Z".takeIf { isBackwards } ?: "\b".takeIf { isDeleting } ?: "\r\n".takeIf { isBroken }
        val other = "$ESCAPE[27;${numberOf(modifiers)};$code~".takeIf { isOther }
        return other ?: "$prefix${special ?: code.toChar()}"
    }

    private fun lettered(key: TerminalKey, modifiers: KeyModifiers): String? {
        val letter = KeyCodes.letters[key] ?: return null
        val isApplication = key >= TerminalKey.F1 || modes.keys.isCursorKeysApplication
        val plain = "${'O'.takeIf { isApplication } ?: '['}$letter"
        return ESCAPE + (plain.takeIf { modifiers.isNone } ?: "[1;${numberOf(modifiers)}$letter")
    }

    private fun numbered(key: TerminalKey, modifiers: KeyModifiers): String? {
        val number = KeyCodes.numbers[key] ?: return null
        val held = ";${numberOf(modifiers)}".takeUnless { modifiers.isNone }.orEmpty()
        return "$ESCAPE[$number$held~"
    }

    private fun keypad(key: TerminalKey, press: KeyPress): String? {
        val plain = KeyCodes.keypadTexts[key] ?: return null
        val isApplication = modes.keys.isKeypadApplication && !press.modifiers.isNumLock
        val written = text(KeyPress(text = press.text.ifEmpty { plain }, modifiers = press.modifiers))
        return "${ESCAPE}O${KeyCodes.keypadLetters[key]}".takeIf { isApplication } ?: written
    }

    private fun numberOf(modifiers: KeyModifiers): Int = KeyCodes.modifierNumber(modifiers, isWithLocks = false)
}
