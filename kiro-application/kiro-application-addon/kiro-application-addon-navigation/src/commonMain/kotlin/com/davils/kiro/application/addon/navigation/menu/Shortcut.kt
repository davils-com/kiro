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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableSet

/**
 * A keyboard shortcut of a menu entry, made with [shortcut]; the user interface binds it and shows it the way the
 * platform does.
 *
 * Two shortcuts are equal when their keys and modifiers are.
 *
 * @property key the key: a letter from `A` to `Z`, a digit, or one of [NAMED_KEYS].
 * @since 1.0.0
 */
public class Shortcut internal constructor(public val key: String, modifiers: Set<KeyModifier>) {
    /**
     * The modifiers.
     *
     * @since 1.0.0
     */
    public val modifiers: Set<KeyModifier> = modifiers.immutableSet()

    internal val isValid: Boolean
        get() {
            val isSingle = key.length == 1 && key.single() in SINGLE_KEYS
            return isSingle || key in NAMED_KEYS
        }

    /**
     * Compares key and modifiers.
     *
     * @param other the other value.
     * @return whether [other] is the same shortcut.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is Shortcut && other.key == key && other.modifiers == modifiers

    /**
     * Hashes key and modifiers.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = key.hashCode() * HASH_FACTOR + modifiers.hashCode()

    /**
     * Shows key and modifiers.
     *
     * @return the shortcut as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Shortcut($key, modifiers=${modifiers.sorted()})"

    /**
     * The named keys a shortcut may use.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val HASH_FACTOR: Int = 31

        private val SINGLE_KEYS: Set<Char> = (('A'..'Z') + ('0'..'9')).toSet()

        /**
         * The keys with a name: `Enter`, `Escape`, `Tab`, `Space`, `Backspace`, `Delete`, `Insert`, `Home`, `End`,
         * `PageUp`, `PageDown`, the arrows `Up`, `Down`, `Left` and `Right`, `Comma`, `Period`, `Slash`, `Minus`,
         * `Plus` and `F1` to `F24`; `F13` to `F24` work on the desktop only.
         *
         * @since 1.0.0
         */
        public val NAMED_KEYS: Set<String> = (
            listOf(
                "Enter", "Escape", "Tab", "Space", "Backspace", "Delete", "Insert", "Home", "End", "PageUp", "PageDown",
                "Up", "Down", "Left", "Right", "Comma", "Period", "Slash", "Minus", "Plus",
            ) +
                (1..24).map { number -> "F$number" }
            ).toSet().immutableSet()
    }
}
