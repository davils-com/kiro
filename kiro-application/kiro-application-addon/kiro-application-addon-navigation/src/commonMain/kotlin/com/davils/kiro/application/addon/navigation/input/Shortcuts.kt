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

package com.davils.kiro.application.addon.navigation.input

import com.davils.kiro.application.addon.navigation.input.internal.isApplePlatform
import com.davils.kiro.application.addon.navigation.menu.KeyModifier
import com.davils.kiro.application.addon.navigation.menu.Shortcut

private val appleSymbols: Map<KeyModifier, String> = mapOf(
    KeyModifier.Control to "\u2303",
    KeyModifier.Alt to "\u2325",
    KeyModifier.Shift to "\u21E7",
    KeyModifier.Meta to "\u2318",
)

private val names: Map<KeyModifier, String> = mapOf(
    KeyModifier.Control to "Ctrl",
    KeyModifier.Alt to "Alt",
    KeyModifier.Shift to "Shift",
    KeyModifier.Meta to "Meta",
)

private val order: List<KeyModifier> = listOf(KeyModifier.Control, KeyModifier.Alt, KeyModifier.Shift, KeyModifier.Meta)

/**
 * Returns the text of [shortcut] as the platform writes it: on macOS and iOS with the symbols of the modifiers in front
 * of the key, such as `⇧⌘K`, elsewhere with their names joined by `+`, such as `Ctrl+Shift+K`. The primary modifier
 * is Command on Apple platforms and Control elsewhere, the same modifier `NavigationInput` binds.
 *
 * @param shortcut the shortcut.
 * @return its text.
 * @since 1.0.0
 */
public fun shortcutText(shortcut: Shortcut): String = textOf(shortcut = shortcut, isApple = isApplePlatform())

internal fun textOf(shortcut: Shortcut, isApple: Boolean): String {
    val pressed = physicalOf(modifiers = shortcut.modifiers, isApple = isApple)
    val modifiers = order.filter { modifier -> modifier in pressed }
    val symbols = modifiers.joinToString(separator = "") { modifier -> appleSymbols.getValue(modifier) }
    if (isApple) return symbols + shortcut.key
    val parts = modifiers.map { modifier -> names.getValue(modifier) } + shortcut.key
    return parts.joinToString(separator = "+")
}

internal fun physicalOf(modifiers: Set<KeyModifier>, isApple: Boolean): Set<KeyModifier> {
    val primary = KeyModifier.Meta.takeIf { isApple } ?: KeyModifier.Control
    val mapped = modifiers.map { modifier -> primary.takeIf { modifier == KeyModifier.Primary } ?: modifier }
    return mapped.toSet()
}
