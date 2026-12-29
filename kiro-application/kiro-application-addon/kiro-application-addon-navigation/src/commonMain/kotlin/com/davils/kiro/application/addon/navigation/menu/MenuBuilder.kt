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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.internal.routeWithoutParameters
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.coroutines.flow.StateFlow

/**
 * Describes the entries of a menu or of one of its groups, the block of [menu] and of [group].
 *
 * An item shows a destination and navigates there when it is selected; it is shown only to a principal that holds
 * the roles of its destination and is active while its destination is the top page of the window. Not thread-safe;
 * it lives for one description.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class MenuBuilder internal constructor() {
    private val entries: MutableList<MenuEntry> = mutableListOf()

    /**
     * Adds an item that shows [destination] with the route it has without parameters; the item is active while the
     * top page shows the destination with any route.
     *
     * @param destination the destination, without parameters.
     * @param label the label; the title of the route when `null`.
     * @param icon the icon.
     * @param badge the badge, followed while the menu is shown.
     * @param shortcut the keyboard shortcut.
     * @since 1.0.0
     */
    public fun item(
        destination: Destination<*, *>,
        label: String? = null,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
    ) {
        entries += MenuEntry.Item(
            destination = destination,
            route = destination.routeWithoutParameters(),
            isExact = false,
            id = null,
            label = plain(label),
            icon = icon,
            badge = badge,
            shortcut = shortcut,
        )
    }

    /**
     * Adds an item that shows [destination] with the route it has without parameters; the item is active while the
     * top page shows the destination with any route.
     *
     * @param destination the destination, without parameters.
     * @param label the translated label, which follows the language of the application.
     * @param icon the icon.
     * @param badge the badge, followed while the menu is shown.
     * @param shortcut the keyboard shortcut.
     * @since 1.0.0
     */
    public fun item(
        destination: Destination<*, *>,
        label: Message,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
    ) {
        entries += MenuEntry.Item(
            destination = destination,
            route = destination.routeWithoutParameters(),
            isExact = false,
            id = null,
            label = label,
            icon = icon,
            badge = badge,
            shortcut = shortcut,
        )
    }

    /**
     * Adds an item that shows [route]; the item is active while the top page shows exactly this route.
     *
     * @param route the route, of a destination of the navigation.
     * @param label the label; the title of the route when `null`.
     * @param icon the icon.
     * @param badge the badge, followed while the menu is shown.
     * @param shortcut the keyboard shortcut.
     * @param id names the item for the keyboard, so that its shortcut can be changed, a dotted name in lower case;
     *   needed only where a menu has several items with a shortcut for routes of the same class.
     * @since 1.0.0
     */
    public fun item(
        route: Route,
        label: String? = null,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        id: String? = null,
    ) {
        entries += MenuEntry.Item(
            destination = null,
            route = route,
            isExact = true,
            id = id,
            label = plain(label),
            icon = icon,
            badge = badge,
            shortcut = shortcut,
        )
    }

    /**
     * Adds an item that shows [route]; the item is active while the top page shows exactly this route.
     *
     * @param route the route, of a destination of the navigation.
     * @param label the translated label, which follows the language of the application.
     * @param icon the icon.
     * @param badge the badge, followed while the menu is shown.
     * @param shortcut the keyboard shortcut.
     * @param id names the item for the keyboard, so that its shortcut can be changed, a dotted name in lower case;
     *   needed only where a menu has several items with a shortcut for routes of the same class.
     * @since 1.0.0
     */
    public fun item(
        route: Route,
        label: Message,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        id: String? = null,
    ) {
        entries += MenuEntry.Item(
            destination = null,
            route = route,
            isExact = true,
            id = id,
            label = label,
            icon = icon,
            badge = badge,
            shortcut = shortcut,
        )
    }

    /**
     * Adds a group of entries, such as a submenu of the menu bar or a section of a sidebar. A group without a
     * visible entry is not shown.
     *
     * Groups of one level with the same [id] are shown as one, also when different addons contribute them: the first
     * one gives the label, the icon and the other settings, and the entries follow each other. A group that shows
     * fewer entries than [minimum] is left out and its entries take its place, so that a group appears only once
     * enough belongs together; a group inside of it counts as one entry.
     *
     * @param label the label.
     * @param icon the icon.
     * @param id the id, a dotted name in lower case, which joins the groups of one level that share it, or `null`
     *   for a group of its own.
     * @param minimum the fewest visible entries, separators not counted, with which the group is shown.
     * @param isInitiallyOpen whether a widget that expands and collapses the group shows it open at first, or `null`
     *   for the default of the widget; the group of the active item is always opened.
     * @param block describes the entries of the group.
     * @since 1.0.0
     */
    public fun group(
        label: String,
        icon: IconKey? = null,
        id: String? = null,
        minimum: Int = 1,
        isInitiallyOpen: Boolean? = null,
        block: MenuBuilder.() -> Unit,
    ) {
        val builder = MenuBuilder()
        builder.block()
        entries += MenuEntry.Group(
            label = Message.of(label),
            icon = icon,
            id = id,
            minimum = minimum,
            isInitiallyOpen = isInitiallyOpen,
            entries = builder.entries(),
        )
    }

    /**
     * Adds a group of entries, such as a submenu of the menu bar or a section of a sidebar. A group without a
     * visible entry is not shown.
     *
     * Groups of one level with the same [id] are shown as one, also when different addons contribute them: the first
     * one gives the label, the icon and the other settings, and the entries follow each other. A group that shows
     * fewer entries than [minimum] is left out and its entries take its place, so that a group appears only once
     * enough belongs together; a group inside of it counts as one entry.
     *
     * @param label the translated label, which follows the language of the application.
     * @param icon the icon.
     * @param id the id, a dotted name in lower case, which joins the groups of one level that share it, or `null`
     *   for a group of its own.
     * @param minimum the fewest visible entries, separators not counted, with which the group is shown.
     * @param isInitiallyOpen whether a widget that expands and collapses the group shows it open at first, or `null`
     *   for the default of the widget; the group of the active item is always opened.
     * @param block describes the entries of the group.
     * @since 1.0.0
     */
    public fun group(
        label: Message,
        icon: IconKey? = null,
        id: String? = null,
        minimum: Int = 1,
        isInitiallyOpen: Boolean? = null,
        block: MenuBuilder.() -> Unit,
    ) {
        val builder = MenuBuilder()
        builder.block()
        entries += MenuEntry.Group(
            label = label,
            icon = icon,
            id = id,
            minimum = minimum,
            isInitiallyOpen = isInitiallyOpen,
            entries = builder.entries(),
        )
    }

    /**
     * Adds a separator; separators at the start or the end of a group and next to each other are not shown.
     *
     * @since 1.0.0
     */
    public fun separator() {
        entries += MenuEntry.Separator
    }

    /**
     * Adds an action that runs [onSelect] instead of navigating, such as one that saves or quits.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the action for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the label.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the action.
     * @param onSelect runs when the action is selected, with the page router of the window; a failure is contained. It
     *   runs on the dispatcher of the host and ends by itself, also when its entry disappears or the window closes, and
     *   once at a time in a window. When the application stops, it has a second to end before it is cancelled, which
     *   the log tells.
     * @since 1.0.0
     */
    public fun action(
        id: String,
        label: String,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = Message.of(label),
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            onSelect = onSelect,
        )
    }

    /**
     * Adds an action that runs [onSelect] instead of navigating, such as one that saves or quits.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the action for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the translated label, which follows the language of the application.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the action.
     * @param onSelect runs when the action is selected, with the page router of the window; a failure is contained. It
     *   runs on the dispatcher of the host and ends by itself, also when its entry disappears or the window closes, and
     *   once at a time in a window. When the application stops, it has a second to end before it is cancelled, which
     *   the log tells.
     * @since 1.0.0
     */
    public fun action(
        id: String,
        label: Message,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = label,
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            onSelect = onSelect,
        )
    }

    /**
     * Adds an entry for an action of the keyboard, which has its title, its roles and the keys that start it now.
     *
     * @param action the action of the whole application.
     * @param icon the icon.
     * @param onSelect runs when the entry is selected or its keys are pressed, with the page router of the window; a
     *   failure is contained. It runs as the action of an entry with an id does.
     * @since 1.0.0
     */
    public fun action(action: ShortcutAction, icon: IconKey? = null, onSelect: suspend (PageRouter) -> Unit) {
        entries += MenuEntry.Action(
            id = action.id,
            label = action.title,
            icon = icon,
            shortcut = null,
            described = action,
            roles = action.roles.toSet(),
            onSelect = onSelect,
        )
    }

    internal fun entries(): List<MenuEntry> = entries.toList()
}

private fun plain(text: String?): Message? {
    val messages = listOfNotNull(text).map(Message::of)
    return messages.firstOrNull()
}
