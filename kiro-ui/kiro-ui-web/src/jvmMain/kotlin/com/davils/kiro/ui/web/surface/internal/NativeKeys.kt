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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewCommand

internal object NativeKeys {
    private val commands: Map<Key, ViewCommand> = mapOf(
        Key.C to ViewCommand.Copy,
        Key.X to ViewCommand.Cut,
        Key.V to ViewCommand.Paste,
        Key.A to ViewCommand.SelectAll,
        Key.Z to ViewCommand.Undo,
    )

    private val shifted: Map<Key, ViewCommand> = mapOf(Key.Z to ViewCommand.Redo)

    fun handle(event: KeyEvent, view: NativeView): Boolean {
        if (!view.focus.value) return false
        commandOf(event)?.let(view::edit)
        return true
    }

    private fun commandOf(event: KeyEvent): ViewCommand? {
        val isOther = event.isCtrlPressed || event.isAltPressed || event.type != KeyEventType.KeyDown
        if (isOther || !event.isMetaPressed) return null
        val known = shifted.takeIf { event.isShiftPressed } ?: commands
        return known[event.key]
    }
}
