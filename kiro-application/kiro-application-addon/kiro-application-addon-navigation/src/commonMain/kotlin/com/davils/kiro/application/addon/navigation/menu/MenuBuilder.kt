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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.menu.internal.EntryStatus
import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.internal.routeWithoutParameters
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.validation.validateOrThrow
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
public class MenuBuilder internal constructor(private val isLive: Boolean = false) {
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
     * @param isEnabled returns what tells whether the item can be chosen in a window, as for an action.
     * @since 1.0.0
     */
    public fun item(
        destination: Destination<*, *>,
        label: String? = null,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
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
            status = EntryStatus(enabled = isEnabled),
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
     * @param isEnabled returns what tells whether the item can be chosen in a window, as for an action.
     * @since 1.0.0
     */
    public fun item(
        destination: Destination<*, *>,
        label: Message,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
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
            status = EntryStatus(enabled = isEnabled),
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
     * @param isEnabled returns what tells whether the item can be chosen in a window, as for an action.
     * @since 1.0.0
     */
    public fun item(
        route: Route,
        label: String? = null,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        id: String? = null,
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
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
            status = EntryStatus(enabled = isEnabled),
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
     * @param isEnabled returns what tells whether the item can be chosen in a window, as for an action.
     * @since 1.0.0
     */
    public fun item(
        route: Route,
        label: Message,
        icon: IconKey? = null,
        badge: StateFlow<Badge?>? = null,
        shortcut: Shortcut? = null,
        id: String? = null,
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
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
            status = EntryStatus(enabled = isEnabled),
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
        val builder = MenuBuilder(isLive = isLive)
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
        val builder = MenuBuilder(isLive = isLive)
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
     * @param isEnabled returns what tells whether the action can be chosen in a window, called once for each window; a
     *   disabled action stays at its place and its keys go on to whatever else wants them. One that fails disables the
     *   action.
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
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = Message.of(label),
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled),
        ) { pages, _ -> onSelect(pages) }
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
     * @param isEnabled returns what tells whether the action can be chosen in a window, called once for each window; a
     *   disabled action stays at its place and its keys go on to whatever else wants them. One that fails disables the
     *   action.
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
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = label,
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled),
        ) { pages, _ -> onSelect(pages) }
    }

    /**
     * Adds an entry for an action of the keyboard, which has its title, its roles and the keys that start it now.
     *
     * @param action the action of the whole application.
     * @param icon the icon.
     * @param isEnabled returns what tells whether the action can be chosen in a window, called once for each window; a
     *   disabled action stays at its place and its keys go on to whatever else wants them. One that fails disables the
     *   action.
     * @param onSelect runs when the entry is selected or its keys are pressed, with the page router of the window; a
     *   failure is contained. It runs as the action of an entry with an id does.
     * @since 1.0.0
     */
    public fun action(
        action: ShortcutAction,
        icon: IconKey? = null,
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = action.id,
            label = action.title,
            icon = icon,
            shortcut = null,
            described = action,
            roles = action.roles.toSet(),
            status = EntryStatus(enabled = isEnabled),
        ) { pages, _ -> onSelect(pages) }
    }

    /**
     * Adds an entry that is switched on and off and shows a check mark while it is on.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the entry for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the label.
     * @param isOn returns what tells whether the entry is on in a window, called once for each window. One that fails
     *   disables the entry.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the entry.
     * @param isEnabled returns what tells whether the entry can be chosen in a window, as for an action.
     * @param onChange runs when the entry is chosen, with the page router of the window and whether the entry should
     *   be on now; the mark follows [isOn] and not the choice. It runs as an action does.
     * @since 1.0.0
     */
    public fun toggle(
        id: String,
        label: String,
        isOn: (window: WindowHandle) -> LiveValue<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onChange: suspend (pages: PageRouter, isOn: Boolean) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = Message.of(label),
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled, on = isOn, mark = MenuMark.Check),
            onSelect = onChange,
        )
    }

    /**
     * Adds one of several entries of which one is chosen, such as the sorting of a list, and marks it while it is the
     * one.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the entry for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the label.
     * @param isSelected returns what tells whether this entry is the chosen one in a window, called once for each
     *   window. One that fails disables the entry.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the entry.
     * @param isEnabled returns what tells whether the entry can be chosen in a window, as for an action.
     * @param onSelect runs when the entry is chosen, also when it is the chosen one already. It runs as an action does.
     * @since 1.0.0
     */
    public fun choice(
        id: String,
        label: String,
        isSelected: (window: WindowHandle) -> LiveValue<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = Message.of(label),
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled, on = isSelected, mark = MenuMark.Choice),
        ) { pages, _ -> onSelect(pages) }
    }

    /**
     * Adds an entry that is switched on and off and shows a check mark while it is on.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the entry for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the translated label, which follows the language of the application.
     * @param isOn returns what tells whether the entry is on in a window, called once for each window. One that fails
     *   disables the entry.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the entry.
     * @param isEnabled returns what tells whether the entry can be chosen in a window, as for an action.
     * @param onChange runs when the entry is chosen, with the page router of the window and whether the entry should
     *   be on now; the mark follows [isOn] and not the choice. It runs as an action does.
     * @since 1.0.0
     */
    public fun toggle(
        id: String,
        label: Message,
        isOn: (window: WindowHandle) -> LiveValue<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onChange: suspend (pages: PageRouter, isOn: Boolean) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = label,
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled, on = isOn, mark = MenuMark.Check),
            onSelect = onChange,
        )
    }

    /**
     * Adds one of several entries of which one is chosen, such as the sorting of a list, and marks it while it is the
     * one.
     *
     * @param id the id, a dotted name in lower case, unique within the menu; it also names the entry for the
     *   keyboard, so that its shortcut can be changed.
     * @param label the translated label, which follows the language of the application.
     * @param isSelected returns what tells whether this entry is the chosen one in a window, called once for each
     *   window. One that fails disables the entry.
     * @param icon the icon.
     * @param shortcut the keyboard shortcut.
     * @param roles the roles a principal needs to see the entry.
     * @param isEnabled returns what tells whether the entry can be chosen in a window, as for an action.
     * @param onSelect runs when the entry is chosen, also when it is the chosen one already. It runs as an action does.
     * @since 1.0.0
     */
    public fun choice(
        id: String,
        label: Message,
        isSelected: (window: WindowHandle) -> LiveValue<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        roles: Set<String> = emptySet(),
        isEnabled: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
        onSelect: suspend (PageRouter) -> Unit,
    ) {
        entries += MenuEntry.Action(
            id = id,
            label = label,
            icon = icon,
            shortcut = shortcut,
            described = null,
            roles = roles.toSet(),
            status = EntryStatus(enabled = isEnabled, on = isSelected, mark = MenuMark.Choice),
        ) { pages, _ -> onSelect(pages) }
    }

    /**
     * Adds an entry that starts what handles [action] in the window right now, as its keys do, such as closing the tab
     * in front. Nothing about the action is described twice: its title, its keys, its roles and what it does come from
     * where it is declared and handled.
     *
     * The entry is disabled while nothing in the window handles [action]. Only a widget starts it, for the place that
     * has the focus, or had it before the menu took it.
     *
     * @param action the action, of the whole application or of a context.
     * @param label the label; the title of the action by default.
     * @param icon the icon.
     * @param isOn returns what tells whether the entry shows a check mark in a window, called once for each window, or
     *   `null` for an entry without a mark.
     * @since 1.0.0
     */
    public fun command(
        action: ShortcutAction,
        label: Message = action.title,
        icon: IconKey? = null,
        isOn: ((window: WindowHandle) -> LiveValue<Boolean>)? = null,
    ) {
        val mark = isOn?.let { _ -> MenuMark.Check }
        entries += MenuEntry.Command(
            action = action,
            label = label,
            icon = icon,
            status = EntryStatus(on = isOn, mark = mark),
        )
    }

    /**
     * Adds entries that follow a list, such as one for each document that was open before. They stand at the place of
     * this call and change with the list.
     *
     * No keys are bound for them, and [describe] adds no further list. An element whose entries break a rule of a menu
     * is left out, and so is the whole list when it fails; the rest of the menu stays.
     *
     * @param T the type of an element.
     * @param items returns the list a window shows, called once for each window.
     * @param limit the most elements that are shown, the first ones of the list.
     * @param describe describes the entries of an element, again only when the list changes.
     * @throws IllegalArgumentException if [limit] is not between 1 and
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_MENU_ENTRIES], or in the entries of an element.
     * @since 1.0.0
     */
    public fun <T> entries(
        items: (window: WindowHandle) -> LiveValue<List<T>>,
        limit: Int = Limits.MAX_LIVE_ENTRIES,
        describe: MenuBuilder.(item: T) -> Unit,
    ) {
        require(!isLive) { "The entries of a list hold no other list" }
        require(limit in 1..Limits.MAX_MENU_ENTRIES) { "A menu cannot follow $limit entries" }
        entries += MenuEntry.Live(source = items, limit = limit) { item ->
            val builder = MenuBuilder(isLive = true)
            builder.describe(item)
            Menu(key = LIVE, entries = builder.entries()).validateOrThrow(LIVE.id).entries
        }
    }

    /**
     * Adds a named part of the menu without a title, with a separator before and after it where something else stands
     * there. An empty one shows nothing.
     *
     * Sections of one level with the same [id] are shown as one, at the place of the first, also when different addons
     * contribute them. So an application says with an empty section where the entries of others go.
     *
     * @param id the id, a dotted name in lower case.
     * @param block describes the entries of the section.
     * @since 1.0.0
     */
    public fun section(id: String, block: MenuBuilder.() -> Unit = {}) {
        val builder = MenuBuilder(isLive = isLive)
        builder.block()
        entries += MenuEntry.Section(id = id, entries = builder.entries())
    }

    internal fun entries(): List<MenuEntry> = entries.toList()
}

private val LIVE: MenuKey = menuKey(id = "live")

private fun plain(text: String?): Message? {
    val messages = listOfNotNull(text).map(Message::of)
    return messages.firstOrNull()
}
