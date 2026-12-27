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

package com.davils.kiro.ui.ai.promptinput

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.ai.conversation.characterOf
import com.davils.kiro.ui.ai.conversation.isComposing

private val sendKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter)

private const val PASTE_LETTER: Char = 'v'

internal class PromptKeys(
    private val lock: PromptLock,
    private val canSubmit: () -> Boolean,
    private val submit: () -> Unit,
    private val paste: () -> Unit,
) {
    fun handle(event: KeyEvent): Boolean {
        val isFirst = lock.isFirst(event)
        if (event.type != KeyEventType.KeyDown || isComposing(event)) return false
        if (isPaste(event)) paste()
        val isSend = event.key in sendKeys && !event.isShiftPressed
        if (isSend && isFirst && canSubmit()) submit()
        return isSend
    }

    private fun isPaste(event: KeyEvent): Boolean {
        val letter = characterOf(event)?.lowercaseChar() ?: PASTE_LETTER.takeIf { event.key == Key.V }
        val isShortcut = (event.isCtrlPressed || event.isMetaPressed) && !event.isAltPressed && letter == PASTE_LETTER
        val isInsert = event.isShiftPressed && event.key == Key.Insert
        return isShortcut || isInsert
    }
}
