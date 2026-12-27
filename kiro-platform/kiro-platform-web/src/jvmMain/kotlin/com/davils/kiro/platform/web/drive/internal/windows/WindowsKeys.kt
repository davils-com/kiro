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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kore.core.annotation.DavilsInternal
import java.awt.event.KeyEvent

internal object WindowsKeys {
    private val codes: Map<Int, Int> = mapOf(
        KeyEvent.VK_ENTER to 0x0D,
        KeyEvent.VK_INSERT to 0x2D,
        KeyEvent.VK_DELETE to 0x2E,
        KeyEvent.VK_SEMICOLON to 0xBA,
        KeyEvent.VK_EQUALS to 0xBB,
        KeyEvent.VK_COMMA to 0xBC,
        KeyEvent.VK_MINUS to 0xBD,
        KeyEvent.VK_PERIOD to 0xBE,
        KeyEvent.VK_SLASH to 0xBF,
        KeyEvent.VK_OPEN_BRACKET to 0xDB,
        KeyEvent.VK_BACK_SLASH to 0xDC,
        KeyEvent.VK_CLOSE_BRACKET to 0xDD,
    )

    private val masks: Map<ViewModifier, Int> = mapOf(
        ViewModifier.Shift to 1,
        ViewModifier.Control to 2,
        ViewModifier.Alt to 4,
        ViewModifier.Meta to 8,
    )

    fun codeOf(key: ViewKey): Int = codes[key.code] ?: key.code

    fun maskOf(key: ViewKey): Int = masks.filterKeys { modifier -> modifier in key.modifiers }.values.sum()
}
