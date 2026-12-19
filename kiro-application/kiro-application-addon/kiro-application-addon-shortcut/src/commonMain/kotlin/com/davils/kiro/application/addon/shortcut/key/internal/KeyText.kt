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

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut

internal object KeyText {
    private const val JOINER: Char = '+'

    private const val SEPARATOR: Char = ' '

    private val modifiers: Map<String, KeyModifier> =
        KeyModifier.entries.associateBy { modifier -> modifier.name.lowercase() }

    private val symbols: Map<KeyModifier, String> = mapOf(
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

    private val order: List<KeyModifier> =
        listOf(KeyModifier.Control, KeyModifier.Alt, KeyModifier.Shift, KeyModifier.Meta)

    private val signs: Map<String, String> = mapOf(
        "Comma" to ",",
        "Period" to ".",
        "Slash" to "/",
        "Minus" to "-",
        "Equals" to "=",
        "Semicolon" to ";",
        "Apostrophe" to "'",
        "Grave" to "`",
        "Backslash" to "\\",
        "LeftBracket" to "[",
        "RightBracket" to "]",
    )

    private val appleKeys: Map<String, String> = mapOf(
        "Left" to "\u2190",
        "Up" to "\u2191",
        "Right" to "\u2192",
        "Down" to "\u2193",
        "Plus" to "+",
    )

    fun textOf(sequence: KeySequence): String =
        sequence.shortcuts.joinToString(separator = SEPARATOR.toString()) { shortcut -> textOf(shortcut) }

    fun parse(text: String): KeySequence? {
        if (text.length > Limits.MAX_BINDING_LENGTH) return null
        val parts = text.split(SEPARATOR).map { part -> shortcutOf(part) }
        val shortcuts = parts.filterNotNull()
        val isValid = shortcuts.size == parts.size && shortcuts.size <= Limits.MAX_STROKES
        return KeySequence(shortcuts).takeIf { isValid }
    }

    fun shownOf(shortcut: Shortcut, platform: KeyPlatform): String {
        val held = Stroke.physicalOf(modifiers = shortcut.modifiers, platform = platform)
        val pressed = order.filter { modifier -> modifier in held }
        val sign = signs[shortcut.key]
        if (platform.isApple) {
            val key = sign ?: appleKeys[shortcut.key] ?: shortcut.key
            return pressed.joinToString(separator = "", postfix = key) { modifier -> symbols.getValue(modifier) }
        }
        val parts = pressed.map { modifier -> names.getValue(modifier) } + (sign ?: shortcut.key)
        return parts.joinToString(separator = JOINER.toString())
    }

    private fun textOf(shortcut: Shortcut): String {
        val held = shortcut.modifiers.sorted().map { modifier -> modifier.name }
        return (held + shortcut.key).joinToString(separator = JOINER.toString())
    }

    private fun shortcutOf(text: String): Shortcut? {
        val parts = text.split(JOINER)
        val key = KeyNames.canonicalOf(parts.last()) ?: return null
        val held = parts.dropLast(1).map { part -> modifiers[part.lowercase()] }
        val known = held.filterNotNull()
        val isValid = known.size == held.size && known.toSet().size == known.size
        return Shortcut(key = key, modifiers = known.toSet()).takeIf { isValid }
    }
}
