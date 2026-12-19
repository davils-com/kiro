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

package com.davils.kiro.application.addon.shortcut.key

import com.davils.kiro.application.addon.shortcut.key.internal.KeyText
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * The keys of a binding: one [Shortcut], or up to [com.davils.kiro.application.addon.shortcut.Limits.MAX_STROKES]
 * pressed one after the other, such as Control+K and then Control+S. Made with [sequence] or read with [parse].
 *
 * Two sequences are equal when their shortcuts are.
 *
 * @param shortcuts the shortcuts in the order they are pressed.
 * @since 1.0.0
 */
public class KeySequence internal constructor(shortcuts: List<Shortcut>) {
    /**
     * The shortcuts in the order they are pressed.
     *
     * @since 1.0.0
     */
    public val shortcuts: List<Shortcut> = shortcuts.immutableList()

    /**
     * The text of the sequence as a configuration holds it, such as `Primary+K Primary+S`; [parse] reads it back.
     *
     * @since 1.0.0
     */
    public val text: String get() = KeyText.textOf(this)

    /**
     * Compares the shortcuts.
     *
     * @param other the other value.
     * @return whether [other] has the same shortcuts.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is KeySequence && other.shortcuts == shortcuts

    /**
     * Hashes the shortcuts.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = shortcuts.hashCode()

    /**
     * Shows the shortcuts.
     *
     * @return the sequence as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeySequence($text)"

    /**
     * Reads sequences from text.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Reads a sequence from [text]: shortcuts separated by one space, each with its modifiers in front of the key,
         * joined by `+`, such as `Primary+Shift+S` or `Primary+K Primary+S`. Upper and lower case do not matter.
         *
         * @param text the text, from a configuration or a user.
         * @return the sequence, or null when the text is too long, names an unknown key or breaks the grammar.
         * @since 1.0.0
         */
        public fun parse(text: String): KeySequence? = KeyText.parse(text)
    }
}
