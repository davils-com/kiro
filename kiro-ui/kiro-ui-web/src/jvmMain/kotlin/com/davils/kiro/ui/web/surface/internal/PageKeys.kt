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

import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.platform.web.view.ViewInput

internal object PageKeys {
    fun handle(event: KeyEvent, input: ViewInput, manager: FocusManager): Boolean {
        val isLeaving = event.key == Key.Tab && event.isCtrlPressed
        if (!isLeaving) return event.awtEventOrNull?.let(input::type) == true
        val direction = FocusDirection.Previous.takeIf { event.isShiftPressed } ?: FocusDirection.Next
        return event.type != KeyEventType.KeyDown || manager.moveFocus(direction)
    }
}
