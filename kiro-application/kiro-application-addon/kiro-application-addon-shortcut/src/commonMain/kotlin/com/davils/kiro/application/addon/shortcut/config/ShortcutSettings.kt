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

package com.davils.kiro.application.addon.shortcut.config

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnUnknown
import kotlinx.serialization.Serializable

private const val DEFAULT_TIMEOUT: Long = 1_500L

/**
 * The configuration of the shortcuts, `config://shortcuts.yaml`: the bindings that replace the defaults.
 *
 * @since 1.0.0
 */
public val shortcutConfiguration: ConfigDefinition<ShortcutSettings> = configuration("shortcuts") {
    policies { onUnknown = OnUnknown.Fail }
    validation { settings ->
        val longest = Limits.MAX_SEQUENCE_TIMEOUT.inWholeMilliseconds
        if (settings.sequenceTimeoutMillis !in 0..longest) {
            fail(settings::sequenceTimeoutMillis, "must lie within 0 and $longest")
        }
        if (settings.bindings.size > Limits.MAX_ACTIONS) {
            fail(settings::bindings, "must name at most ${Limits.MAX_ACTIONS} actions")
        }
    }
}

/**
 * What the text of the shortcuts holds.
 *
 * A binding is written as its modifiers and its key joined by `+`, such as `Primary+Shift+S`, where `Primary` is
 * Command on Apple platforms and Control elsewhere; the shortcuts of a sequence are separated by a space, such as
 * `Primary+K Primary+S`. An empty list takes an action off the keyboard.
 *
 * @property bindings the bindings by the id of their action; an action that is not named keeps its defaults.
 * @property sequenceTimeoutMillis how long a sequence waits for its next shortcut, in milliseconds; 0 waits without an
 *   end, for people who need the time.
 * @since 1.0.0
 */
@Serializable
public class ShortcutSettings(
    public val bindings: Map<String, List<String>> = emptyMap(),
    public val sequenceTimeoutMillis: Long = DEFAULT_TIMEOUT,
) {
    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] holds the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShortcutSettings && values() == other.values()

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the count of the bindings and the time.
     *
     * @return the settings as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "ShortcutSettings(bindings=${bindings.size}, sequenceTimeoutMillis=$sequenceTimeoutMillis)"

    private fun values(): List<Any> = listOf(bindings, sequenceTimeoutMillis)
}
