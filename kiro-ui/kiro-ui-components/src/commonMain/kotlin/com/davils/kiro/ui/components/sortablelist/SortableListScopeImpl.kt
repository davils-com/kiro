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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.runtime.Composable

internal class SortableListScopeImpl : SortableListScope {
    private val collected = mutableListOf<SortableEntry>()
    private val named = mutableMapOf<Int, String>()
    private var group = 0
    private var groups = 0

    val entries: List<SortableEntry> get() = collected.toList()

    val labels: Map<Int, String> get() = named.toMap()

    override fun item(key: Any, label: String, enabled: Boolean, content: @Composable () -> Unit) {
        collected += SortableEntry(key = key, label = label, isEnabled = enabled, group = group, content = content)
    }

    override fun group(label: String, content: SortableListScope.() -> Unit) {
        val outer = group
        groups += 1
        group = groups
        named[group] = label
        content()
        groups += 1
        group = groups
        named[outer]?.let { text -> named[group] = text }
    }
}
