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

package com.davils.kiro.translation.core.locale

import com.davils.kore.core.annotation.DavilsInternal

private const val ESCAPE: Char = '\\'

private const val LINE: Char = 'n'

internal const val ITEM_SEPARATOR: Char = '\u001F'

/**
 * The data of CLDR for one locale: what it changes against its [parent], as the translation compiler writes it.
 *
 * Immutable and thread-safe. Its text is read on the first use.
 *
 * @param parent the data of the locale this one inherits from, or `null` for the root.
 * @param text a line `key=value` for every value that differs from the parent.
 * @since 1.0.0
 */
@DavilsInternal
public class LocaleData(private val parent: LocaleData?, text: String) {
    private val values: Map<String, String> by lazy { valuesOf(text) }

    /**
     * Returns the value of a key, the one of the parent when this data has none.
     *
     * @param key the key, such as `n.sys`.
     * @return the value, or `null` when neither has one or this data has an empty one, which takes it from the parent.
     * @since 1.0.0
     */
    public fun find(key: String): String? {
        val value = values[key] ?: return parent?.find(key)
        return value.ifEmpty { null }
    }

    internal fun items(key: String): List<String> {
        val value = find(key) ?: return emptyList()
        return value.split(ITEM_SEPARATOR)
    }

    override fun toString(): String = "LocaleData(values=${values.size}, isRoot=${parent == null})"

    private fun valuesOf(text: String): Map<String, String> {
        val lines = text.split('\n').filter(String::isNotEmpty)
        return lines.associate { line -> line.substringBefore('=') to unescaped(line.substringAfter('=')) }
    }

    private fun unescaped(value: String): String {
        if (ESCAPE !in value) return value
        val parts = value.split("$ESCAPE$ESCAPE")
        return parts.joinToString(ESCAPE.toString()) { part ->
            part.replace(oldValue = "$ESCAPE$LINE", newValue = "\n")
        }
    }
}
