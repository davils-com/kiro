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

package com.davils.kiro.application.core.navigation.menu.internal

import com.davils.kiro.application.core.navigation.guard.NavigationKind
import com.davils.kiro.application.core.navigation.menu.Menu
import com.davils.kiro.application.core.navigation.menu.MenuKey
import com.davils.kiro.application.core.navigation.menu.MenuNode
import com.davils.kiro.application.core.navigation.menu.MenuTree
import com.davils.kiro.application.core.navigation.stack.Entry
import com.davils.kiro.application.core.navigation.stack.Launch
import com.davils.kiro.application.core.navigation.stack.NavigationOptions
import com.davils.kiro.application.core.navigation.stack.NavigationResult
import com.davils.kiro.application.core.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.core.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.core.navigation.stack.internal.Target
import com.davils.kiro.application.core.navigation.stack.internal.isPermittedFor
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

internal class MenuTreeImpl(
    override val key: MenuKey,
    menus: List<Menu>,
    private val pages: PageRouterImpl,
    private val environment: RouterEnvironment,
) : MenuTree {
    private val entries: List<MenuEntry> = menus.flatMap { menu -> menu.entries }
    private val items: List<MenuEntry.Item> = Menu.flattened(entries).filterIsInstance<MenuEntry.Item>()
    private val targets: Map<MenuEntry.Item, Target?> = items.associateWith(::targetOf)
    private val current: MutableStateFlow<List<MenuNode>> = MutableStateFlow(emptyList())

    override val nodes: StateFlow<List<MenuNode>> = current.asStateFlow()

    fun start() {
        current.value = snapshot()
        val badges: List<Flow<Any?>> = items.mapNotNull { item -> item.badge }
        val triggers: List<Flow<Any?>> = listOf(pages.stack, environment.principal) + badges
        val contained = triggers.map { trigger -> trigger.catch { _ -> emit(Unit) } }
        environment.scope.launch { contained.merge().collect { _ -> current.value = snapshot() } }
    }

    override suspend fun select(item: MenuNode.Item): NavigationResult {
        val target = targets[item.entry] ?: return NavigationResult.NotFound
        val options = NavigationOptions(launch = Launch.SingleTop)
        return pages.navigateTo(target = target, options = options, kind = NavigationKind.Navigate)
    }

    override suspend fun run(action: MenuNode.Action): Boolean {
        val entry = action.entry
        val principal = environment.principal.value
        val isOwn = Menu.flattened(entries).any { found -> found === entry }
        val isPermitted = entry.roles.isEmpty() || principal?.hasAllRoles(entry.roles) == true
        return isOwn && isPermitted && attempted { entry.onSelect(pages) }.isSuccess
    }

    override fun toString(): String = "MenuTree(${key.id}, entries=${entries.size})"

    private fun targetOf(item: MenuEntry.Item): Target? {
        val route = item.route ?: return null
        return item.destination?.targetOf(route) ?: environment.destinations.targetOf(route)
    }

    private fun snapshot(): List<MenuNode> {
        val view = View(principal = environment.principal.value, top = pages.stack.value.page)
        return nodesOf(entries = entries, prefix = "", view = view)
    }

    private fun nodesOf(entries: List<MenuEntry>, prefix: String, view: View): List<MenuNode> {
        val nodes = entries.mapIndexedNotNull { index, entry ->
            nodeOf(entry = entry, id = "$prefix$index", view = view)
        }
        return tidied(nodes)
    }

    private fun nodeOf(entry: MenuEntry, id: String, view: View): MenuNode? = when (entry) {
        is MenuEntry.Item -> itemOf(item = entry, id = id, view = view)
        is MenuEntry.Group -> groupOf(group = entry, id = id, view = view)
        is MenuEntry.Separator -> MenuNode.Separator(id)
        is MenuEntry.Action -> actionOf(action = entry, id = id, principal = view.principal)
    }

    private fun itemOf(item: MenuEntry.Item, id: String, view: View): MenuNode.Item? {
        val target = targets[item]
        val destination = target?.destination ?: item.destination
        val isVisible = destination?.isPermittedFor(view.principal) ?: true
        val isKnown = destination != null && environment.destinations.isKnown(destination)
        val top = view.top
        val isShown = top != null && destination != null && top.destination === destination
        val isActive = isShown && (!item.isExact || top.route == target?.route)
        val title = target?.let { found -> isolated { found.titleOf() }.getOrNull() }
        val node = MenuNode.Item(
            id = id,
            label = item.label ?: title ?: destination?.id.orEmpty(),
            icon = item.icon,
            badge = isolated { item.badge?.value }.getOrNull(),
            shortcut = item.shortcut,
            isActive = isActive,
            isEnabled = target != null && isKnown,
            entry = item,
        )
        return node.takeIf { isVisible }
    }

    private fun groupOf(group: MenuEntry.Group, id: String, view: View): MenuNode.Group? {
        val children = nodesOf(entries = group.entries, prefix = "$id.", view = view)
        val isActive = children.any(::isActive)
        val node = MenuNode.Group(
            id = id,
            label = group.label,
            icon = group.icon,
            children = children,
            isActive = isActive,
        )
        return node.takeIf { children.isNotEmpty() }
    }

    private fun actionOf(action: MenuEntry.Action, id: String, principal: Principal?): MenuNode.Action? {
        val isPermitted = action.roles.isEmpty() || principal?.hasAllRoles(action.roles) == true
        val node = MenuNode.Action(
            id = id,
            name = action.id,
            label = action.label,
            icon = action.icon,
            shortcut = action.shortcut,
            entry = action,
        )
        return node.takeIf { isPermitted }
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

    private class View(val principal: Principal?, val top: Entry?)
}
