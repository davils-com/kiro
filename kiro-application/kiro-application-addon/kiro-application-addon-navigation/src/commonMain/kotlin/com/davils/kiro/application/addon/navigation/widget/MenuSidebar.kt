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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.internal.MenuBlock
import com.davils.kiro.application.addon.navigation.widget.internal.TreeLooks
import com.davils.kiro.application.addon.navigation.widget.internal.TreeView
import com.davils.kiro.application.addon.navigation.widget.internal.activeIdOf
import com.davils.kiro.application.addon.navigation.widget.internal.blocksOf
import com.davils.kiro.application.addon.navigation.widget.internal.filteredOf
import com.davils.kiro.application.addon.navigation.widget.internal.groupIdsOf
import com.davils.kiro.application.addon.navigation.widget.internal.isBeside
import com.davils.kiro.application.addon.navigation.widget.internal.openIdsOf
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarFooter
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarGroupContent
import com.davils.kiro.ui.components.sidebar.SidebarGroupLabel
import com.davils.kiro.ui.components.sidebar.SidebarHeader
import com.davils.kiro.ui.components.sidebar.SidebarSeparator
import com.davils.kiro.ui.components.sidebar.tree.SidebarTree
import com.davils.kiro.ui.components.sidebar.tree.SidebarTreeState
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text

/**
 * Shows the live [menu] in a `Sidebar`. With [MenuSidebarGroups.Labelled] the items and actions at its top stand in a
 * tree of their own, each group of the top is a labelled group with a tree of its children, and separators of the
 * top are lines between them. With [MenuSidebarGroups.Collapsible] the whole menu is one tree in which every group is
 * a branch that expands and collapses. Nested groups are always branches. The active item of the window is selected,
 * its groups expand to show it, each item shows its badge and each branch the text of [groupBadge].
 *
 * A branch is shown at first as [MenuNode.Group.isInitiallyOpen] says; without it, the branches of
 * [MenuSidebarGroups.Collapsible] are open and those of [MenuSidebarGroups.Labelled] closed. A group with an id keeps
 * its state while entries before it come and go.
 *
 * A [filter] narrows the menu while it is set: a node for which it returns `true` is shown, a group with all its
 * children; a group for which it returns `false` shows only its children that pass, and is left out when none does;
 * a separator stays only between nodes that are shown. While a filter is set, every branch that shows a node expands,
 * and [empty] takes the place of the menu when nothing is left.
 *
 * Selecting an item navigates through `MenuTree.select` and an action runs through `MenuTree.run`; when the router
 * refuses, the selection returns to the active item. With Control held, or Command on Apple platforms, an item opens
 * through `MenuTree.selectBeside`, which a window with a workspace shows beside its other tabs. A disabled item is
 * drawn with the disabled opacity of [MenuSidebarStyle.sidebar] and does nothing. A separator inside a group, at any
 * depth, is a line of its tree.
 *
 * @param menu the menu.
 * @param modifier the modifier of the sidebar.
 * @param collapsible how the sidebar collapses.
 * @param isResizable whether the inner edge of the sidebar changes its width.
 * @param groups how the groups at the top of the menu are shown.
 * @param filter which nodes to show, or `null` to show the whole menu.
 * @param icons turns the icon keys of the nodes into graphics.
 * @param badge the text of a badge.
 * @param groupBadge the text at the end of a branch from the group and the count of the items and actions it shows,
 *   or `null` for none, which is the default.
 * @param style the look of the sidebar.
 * @param header the content above the menu, or `null` for none.
 * @param empty the content in place of the menu when nothing is shown, or `null` for none.
 * @param footer the content below the menu, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun MenuSidebar(
    menu: MenuTree,
    modifier: Modifier = Modifier,
    collapsible: SidebarCollapsible = SidebarCollapsible.Offcanvas,
    isResizable: Boolean = false,
    groups: MenuSidebarGroups = MenuSidebarGroups.Labelled,
    filter: ((node: MenuNode) -> Boolean)? = null,
    icons: IconResolver = IconResolver.Lucide,
    badge: (badge: Badge) -> String = ::badgeText,
    groupBadge: (group: MenuNode.Group, count: Int) -> String? = { _, _ -> null },
    style: MenuSidebarStyle = menuSidebarStyle(),
    header: (@Composable ColumnScope.() -> Unit)? = null,
    empty: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val sidebar = style.sidebar
    val info = LocalWindowInfo.current
    val looks = TreeLooks(
        menu = menu,
        scope = scope,
        icons = icons,
        formats = LocalFormats.current,
        badge = badge,
        groupBadge = groupBadge,
        isBeside = { info.keyboardModifiers.isBeside() },
        runner = rememberShortcutRunner(isFollowing = true),
        style = sidebar,
    )
    val shown = filter?.let { found -> filteredOf(nodes = nodes, filter = found) } ?: nodes
    val active = activeIdOf(nodes)
    Sidebar(modifier = modifier, collapsible = collapsible, isResizable = isResizable, style = sidebar) {
        header?.let { content -> SidebarHeader(style = sidebar, content = content) }
        SidebarContent {
            val fill = empty?.takeIf { shown.isEmpty() }
            val view = TreeView(active = active, looks = looks, isFiltered = filter != null)
            when (groups) {
                MenuSidebarGroups.Labelled -> {
                    fill?.let { content -> SidebarGroup(style = sidebar, content = content) }
                    blocksOf(shown).forEach { block -> key(block.key) { Block(block = block, view = view) } }
                }

                MenuSidebarGroups.Collapsible -> {
                    val state = rememberBranches(menu = menu, nodes = shown, view = view)
                    SidebarGroup(style = sidebar) {
                        fill?.invoke(this)
                        Tree(nodes = shown, state = state, looks = looks)
                    }
                }
            }
        }
        footer?.let { content -> SidebarFooter(style = sidebar, content = content) }
    }
}

@Composable
private fun Block(block: MenuBlock, view: TreeView) {
    val style = view.looks.style
    when (block) {
        is MenuBlock.Separator -> {
            SidebarSeparator(style = style)
        }

        is MenuBlock.Loose -> {
            SidebarGroup(style = style) {
                SidebarGroupContent(style = style) { Tree(nodes = block.nodes, view = view) }
            }
        }

        is MenuBlock.Group -> {
            SidebarGroup(style = style) {
                SidebarGroupLabel(text = block.group.label.text(), style = style)
                SidebarGroupContent(style = style) { Tree(nodes = block.group.children, view = view) }
            }
        }
    }
}

@Composable
private fun rememberBranches(menu: MenuTree, nodes: List<MenuNode>, view: TreeView): SidebarTreeState<String> {
    val state = remember(menu) {
        SidebarTreeState(selected = view.active, expanded = openIdsOf(nodes = nodes, isOpen = true))
    }
    Follow(nodes = nodes, state = state, view = view, isOpen = true)
    return state
}

@Composable
private fun Tree(nodes: List<MenuNode>, view: TreeView) {
    val state = remember {
        SidebarTreeState(selected = view.active, expanded = openIdsOf(nodes = nodes, isOpen = false))
    }
    Follow(nodes = nodes, state = state, view = view, isOpen = false)
    Tree(nodes = nodes, state = state, looks = view.looks)
}

@Composable
private fun Follow(nodes: List<MenuNode>, state: SidebarTreeState<String>, view: TreeView, isOpen: Boolean) {
    val groups = groupIdsOf(nodes)
    val known = remember(state) { groups.toMutableSet() }
    val initial = openIdsOf(nodes = nodes, isOpen = isOpen)
    val opened = groups.takeIf { view.isFiltered }.orEmpty()
    LaunchedEffect(state, view.active) { view.active?.let(state::select) ?: state.clearSelection() }
    LaunchedEffect(state, groups) {
        val arrived = initial - known
        arrived.forEach(state::expand)
        known += groups
    }
    LaunchedEffect(state, opened) { opened.forEach(state::expand) }
}

@Composable
private fun Tree(nodes: List<MenuNode>, state: SidebarTreeState<String>, looks: TreeLooks) {
    SidebarTree(state = state, isSelectedOnClick = false, style = looks.style) {
        with(looks) { nodes.forEach { node -> add(node) } }
    }
}
