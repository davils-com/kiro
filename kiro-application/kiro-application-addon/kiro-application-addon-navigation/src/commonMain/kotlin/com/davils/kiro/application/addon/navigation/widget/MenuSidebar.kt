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
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.internal.MenuBlock
import com.davils.kiro.application.addon.navigation.widget.internal.TreeLooks
import com.davils.kiro.application.addon.navigation.widget.internal.activeIdOf
import com.davils.kiro.application.addon.navigation.widget.internal.blocksOf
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

/**
 * Shows the live [menu] in a `Sidebar`: the items and actions at its top in a tree of their own, each group of the top
 * as a labelled group with a tree of its children, nested groups as branches of the tree and separators of the top
 * and of a top group as lines. The active item of the window is selected, its groups expand to show it, and each item
 * shows its badge.
 *
 * Selecting an item navigates through `MenuTree.select` and an action runs through `MenuTree.run`; when the router
 * refuses, the selection returns to the active item. A disabled item does nothing. A separator deeper than a top group
 * is left out, because a tree of the sidebar has no lines.
 *
 * @param menu the menu.
 * @param modifier the modifier of the sidebar.
 * @param collapsible how the sidebar collapses.
 * @param icons turns the icon keys of the nodes into graphics.
 * @param badge the text of a badge.
 * @param style the look of the sidebar.
 * @param header the content above the menu, or `null` for none.
 * @param footer the content below the menu, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun MenuSidebar(
    menu: MenuTree,
    modifier: Modifier = Modifier,
    collapsible: SidebarCollapsible = SidebarCollapsible.Offcanvas,
    icons: IconResolver = IconResolver.Lucide,
    badge: (badge: Badge) -> String = ::badgeText,
    style: MenuSidebarStyle = menuSidebarStyle(),
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val sidebar = style.sidebar
    val looks = TreeLooks(menu = menu, scope = scope, icons = icons, badge = badge, style = sidebar)
    val active = activeIdOf(nodes)
    Sidebar(modifier = modifier, collapsible = collapsible, style = sidebar) {
        header?.let { content -> SidebarHeader(style = sidebar, content = content) }
        SidebarContent {
            blocksOf(nodes).forEach { block -> key(block.key) { Block(block = block, active = active, looks = looks) } }
        }
        footer?.let { content -> SidebarFooter(style = sidebar, content = content) }
    }
}

@Composable
private fun Block(block: MenuBlock, active: String?, looks: TreeLooks) {
    when (block) {
        is MenuBlock.Separator -> {
            SidebarSeparator(style = looks.style)
        }

        is MenuBlock.Loose -> {
            SidebarGroup(style = looks.style) {
                SidebarGroupContent(style = looks.style) { Tree(nodes = block.nodes, active = active, looks = looks) }
            }
        }

        is MenuBlock.Group -> {
            SidebarGroup(style = looks.style) {
                SidebarGroupLabel(text = block.group.label, style = looks.style)
                SidebarGroupContent(style = looks.style) {
                    block.runs.forEachIndexed { index, run ->
                        if (index > 0) SidebarSeparator(style = looks.style)
                        Tree(nodes = run, active = active, looks = looks)
                    }
                }
            }
        }
    }
}

@Composable
private fun Tree(nodes: List<MenuNode>, active: String?, looks: TreeLooks) {
    val state = remember { SidebarTreeState(selected = active) }
    LaunchedEffect(active) { active?.let(state::select) }
    SidebarTree(state = state, style = looks.style) {
        with(looks) { nodes.forEach { node -> add(node = node, state = state) } }
    }
}
