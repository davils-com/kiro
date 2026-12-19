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

import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut

internal class Stroke(val key: String, val modifiers: Set<KeyModifier>) {
    private val hasCommand: Boolean get() = modifiers.any { modifier -> modifier != KeyModifier.Shift }

    val isTyping: Boolean get() = !hasCommand && KeyNames.isPrintable(key)

    val isTraversal: Boolean get() = !hasCommand && key == KeyNames.TAB

    val isBare: Boolean get() = !hasCommand && !KeyNames.isFunction(key)

    fun mayType(platform: KeyPlatform): Boolean {
        if (!KeyNames.isPrintable(key)) return false
        val held = modifiers - KeyModifier.Shift
        val typing = setOf(KeyModifier.Alt).takeIf { platform.isApple }
            ?: setOf(KeyModifier.Alt, KeyModifier.Control)
        return held == typing
    }

    override fun equals(other: Any?): Boolean = other is Stroke && other.key == key && other.modifiers == modifiers

    override fun hashCode(): Int = listOf(key, modifiers).hashCode()

    override fun toString(): String = "Stroke($key, modifiers=${modifiers.sorted()})"

    companion object {
        fun of(shortcut: Shortcut, platform: KeyPlatform): Stroke =
            Stroke(key = shortcut.key, modifiers = physicalOf(shortcut.modifiers, platform))

        fun of(sequence: KeySequence, platform: KeyPlatform): List<Stroke> =
            sequence.shortcuts.map { shortcut -> of(shortcut, platform) }

        fun physicalOf(modifiers: Set<KeyModifier>, platform: KeyPlatform): Set<KeyModifier> {
            val primary = KeyModifier.Meta.takeIf { platform.isApple } ?: KeyModifier.Control
            val mapped = modifiers.map { modifier -> primary.takeIf { modifier == KeyModifier.Primary } ?: modifier }
            return mapped.toSet()
        }
    }
}
