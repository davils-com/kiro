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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarState

private val altKeys: Set<Key> = setOf(Key.AltLeft, Key.AltRight)

internal class MenubarStateKeys(private val state: MenubarState) {
    private val options: MenubarOptions? get() = state.controls?.options

    fun watch(event: KeyEvent) {
        val isAlt = event.key in altKeys
        when (event.type) {
            KeyEventType.KeyDown if isAlt && !event.isWithOthers -> state.alt.press()
            KeyEventType.KeyDown -> state.alt.disturb()
            KeyEventType.KeyUp if isAlt -> state.alt.release()
        }
    }

    fun handle(event: KeyEvent): Boolean {
        val isDown = event.type == KeyEventType.KeyDown
        val isAltUp = event.type == KeyEventType.KeyUp && event.key in altKeys
        return (isAltUp && isToggledByAlt()) || (isDown && (isToggledByF10(event) || isLetter(event)))
    }

    private fun isToggledByAlt(): Boolean = state.alt.isReleasedAlone && options?.isOpenedByAlt == true && toggle()

    private fun isToggledByF10(event: KeyEvent): Boolean {
        val isPlain = !event.isWithOthers && !event.isAltPressed
        return event.key == Key.F10 && isPlain && options?.isOpenedByF10 == true && toggle()
    }

    private fun isLetter(event: KeyEvent): Boolean {
        val letter = letterOf(event)?.takeIf { event.isAltPressed && !event.isWithOthers } ?: return false
        return state.controls?.openLetter(letter) == true
    }

    private fun toggle(): Boolean {
        val isLeaving = state.isActive
        if (isLeaving) state.leave()
        return isLeaving || state.enter()
    }
}

private val KeyEvent.isWithOthers: Boolean get() = isCtrlPressed || isMetaPressed || isShiftPressed
