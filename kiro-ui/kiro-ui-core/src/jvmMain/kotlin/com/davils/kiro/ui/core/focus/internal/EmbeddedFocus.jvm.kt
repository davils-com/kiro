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

import org.jetbrains.skiko.SkiaLayer
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.awt.Window
import javax.swing.JRootPane

internal actual fun isFocusEmbedded(): Boolean {
    val owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return false
    return isEmbedded(owner)
}

internal fun isEmbedded(owner: Component): Boolean {
    val isFrame = owner is Window || owner is JRootPane
    val parents = generateSequence(owner) { component -> component.parent }
    return !isFrame && parents.none { component -> component is SkiaLayer }
}
