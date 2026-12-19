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

package com.davils.kiro.application.addon.shortcut.key

import com.davils.kiro.application.addon.shortcut.key.internal.KeyText

/**
 * Describes one press of a key, such as `shortcut("S", KeyModifier.Primary)`. The key is checked when an action or a
 * menu is described with it.
 *
 * @param key the key: a letter from `A` to `Z`, a digit, or one of [Shortcut.NAMED_KEYS].
 * @param modifiers the modifiers.
 * @return the shortcut.
 * @since 1.0.0
 */
public fun shortcut(key: String, vararg modifiers: KeyModifier): Shortcut = Shortcut(key, modifiers.toSet())

/**
 * Describes shortcuts that are pressed one after the other, such as Control+K and then Control+S.
 *
 * @param first the first shortcut.
 * @param more the shortcuts after it.
 * @return the sequence.
 * @since 1.0.0
 */
public fun sequence(first: Shortcut, vararg more: Shortcut): KeySequence = KeySequence(listOf(first) + more)

/**
 * Returns the text of [shortcut] as the platform writes it: on Apple platforms with the symbols of the modifiers in
 * front of the key, such as `⇧⌘K`, elsewhere with their names joined by `+`, such as `Ctrl+Shift+K`.
 *
 * @param shortcut the shortcut.
 * @param platform the platform.
 * @return its text.
 * @since 1.0.0
 */
public fun shortcutText(shortcut: Shortcut, platform: KeyPlatform = KeyPlatform.current()): String =
    KeyText.shownOf(shortcut = shortcut, platform = platform)

/**
 * Returns the text of [sequence] as the platform writes it, its shortcuts separated by a space, such as
 * `Ctrl+K Ctrl+S`.
 *
 * @param sequence the sequence.
 * @param platform the platform.
 * @return its text.
 * @since 1.0.0
 */
public fun shortcutText(sequence: KeySequence, platform: KeyPlatform = KeyPlatform.current()): String =
    sequence.shortcuts.joinToString(separator = " ") { shortcut -> shortcutText(shortcut, platform) }
