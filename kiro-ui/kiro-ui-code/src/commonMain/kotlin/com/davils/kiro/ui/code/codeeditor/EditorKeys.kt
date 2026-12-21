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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

internal class EditorKeys(
    private val state: TextFieldState,
    private val indentation: Indentation,
    private val onLeave: (isBackward: Boolean) -> Unit,
) {
    var isTabTrapped: Boolean = true

    fun handled(event: KeyEvent, isReadOnly: Boolean): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        if (event.key == Key.Escape) isTabTrapped = false
        val isTab = event.key == Key.Tab
        val isIndent = isTab && isTabTrapped && !isReadOnly
        if (isIndent) indent(isOutdent = event.isShiftPressed)
        if (isTab && !isIndent) onLeave(event.isShiftPressed)
        return isTab
    }

    private fun indent(isOutdent: Boolean) {
        val text = state.text.toString()
        val selection = state.selection
        val edit = when (isOutdent) {
            true -> indentation.outdented(text = text, selection = selection)
            false -> indentation.indented(text = text, selection = selection)
        }
        state.edit {
            replace(start = 0, end = length, text = edit.text)
            this.selection = edit.selection
        }
    }
}
