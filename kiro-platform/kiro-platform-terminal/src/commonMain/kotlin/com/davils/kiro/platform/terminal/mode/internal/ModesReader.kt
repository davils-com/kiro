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

package com.davils.kiro.platform.terminal.mode.internal

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.mode.KeyModes
import com.davils.kiro.platform.terminal.mode.MouseEncoding
import com.davils.kiro.platform.terminal.mode.MouseModes
import com.davils.kiro.platform.terminal.mode.MouseTracking
import com.davils.kiro.platform.terminal.mode.TerminalModes

internal object ModesReader {
    private val tracking: Map<Mode, MouseTracking> = mapOf(
        Mode.MousePress to MouseTracking.Presses,
        Mode.MouseClicks to MouseTracking.Clicks,
        Mode.MouseDrags to MouseTracking.Drags,
        Mode.MouseMoves to MouseTracking.Moves,
    )

    private val encodings: Map<Mode, MouseEncoding> = mapOf(
        Mode.MouseUtf8 to MouseEncoding.Utf8,
        Mode.MouseNumbers to MouseEncoding.Numbers,
        Mode.MouseDecimal to MouseEncoding.Decimal,
        Mode.MousePixels to MouseEncoding.Pixels,
    )

    fun of(machine: Machine): TerminalModes {
        val modes = machine.modes
        return TerminalModes(
            keys = keys(machine),
            mouse = mouse(machine),
            isPasteMarked = modes[Mode.PasteMarked],
            isFocusTold = modes[Mode.FocusTold],
            isLookTold = modes[Mode.LookTold],
            isReversed = modes[Mode.Reverse],
            isSynchronized = modes[Mode.Synchronized],
        )
    }

    private fun keys(machine: Machine): KeyModes {
        val modes = machine.modes
        return KeyModes(
            isCursorKeysApplication = modes[Mode.CursorKeys],
            isKeypadApplication = modes[Mode.Keypad],
            isNewLine = modes[Mode.NewLine],
            isBackspaceControl = modes[Mode.BackspaceKey],
            isLocked = modes[Mode.KeyboardLocked],
            kittyFlags = machine.keyboard.flags,
            otherKeys = machine.keyboard.otherKeys,
        )
    }

    private fun mouse(machine: Machine): MouseModes {
        val modes = machine.modes
        val told = tracking.entries.firstOrNull { [mode, _] -> modes[mode] }
        val written = encodings.entries.firstOrNull { [mode, _] -> modes[mode] }
        return MouseModes(
            tracking = told?.value ?: MouseTracking.None,
            encoding = written?.value ?: MouseEncoding.Bytes,
            isScrollKeys = modes[Mode.AlternateScroll] && machine.isAlternate,
        )
    }
}
