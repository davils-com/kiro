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

package com.davils.kiro.platform.web.drive.internal.linux

import java.awt.event.InputEvent
import java.awt.event.KeyEvent

internal object KeySymbols {
    const val SHIFT: Int = 1
    const val CONTROL: Int = 4
    const val ALT: Int = 8
    const val META: Int = 0x1000_0000

    private const val LATIN: Int = 0x100
    private const val UNICODE: Int = 0x0100_0000
    private const val BACK_TAB: Int = 0xFE20
    private const val PAD_ENTER: Int = 0xFF8D

    private val named: Map<Int, Int> = mapOf(
        KeyEvent.VK_BACK_SPACE to 0xFF08,
        KeyEvent.VK_TAB to 0xFF09,
        KeyEvent.VK_ENTER to 0xFF0D,
        KeyEvent.VK_ESCAPE to 0xFF1B,
        KeyEvent.VK_HOME to 0xFF50,
        KeyEvent.VK_LEFT to 0xFF51,
        KeyEvent.VK_UP to 0xFF52,
        KeyEvent.VK_RIGHT to 0xFF53,
        KeyEvent.VK_DOWN to 0xFF54,
        KeyEvent.VK_PAGE_UP to 0xFF55,
        KeyEvent.VK_PAGE_DOWN to 0xFF56,
        KeyEvent.VK_END to 0xFF57,
        KeyEvent.VK_INSERT to 0xFF63,
        KeyEvent.VK_DELETE to 0xFFFF,
        KeyEvent.VK_SHIFT to 0xFFE1,
        KeyEvent.VK_CONTROL to 0xFFE3,
        KeyEvent.VK_CAPS_LOCK to 0xFFE5,
        KeyEvent.VK_ALT to 0xFFE9,
        KeyEvent.VK_META to 0xFFEB,
        KeyEvent.VK_ALT_GRAPH to 0xFE03,
        KeyEvent.VK_F1 to 0xFFBE,
        KeyEvent.VK_F2 to 0xFFBF,
        KeyEvent.VK_F3 to 0xFFC0,
        KeyEvent.VK_F4 to 0xFFC1,
        KeyEvent.VK_F5 to 0xFFC2,
        KeyEvent.VK_F6 to 0xFFC3,
        KeyEvent.VK_F7 to 0xFFC4,
        KeyEvent.VK_F8 to 0xFFC5,
        KeyEvent.VK_F9 to 0xFFC6,
        KeyEvent.VK_F10 to 0xFFC7,
        KeyEvent.VK_F11 to 0xFFC8,
        KeyEvent.VK_F12 to 0xFFC9,
    )

    private val held: Map<Int, Int> = mapOf(
        InputEvent.SHIFT_DOWN_MASK to SHIFT,
        InputEvent.CTRL_DOWN_MASK to CONTROL,
        InputEvent.ALT_DOWN_MASK to ALT,
        InputEvent.META_DOWN_MASK to META,
    )

    private val shortcuts: IntRange = KeyEvent.VK_SPACE..KeyEvent.VK_CLOSE_BRACKET

    fun of(event: KeyEvent): Int? {
        val isShifted = event.isShiftDown && event.keyCode == KeyEvent.VK_TAB
        val isOnPad = event.keyLocation == KeyEvent.KEY_LOCATION_NUMPAD && event.keyCode == KeyEvent.VK_ENTER
        val special = BACK_TAB.takeIf { isShifted } ?: PAD_ENTER.takeIf { isOnPad }
        return special ?: named[event.keyCode] ?: shortcutOf(event)
    }

    fun of(letter: Char): Int = letter.code.takeIf { code -> code < LATIN } ?: (UNICODE + letter.code)

    fun isLetter(symbol: Int): Boolean = symbol < LATIN

    fun modifiersOf(event: KeyEvent): Int = held.filterKeys { mask -> event.modifiersEx and mask != 0 }.values.sum()

    private fun shortcutOf(event: KeyEvent): Int? {
        val isShortcut = event.isControlDown || event.isMetaDown || event.isAltDown
        if (!isShortcut || event.isAltGraphDown || event.keyCode !in shortcuts) return null
        val letter = event.keyCode.toChar()
        return of(letter.takeIf { event.isShiftDown } ?: letter.lowercaseChar())
    }
}
