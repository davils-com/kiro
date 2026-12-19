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

package com.davils.kiro.application.addon.shortcut.key.internal

import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import java.awt.event.KeyEvent.VK_F13
import java.awt.event.KeyEvent.VK_F24

internal actual fun currentPlatform(): KeyPlatform {
    val isMac = DesktopPlatform.current() == DesktopPlatform.MacOs
    return KeyPlatform.MacOs.takeIf { isMac } ?: KeyPlatform.Desktop
}

internal actual fun extendedFunctionKeys(): List<Key> = (VK_F13..VK_F24).map { code -> Key(code) }

internal actual fun characterOf(event: KeyEvent): Char? = null

internal actual fun isAlternateGraph(event: KeyEvent): Boolean = event.awtEventOrNull?.isAltGraphDown == true

internal actual fun isComposing(event: KeyEvent): Boolean = false

internal actual fun repetitionOf(event: KeyEvent): Boolean? = null
