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

import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.StateFlow

internal sealed interface MenuEntry {
    val label: Message?

    val icon: IconKey?

    val shortcut: Shortcut?

    class Item(
        val destination: Destination<*, *>?,
        val route: Route?,
        val isExact: Boolean,
        val id: String?,
        override val label: Message?,
        override val icon: IconKey?,
        val badge: StateFlow<Badge?>?,
        override val shortcut: Shortcut?,
    ) : MenuEntry {
        override fun toString(): String = "Item(${destination?.id.orEmpty()})"
    }

    class Group(
        override val label: Message,
        override val icon: IconKey?,
        val id: String?,
        val minimum: Int,
        val isInitiallyOpen: Boolean?,
        val entries: List<MenuEntry>,
    ) : MenuEntry {
        override val shortcut: Shortcut? get() = null

        fun withEntries(entries: List<MenuEntry>): Group = Group(
            label = label,
            icon = icon,
            id = id,
            minimum = minimum,
            isInitiallyOpen = isInitiallyOpen,
            entries = entries,
        )

        override fun toString(): String = "Group(entries=${entries.size})"
    }

    object Separator : MenuEntry {
        override val label: Message? get() = null

        override val icon: IconKey? get() = null

        override val shortcut: Shortcut? get() = null

        override fun toString(): String = "Separator"
    }

    class Action(
        val id: String,
        override val label: Message,
        override val icon: IconKey?,
        override val shortcut: Shortcut?,
        val described: ShortcutAction?,
        val roles: Set<String>,
        val onSelect: suspend (PageRouter) -> Unit,
    ) : MenuEntry {
        override fun toString(): String = "Action($id)"
    }
}
