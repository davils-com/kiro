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

package com.davils.kiro.application.addon.shortcut.keymap.internal

import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.internal.KeyNames
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke

internal object ReservedStrokes {
    private const val SPACE: String = "Space"

    private val command: Set<KeyModifier> = setOf(KeyModifier.Meta)

    private val control: Set<KeyModifier> = setOf(KeyModifier.Control)

    private val alt: Set<KeyModifier> = setOf(KeyModifier.Alt)

    private val shift: Set<KeyModifier> = setOf(KeyModifier.Shift)

    private val tabs: List<String> = listOf("N", "T", "W")

    private val apple: Set<Stroke> = buildSet {
        listOf("Q", "H", KeyNames.TAB, SPACE).forEach { key -> add(Stroke(key, command)) }
        add(Stroke("H", command + alt))
        add(Stroke(KeyNames.ESCAPE, command + alt))
        listOf("3", "4", "5", "Q").forEach { key -> add(Stroke(key, command + shift)) }
        add(Stroke("Q", command + control))
        add(Stroke(SPACE, command + control))
    }

    private val desktop: Set<Stroke> = setOf(
        Stroke("F4", alt),
        Stroke(KeyNames.TAB, alt),
        Stroke(KeyNames.TAB, alt + shift),
        Stroke(KeyNames.ESCAPE, alt),
        Stroke(SPACE, alt),
        Stroke("Delete", control + alt),
        Stroke(KeyNames.ESCAPE, control + shift),
        Stroke(KeyNames.ESCAPE, control),
    )

    private val appleBrowser: Set<Stroke> = buildSet {
        tabs.forEach { key ->
            add(Stroke(key, command))
            add(Stroke(key, command + shift))
        }
        add(Stroke("M", command))
        add(Stroke(KeyNames.TAB, control))
        add(Stroke(KeyNames.TAB, control + shift))
    }

    private val browser: Set<Stroke> = buildSet {
        tabs.forEach { key ->
            add(Stroke(key, control))
            add(Stroke(key, control + shift))
        }
        listOf(KeyNames.TAB, "PageUp", "PageDown").forEach { key -> add(Stroke(key, control)) }
        add(Stroke(KeyNames.TAB, control + shift))
    }

    fun isReserved(stroke: Stroke, platform: KeyPlatform): Boolean {
        val isWindowsKey = !platform.isApple && KeyModifier.Meta in stroke.modifiers
        return isWindowsKey || stroke in reservedOn(platform)
    }

    fun isUnavailable(stroke: Stroke, platform: KeyPlatform): Boolean =
        platform.isBrowser && KeyNames.isExtended(stroke.key)

    private fun reservedOn(platform: KeyPlatform): Set<Stroke> = when (platform) {
        KeyPlatform.MacOs -> apple
        KeyPlatform.Desktop -> desktop
        KeyPlatform.AppleBrowser -> apple + appleBrowser
        KeyPlatform.Browser -> desktop + browser
    }
}
