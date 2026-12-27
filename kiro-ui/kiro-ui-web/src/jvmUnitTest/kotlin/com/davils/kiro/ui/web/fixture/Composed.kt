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

@file:OptIn(InternalComposeUiApi::class)

package com.davils.kiro.ui.web.fixture

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import java.awt.event.KeyEvent as AwtKeyEvent

internal fun composed(event: AwtKeyEvent): KeyEvent = KeyEvent(
    key = Key(event.keyCode),
    type = KeyEventType.KeyDown.takeIf { event.id == AwtKeyEvent.KEY_PRESSED } ?: KeyEventType.KeyUp,
    isCtrlPressed = event.isControlDown,
    isMetaPressed = event.isMetaDown,
    isAltPressed = event.isAltDown,
    isShiftPressed = event.isShiftDown,
    nativeEvent = event,
)
