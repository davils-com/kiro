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

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class MenuValues(private val window: WindowHandle, private val onFailure: (Throwable) -> Unit) {
    private val followed: MutableStateFlow<Map<MenuEntry, EntryValues>> = MutableStateFlow(emptyMap())

    fun expanded(entries: List<MenuEntry>): List<MenuEntry> = entries.flatMap { entry ->
        when (entry) {
            is MenuEntry.Group -> listOf(entry.withEntries(expanded(entry.entries)))
            is MenuEntry.Section -> listOf(entry.withEntries(expanded(entry.entries)))
            is MenuEntry.Live<*> -> valuesOf(entry).entries(onFailure)
            is MenuEntry.Item, is MenuEntry.Action, is MenuEntry.Command, is MenuEntry.Separator -> listOf(entry)
        }
    }

    fun stateOf(entry: MenuEntry): EntryState = valuesOf(entry).read(onFailure)

    fun changesOf(entries: Set<MenuEntry>): Set<Flow<Any?>> {
        followed.update { known -> known.filterKeys { entry -> entry in entries } }
        return entries.flatMapTo(LinkedHashSet()) { entry -> valuesOf(entry).changes }
    }

    override fun toString(): String = "MenuValues(followed=${followed.value.size})"

    private fun valuesOf(entry: MenuEntry): EntryValues {
        val isFixed = entry !is MenuEntry.Live<*> && entry.status.enabled == null && entry.status.on == null
        if (isFixed) return EntryValues.Fixed
        return followed.value[entry] ?: createdFor(entry)
    }

    private fun createdFor(entry: MenuEntry): EntryValues {
        val found = isolated {
            EntryValues(
                enabled = entry.status.enabled?.invoke(window),
                on = entry.status.on?.invoke(window),
                live = (entry as? MenuEntry.Live<*>)?.followedIn(window),
            )
        }
        found.onFailure(onFailure)
        val created = found.getOrDefault(EntryValues.Broken)
        followed.update { known -> known + (entry to created) }
        return created
    }
}
