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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import java.awt.event.MouseEvent

private const val X11_BACK: Int = 6
private const val X11_FORWARD: Int = 7

private val system: String = System.getProperty("os.name").orEmpty()

private val isLinux: Boolean = system.startsWith("Linux")

@OptIn(ExperimentalComposeUiApi::class)
private val x11Buttons: Map<Int, PointerButton> = mapOf(
    X11_BACK to PointerButton.Back,
    X11_FORWARD to PointerButton.Forward,
)

internal actual fun sideButtonOf(event: PointerEvent): PointerButton? =
    event.awtEventOrNull?.takeIf { isLinux }?.let { found -> x11ButtonOf(id = found.id, button = found.button) }

internal fun x11ButtonOf(id: Int, button: Int): PointerButton? {
    if (id != MouseEvent.MOUSE_PRESSED) return null
    return x11Buttons[button]
}
