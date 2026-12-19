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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kiro.application.addon.shortcut.key.KeySequence

/**
 * Something about a binding that a person should know, above all a conflict. It holds ids and bindings that were read
 * and checked, never a text that was not.
 *
 * Two findings are equal when their values are. Immutable and thread-safe.
 *
 * @property kind what it says.
 * @property action the id of the action it is about, or null when the store names one with an id that is not valid.
 * @property rival the id of the other action of a conflict, or null.
 * @property context the id of the context of the action, or null for the whole application.
 * @property binding the binding, or null when there is none that can be shown.
 * @property source where the binding comes from.
 * @since 1.0.0
 */
public class KeymapFinding internal constructor(
    public val kind: FindingKind,
    public val action: String?,
    public val rival: String? = null,
    public val context: String? = null,
    public val binding: KeySequence? = null,
    public val source: BindingSource = BindingSource.Default,
) {
    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same finding.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is KeymapFinding && other.values() == values()

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the kind, the ids and the binding.
     *
     * @return the finding as text.
     * @since 1.0.0
     */
    override fun toString(): String {
        val named = listOf("action" to action, "rival" to rival, "context" to context, "binding" to binding?.text)
        val shown = named.mapNotNull { [name, value] -> value?.let { text -> "$name=$text" } }
        return "KeymapFinding($kind, ${shown.joinToString()}, source=$source)"
    }

    private fun values(): List<Any?> = listOf(kind, action, rival, context, binding, source)
}
