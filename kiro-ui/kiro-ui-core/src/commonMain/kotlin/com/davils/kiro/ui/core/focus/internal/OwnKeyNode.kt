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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyInputModifierNode

internal class OwnKeyNode(private var onKey: (KeyEvent) -> Boolean) :
    Modifier.Node(),
    FocusEventModifierNode,
    KeyInputModifierNode {
    private var isOwn: Boolean = false

    fun update(onKey: (KeyEvent) -> Boolean) {
        this.onKey = onKey
    }

    override fun onFocusEvent(focusState: FocusState) {
        isOwn = focusState.isFocused
    }

    override fun onPreKeyEvent(event: KeyEvent): Boolean = isOwn && onKey(event)

    override fun onKeyEvent(event: KeyEvent): Boolean = false
}
