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

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageHold
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.TargetRouter
import com.davils.kiro.application.addon.navigation.stack.internal.isPermittedFor
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

private fun tidied(nodes: List<MenuNode>): List<MenuNode> {
    val kept = nodes.filterIndexed { index, node ->
        val previous = nodes.getOrNull(index - 1)
        val isAfterEntry = previous != null && previous !is MenuNode.Separator
        node !is MenuNode.Separator || isAfterEntry
    }
    return kept.dropLastWhile { node -> node is MenuNode.Separator }
}

internal class MenuTreeImpl(
    override val key: MenuKey,
    private val menus: StateFlow<List<Menu>>,
    private val pages: TargetRouter,
    private val environment: RouterEnvironment,
    private val runs: MenuRuns,
    window: WindowHandle,
    private val shortcuts: (MenuEntry) -> ShortcutAction?,
) : MenuTree {
    private val values: MenuValues = MenuValues(window) { cause ->
        contained(call = ForeignCall.MenuState, destination = null, cause = cause)
    }
    private val current: MutableStateFlow<List<MenuNode>> = MutableStateFlow(emptyList())

    override val nodes: StateFlow<List<MenuNode>> = current.asStateFlow()

    fun start() {
        val _ = refresh()
        environment.scope.launch { menus.collectLatest { _ -> follow() } }
    }

    override suspend fun select(item: MenuNode.Item): NavigationResult {
        val target = ownTargetOf(item) ?: return NavigationResult.NotFound
        return pages.navigateTo(target = target, options = OPTIONS, kind = NavigationKind.Navigate)
    }

    override suspend fun selectBeside(item: MenuNode.Item): NavigationResult {
        val target = ownTargetOf(item) ?: return NavigationResult.NotFound
        return pages.navigateBeside(target = target, options = OPTIONS, kind = NavigationKind.Navigate)
    }

    override suspend fun run(action: MenuNode.Action): Boolean {
        val entry = action.entry
        val principal = environment.principal.value
        val isHeld = pages.holding.current?.allowsAction(entry.id) == false
        val isOwn = Menu.flattened(shown()).any { found -> found === entry }
        val isPermitted = entry.roles.isEmpty() || principal?.hasAllRoles(entry.roles) == true
        if (!isOwn || !isPermitted || isHeld) return false
        val state = values.stateOf(entry)
        return state.isEnabled && runs.run(tree = this, entry = entry) { selected(entry = entry, isOn = !state.isOn) }
    }

    override fun toString(): String = "MenuTree(${key.id}, entries=${entriesOf(menus.value).size})"

    private fun ownTargetOf(item: MenuNode.Item): Target? {
        val isOwn = itemsOf(shown()).any { found -> found === item.entry }
        val state = values.stateOf(item.entry)
        return targetOf(item.entry)?.takeIf { isOwn && state.isEnabled }
    }

    private suspend fun follow() {
        while (true) {
            val triggers = refresh()
            val changes = triggers.map { [trigger, call] ->
                trigger.catch { cause ->
                    contained(call = call, destination = null, cause = cause)
                    emit(Unit)
                }
            }
            val latest = changes.merge().conflate()
            val _ = latest.first { _ -> refresh().keys != triggers.keys }
        }
    }

    private suspend fun selected(entry: MenuEntry.Action, isOn: Boolean): Boolean {
        val result = attempted { entry.onSelect(pages, isOn) }
        result.onFailure { cause -> contained(call = ForeignCall.MenuAction, destination = null, cause = cause) }
        return result.isSuccess
    }

    private fun refresh(): Map<Flow<Any?>, ForeignCall> {
        val entries = shown()
        val view = View(
            principal = environment.principal.value,
            top = pages.stack.value.page,
            hold = pages.holding.current,
        )
        current.value = nodesOf(entries = entries, prefix = "", view = view)
        val badges = itemsOf(entries).mapNotNull { item -> item.badge }
        val described = Menu.flattened(entriesOf(menus.value)) + Menu.flattened(entries)
        val states = values.changesOf(described.toSet())
        val stacks: List<Flow<Any?>> = listOf(pages.stack, pages.hold, environment.principal)
        return (stacks + badges).associateWith { ForeignCall.Badge } + states.associateWith { ForeignCall.MenuState }
    }

    private fun shown(): List<MenuEntry> = values.expanded(entriesOf(menus.value))

    private fun entriesOf(found: List<Menu>): List<MenuEntry> =
        joinedOf(found.filter { menu -> menu.key == key }.flatMap { menu -> menu.entries })

    private fun itemsOf(entries: List<MenuEntry>): List<MenuEntry.Item> =
        Menu.flattened(entries).filterIsInstance<MenuEntry.Item>()

    private fun targetOf(item: MenuEntry.Item): Target? {
        val route = item.route ?: return null
        return item.destination?.targetOf(route) ?: environment.destinations.targetOf(route)
    }

    private fun nodesOf(entries: List<MenuEntry>, prefix: String, view: View): List<MenuNode> {
        val nodes = entries.flatMapIndexed { index, entry ->
            shownOf(entry = entry, position = Position(prefix = prefix, index = index), view = view)
        }
        return tidied(nodes)
    }

    private fun shownOf(entry: MenuEntry, position: Position, view: View): List<MenuNode> = when (entry) {
        is MenuEntry.Item -> listOfNotNull(itemOf(item = entry, id = position.id, view = view))
        is MenuEntry.Group -> groupOf(group = entry, position = position, view = view)
        is MenuEntry.Separator -> listOf(MenuNode.Separator(position.id))
        is MenuEntry.Action -> listOfNotNull(actionOf(action = entry, id = position.id, view = view))
        is MenuEntry.Command -> listOfNotNull(commandOf(command = entry, id = position.id, view = view))
        is MenuEntry.Section -> sectionOf(section = entry, position = position, view = view)
        is MenuEntry.Live<*> -> emptyList()
    }

    private fun itemOf(item: MenuEntry.Item, id: String, view: View): MenuNode.Item? {
        val target = targetOf(item)
        val destination = target?.destination ?: item.destination
        val isPermitted = destination?.isPermittedFor(view.principal) ?: true
        val isAllowed = view.hold == null || (destination != null && view.hold.allows(destination))
        val top = view.top
        val isShown = top != null && destination != null && top.destination === destination
        val isActive = isShown && (!item.isExact || top.route == target?.route)
        val node = MenuNode.Item(
            id = id,
            label = item.label ?: target?.let(::titleOf) ?: Message.of(destination?.id.orEmpty()),
            icon = item.icon,
            badge = badgeOf(item = item, destination = destination),
            shortcut = shortcuts(item),
            isActive = isActive,
            isEnabled = isReachable(item = item, target = target),
            route = target?.route,
            entry = item,
        )
        return node.takeIf { isPermitted && isAllowed }
    }

    private fun isReachable(item: MenuEntry.Item, target: Target?): Boolean {
        val destination = target?.destination ?: return false
        val state = values.stateOf(item)
        return state.isEnabled && environment.destinations.isKnown(destination)
    }

    private fun badgeOf(item: MenuEntry.Item, destination: Destination<*, *>?): Badge? {
        val badge = isolated { item.badge?.value }
        badge.onFailure { cause -> contained(call = ForeignCall.Badge, destination = destination, cause = cause) }
        return badge.getOrNull()
    }

    private fun titleOf(target: Target): Message? {
        val titled = target.titled()
        titled.onFailure { cause ->
            contained(call = ForeignCall.Title, destination = target.destination, cause = cause)
        }
        return titled.getOrNull()
    }

    private fun contained(call: ForeignCall, destination: Destination<*, *>?, cause: Throwable) {
        environment.observer.contained(call = call, destination = destination, cause = cause)
    }

    private fun groupOf(group: MenuEntry.Group, position: Position, view: View): List<MenuNode> {
        val children = nodesOf(entries = group.entries, prefix = position.insideOf(group.id), view = view)
        val count = children.count { child -> child !is MenuNode.Separator }
        if (count < group.minimum) return children
        val isActive = children.any(::isActive)
        val node = MenuNode.Group(
            id = position.of(group),
            label = group.label,
            icon = group.icon,
            children = children,
            isActive = isActive,
            isInitiallyOpen = group.isInitiallyOpen,
        )
        return listOf(node)
    }

    private fun actionOf(action: MenuEntry.Action, id: String, view: View): MenuNode.Action? {
        val isPermitted = action.roles.isEmpty() || view.principal?.hasAllRoles(action.roles) == true
        val isAllowed = view.hold?.allowsAction(action.id) ?: true
        val state = values.stateOf(action)
        val node = MenuNode.Action(
            id = id,
            name = action.id,
            label = action.label,
            icon = action.icon,
            shortcut = shortcuts(action),
            isEnabled = state.isEnabled,
            mark = action.status.mark,
            isOn = state.isOn,
            entry = action,
        )
        return node.takeIf { isPermitted && isAllowed }
    }

    private fun commandOf(command: MenuEntry.Command, id: String, view: View): MenuNode.Command? {
        val action = command.action
        val isPermitted = action.roles.isEmpty() || view.principal?.hasAllRoles(action.roles) == true
        val isAllowed = view.hold?.allowsAction(action.id) ?: true
        val node = MenuNode.Command(
            id = id,
            action = action,
            label = command.label,
            icon = command.icon,
            mark = command.status.mark,
            isOn = values.stateOf(command).isOn,
        )
        return node.takeIf { isPermitted && isAllowed }
    }

    private fun sectionOf(section: MenuEntry.Section, position: Position, view: View): List<MenuNode> {
        val children = nodesOf(entries = section.entries, prefix = position.insideOf(section.id), view = view)
        if (children.isEmpty()) return emptyList()
        val before = MenuNode.Separator("${position.id}<")
        val after = MenuNode.Separator("${position.id}>")
        return listOf(before) + children + after
    }

    private fun isActive(node: MenuNode): Boolean = when (node) {
        is MenuNode.Item -> node.isActive
        is MenuNode.Group -> node.isActive
        is MenuNode.Separator, is MenuNode.Action, is MenuNode.Command -> false
    }

    private class Position(private val prefix: String, index: Int) {
        val id: String = "$prefix$index"

        fun of(group: MenuEntry.Group): String = group.id?.let { name -> "$prefix$name" } ?: id

        fun insideOf(name: String?): String {
            if (name == null) return "$id."
            return "$prefix$name/"
        }
    }

    private class View(val principal: Principal?, val top: Entry?, val hold: PageHold?)

    private companion object {
        val OPTIONS: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)
    }
}
