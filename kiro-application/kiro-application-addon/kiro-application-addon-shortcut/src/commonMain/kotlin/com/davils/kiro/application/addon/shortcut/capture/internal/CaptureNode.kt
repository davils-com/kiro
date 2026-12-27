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

package com.davils.kiro.application.addon.shortcut.capture.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyInputModifierNode
import com.davils.kiro.application.addon.shortcut.capture.ShortcutCapture
import com.davils.kiro.application.addon.shortcut.capture.take
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform

internal class CaptureNode(private var capture: ShortcutCapture, private var platform: KeyPlatform) :
    Modifier.Node(),
    FocusEventModifierNode,
    KeyInputModifierNode {
    private var hasFocus: Boolean = false

    fun follow(capture: ShortcutCapture, platform: KeyPlatform) {
        this.platform = platform
        if (this.capture === capture) return
        this.capture.leave(this)
        this.capture = capture
        if (hasFocus) capture.enter(this)
    }

    override fun onFocusEvent(focusState: FocusState) {
        if (hasFocus == focusState.hasFocus) return
        hasFocus = focusState.hasFocus
        if (hasFocus) capture.enter(this)
        if (!hasFocus) capture.leave(this)
    }

    override fun onDetach() {
        hasFocus = false
        capture.leave(this)
    }

    override fun onPreKeyEvent(event: KeyEvent): Boolean = capture.take(event = event, platform = platform)

    override fun onKeyEvent(event: KeyEvent): Boolean = false

    override fun toString(): String = "CaptureNode($capture)"
}
