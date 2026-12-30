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
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

internal class MenuTreeImpl(
    override val key: MenuKey,
    private val menus: StateFlow<List<Menu>>,
    private val pages: TargetRouter,
    private val environment: RouterEnvironment,
    private val runs: MenuRuns,
    private val shortcuts: (MenuEntry) -> ShortcutAction?,
) : MenuTree {
    private val current: MutableStateFlow<List<MenuNode>> = MutableStateFlow(emptyList())

    override val nodes: StateFlow<List<MenuNode>> = current.asStateFlow()

    fun start() {
        refresh()
        environment.scope.launch {
            menus.collectLatest { found ->
                refresh()
                val badges: List<Flow<Any?>> = itemsOf(entriesOf(found)).mapNotNull { item -> item.badge }
                val triggers: List<Flow<Any?>> = listOf(pages.stack, pages.hold, environment.principal) + badges
                val contained = triggers.map { trigger ->
                    trigger.catch { cause ->
                        contained(call = ForeignCall.Badge, destination = null, cause = cause)
                        emit(Unit)
                    }
                }
                contained.merge().collect { _ -> refresh() }
            }
        }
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
        val isOwn = Menu.flattened(entriesOf(menus.value)).any { found -> found === entry }
        val isPermitted = entry.roles.isEmpty() || principal?.hasAllRoles(entry.roles) == true
        if (!isOwn || !isPermitted || isHeld) return false
        return runs.run(tree = this, entry = entry) { selected(entry) }
    }

    override fun toString(): String = "MenuTree(${key.id}, entries=${entriesOf(menus.value).size})"

    private fun ownTargetOf(item: MenuNode.Item): Target? {
        val isOwn = itemsOf(entriesOf(menus.value)).any { found -> found === item.entry }
        return targetOf(item.entry)?.takeIf { isOwn }
    }

    private suspend fun selected(entry: MenuEntry.Action): Boolean {
        val result = attempted { entry.onSelect(pages) }
        result.onFailure { cause -> contained(call = ForeignCall.MenuAction, destination = null, cause = cause) }
        return result.isSuccess
    }

    private fun refresh() {
        val view = View(
            principal = environment.principal.value,
            top = pages.stack.value.page,
            hold = pages.holding.current,
        )
        current.value = nodesOf(entries = entriesOf(menus.value), prefix = "", view = view)
    }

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
    }

    private fun itemOf(item: MenuEntry.Item, id: String, view: View): MenuNode.Item? {
        val target = targetOf(item)
        val destination = target?.destination ?: item.destination
        val isPermitted = destination?.isPermittedFor(view.principal) ?: true
        val isAllowed = view.hold == null || (destination != null && view.hold.allows(destination))
        val isKnown = destination != null && environment.destinations.isKnown(destination)
        val top = view.top
        val isShown = top != null && destination != null && top.destination === destination
        val isActive = isShown && (!item.isExact || top.route == target?.route)
        val badge = isolated { item.badge?.value }
        badge.onFailure { cause -> contained(call = ForeignCall.Badge, destination = destination, cause = cause) }
        val node = MenuNode.Item(
            id = id,
            label = item.label ?: target?.let(::titleOf) ?: Message.of(destination?.id.orEmpty()),
            icon = item.icon,
            badge = badge.getOrNull(),
            shortcut = shortcuts(item),
            isActive = isActive,
            isEnabled = target != null && isKnown,
            route = target?.route,
            entry = item,
        )
        return node.takeIf { isPermitted && isAllowed }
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
        val children = nodesOf(entries = group.entries, prefix = position.insideOf(group), view = view)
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
        val node = MenuNode.Action(
            id = id,
            name = action.id,
            label = action.label,
            icon = action.icon,
            shortcut = shortcuts(action),
            entry = action,
        )
        return node.takeIf { isPermitted && isAllowed }
    }

    private fun isActive(node: MenuNode): Boolean = when (node) {
        is MenuNode.Item -> node.isActive
        is MenuNode.Group -> node.isActive
        is MenuNode.Separator, is MenuNode.Action -> false
    }

    private fun tidied(nodes: List<MenuNode>): List<MenuNode> {
        val kept = nodes.filterIndexed { index, node ->
            val previous = nodes.getOrNull(index - 1)
            val isAfterEntry = previous != null && previous !is MenuNode.Separator
            node !is MenuNode.Separator || isAfterEntry
        }
        return kept.dropLastWhile { node -> node is MenuNode.Separator }
    }

    private class Position(private val prefix: String, index: Int) {
        val id: String = "$prefix$index"

        fun of(group: MenuEntry.Group): String = group.id?.let { name -> "$prefix$name" } ?: id

        fun insideOf(group: MenuEntry.Group): String {
            val name = group.id ?: return "$id."
            return "$prefix$name/"
        }
    }

    private class View(val principal: Principal?, val top: Entry?, val hold: PageHold?)

    private companion object {
        val OPTIONS: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)
    }
}
