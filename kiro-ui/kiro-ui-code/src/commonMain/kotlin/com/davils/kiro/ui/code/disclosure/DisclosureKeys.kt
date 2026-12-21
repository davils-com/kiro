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

package com.davils.kiro.ui.code.disclosure

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Which parts of a developer view are shown, by their keys, such as the suites of test results or the properties of a
 * schema.
 *
 * @param initial the keys of the parts that are shown at first.
 * @since 1.0.0
 */
@Stable
public class DisclosureKeys(initial: Set<String> = emptySet()) {
    /**
     * The keys of the parts that are shown.
     *
     * @since 1.0.0
     */
    public var expanded: Set<String> by mutableStateOf(initial)

    /**
     * Returns whether the part of a key is shown.
     *
     * @param key the key of the part.
     * @return whether the part is shown.
     * @since 1.0.0
     */
    public fun isExpanded(key: String): Boolean = key in expanded

    /**
     * Shows the part of a key if it is hidden and hides it if it is shown.
     *
     * @param key the key of the part.
     * @since 1.0.0
     */
    public fun toggle(key: String) {
        expanded = (expanded - key).takeIf { key in expanded } ?: expanded + key
    }

    override fun toString(): String = "DisclosureKeys(expanded=${expanded.size})"
}

/**
 * Remembers which parts of a developer view are shown.
 *
 * @param initial the keys of the parts that are shown at first.
 * @return the remembered keys.
 * @since 1.0.0
 */
@Composable
public fun rememberDisclosureKeys(initial: Set<String> = emptySet()): DisclosureKeys =
    remember { DisclosureKeys(initial = initial) }
