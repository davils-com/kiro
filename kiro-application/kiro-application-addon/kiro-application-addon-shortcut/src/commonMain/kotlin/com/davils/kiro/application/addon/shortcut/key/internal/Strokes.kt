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

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import com.davils.kiro.application.addon.shortcut.key.KeyModifier

internal fun strokeOf(event: KeyEvent): Stroke? {
    val typed = characterOf(event)?.let { character -> KeyNames.nameOf(character) }
    val name = typed ?: KeyNames.nameOf(event.key) ?: return null
    val isSign = KeyNames.isPrintable(name) && isAlternateGraph(event)
    return Stroke(key = name, modifiers = heldOf(event)).takeUnless { isSign || isComposing(event) }
}

private fun heldOf(event: KeyEvent): Set<KeyModifier> = buildSet {
    if (event.isCtrlPressed) add(KeyModifier.Control)
    if (event.isAltPressed) add(KeyModifier.Alt)
    if (event.isShiftPressed) add(KeyModifier.Shift)
    if (event.isMetaPressed) add(KeyModifier.Meta)
}
