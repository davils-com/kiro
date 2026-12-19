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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.collection.immutableMap
import com.davils.kore.core.collection.immutableSet
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * What a [ShortcutStore] holds: the bindings that replace the defaults of actions, as text.
 *
 * Immutable and thread-safe.
 *
 * @param bindings the texts of the bindings by the id of their action; an empty list takes the action off the keyboard.
 * @param enforced the ids of the actions whose bindings an administrator enforces.
 * @property sequenceTimeout how long a key sequence waits for its next shortcut; zero waits without an end.
 * @since 1.0.0
 */
public class ShortcutOverrides(
    bindings: Map<String, List<String>> = emptyMap(),
    enforced: Set<String> = emptySet(),
    public val sequenceTimeout: Duration = DEFAULT_SEQUENCE_TIMEOUT,
) {
    /**
     * The texts of the bindings by the id of their action.
     *
     * @since 1.0.0
     */
    public val bindings: Map<String, List<String>> =
        bindings.mapValues { [_, texts] -> texts.immutableList() }.immutableMap()

    /**
     * The ids of the actions whose bindings an administrator enforces.
     *
     * @since 1.0.0
     */
    public val enforced: Set<String> = enforced.immutableSet()

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] holds the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShortcutOverrides && other.values() == values()

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the counts.
     *
     * @return the overrides as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutOverrides(bindings=${bindings.size}, enforced=${enforced.size})"

    private fun values(): List<Any> = listOf(bindings, enforced, sequenceTimeout)

    /**
     * Holds the defaults.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * How long a key sequence waits for its next shortcut unless the store says otherwise.
         *
         * @since 1.0.0
         */
        public val DEFAULT_SEQUENCE_TIMEOUT: Duration = 1_500.milliseconds
    }
}
