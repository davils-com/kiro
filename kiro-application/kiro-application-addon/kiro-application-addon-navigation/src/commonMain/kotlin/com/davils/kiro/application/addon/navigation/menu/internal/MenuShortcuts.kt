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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.application.addon.shortcut.Limits as ShortcutLimits

internal class MenuShortcuts(menus: List<Menu>, private val destinations: DestinationLookup) {
    private val named: List<NamedEntry> = menus.flatMap { menu -> namedIn(menu) }
    private val actions: Map<MenuEntry, ShortcutAction> = actionsOf(named)

    private val commands: List<ShortcutAction> = commandsIn(menus)

    val all: List<ShortcutAction> = (actions.values + commands).distinct()

    fun of(entry: MenuEntry): ShortcutAction? = actions[entry]

    override fun toString(): String = "MenuShortcuts(${actions.size})"

    private fun actionsOf(named: List<NamedEntry>): Map<MenuEntry, ShortcutAction> = buildMap {
        named.groupBy { found -> found.id }.forEach { [id, entries] ->
            val fallback = entries.firstNotNullOfOrNull { found -> found.entry.shortcut }
            val made = mutableMapOf<Shortcut?, ShortcutAction>()
            entries.forEach { found ->
                val key = found.entry.shortcut ?: fallback
                put(found.entry, found.described ?: made.getOrPut(key) { actionOf(id, found.title, key) })
            }
        }
    }

    private fun namedIn(menu: Menu): List<NamedEntry> {
        val entries = Menu.flattened(menu.entries)
        val single = entries.filterIsInstance<MenuEntry.Item>().filter { item -> item.isExact && item.id == null }
        val groups = single.groupBy { item -> item.route?.run { this::class } }
        val keyed = groups.values.mapTo(HashSet()) { same ->
            same.firstOrNull { item -> item.shortcut != null } ?: same.first()
        }
        return entries.mapNotNull { entry ->
            when (entry) {
                is MenuEntry.Action -> namedOf(entry)
                is MenuEntry.Item -> itemOf(item = entry, menu = menu).takeIf { entry !in single || entry in keyed }
                is MenuEntry.Group, is MenuEntry.Section, is MenuEntry.Separator -> null
                is MenuEntry.Command, is MenuEntry.Live<*> -> null
            }
        }
    }

    private fun namedOf(action: MenuEntry.Action): NamedEntry =
        NamedEntry(entry = action, id = action.id, title = action.label, described = action.described)

    private fun itemOf(item: MenuEntry.Item, menu: Menu): NamedEntry? {
        val destination = destinationOf(item) ?: return null
        val shared = "$OPEN.${destination.id}".takeUnless { item.isExact }
        val own = "$MENU.${menu.key.id}.${destination.id}"
        val fitting = own.takeIf { name -> name.length <= ShortcutLimits.MAX_ID_LENGTH } ?: destination.id
        return NamedEntry(
            entry = item,
            id = item.id ?: shared ?: fitting,
            title = titleOf(item = item, destination = destination),
            described = null,
        )
    }

    private fun destinationOf(item: MenuEntry.Item): Destination<*, *>? {
        val route = item.route ?: return item.destination
        return item.destination ?: destinations.destinationOf(route)
    }

    private fun titleOf(item: MenuEntry.Item, destination: Destination<*, *>): Message {
        val target = item.route?.let { route -> destination.targetOf(route) }
        val title = target?.run { titled().getOrNull() }
        val usable = title?.takeIf { found -> found.literal?.let(::isShort) ?: true }
        return item.label ?: usable ?: Message.of(destination.id)
    }

    private companion object {
        const val OPEN: String = "navigation.open"

        const val MENU: String = "navigation.menu"

        fun commandsIn(menus: List<Menu>): List<ShortcutAction> {
            val entries = menus.flatMap { menu -> Menu.flattened(menu.entries) }
            return entries.filterIsInstance<MenuEntry.Command>().map { command -> command.action }
        }

        fun isShort(text: String): Boolean = text.isNotBlank() && text.length <= Limits.MAX_TITLE_LENGTH

        fun actionOf(id: String, title: Message, shortcut: Shortcut?): ShortcutAction =
            shortcutAction(id = id, title = title) { shortcut?.let { found -> binding(found) } }
    }
}
