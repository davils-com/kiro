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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.menu.trailTo
import com.davils.kiro.application.addon.navigation.widget.internal.MenuEntries
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.ui.components.breadcrumb.Breadcrumb
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbItem
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbLink
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbPage
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbSeparator
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbStyle
import com.davils.kiro.ui.components.breadcrumb.breadcrumbStyle
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text

/**
 * Shows where the active item of the live [menu] stands: the groups above it from the outside to the inside and the
 * item itself as the current page. For the way through the pages that were opened use [HistoryBreadcrumb].
 *
 * A group opens a menu of its entries, so that the pages next to the current one are one step away; choosing one
 * navigates through `MenuTree.select`. Nothing is shown while no item of the menu is active.
 *
 * @param menu the menu.
 * @param modifier the modifier of the breadcrumb.
 * @param root the name of the whole menu, shown as the first step, or `null` to start with the first group.
 * @param isBranching whether the root and the groups open a menu of their entries; otherwise they are plain text.
 * @param icons turns the icon keys of the entries into graphics.
 * @param style the look of the breadcrumb.
 * @since 1.0.0
 */
@Composable
public fun MenuBreadcrumb(
    menu: MenuTree,
    modifier: Modifier = Modifier,
    root: String? = null,
    isBranching: Boolean = true,
    icons: IconResolver = IconResolver.Lucide,
    style: BreadcrumbStyle = breadcrumbStyle(),
) {
    val nodes by menu.nodes.collectAsState()
    val trail = nodes.trailTo { item -> item.isActive }
    if (trail.isEmpty()) return
    val entries = MenuEntries(
        menu = menu,
        scope = rememberCoroutineScope(),
        icons = icons,
        formats = LocalFormats.current,
        shortcut = { _ -> null },
        isCovered = false,
        runner = rememberShortcutRunner(isFollowing = true),
    )
    Breadcrumb(modifier = modifier, style = style) {
        root?.let { name ->
            Branch(label = name, nodes = nodes.takeIf { isBranching }.orEmpty(), entries = entries, style = style)
            BreadcrumbSeparator(style = style)
        }
        trail.filterIsInstance<MenuNode.Group>().forEach { group ->
            key(group.id) {
                val children = group.children.takeIf { isBranching }.orEmpty()
                Branch(label = group.label.text(), nodes = children, entries = entries, style = style)
                BreadcrumbSeparator(style = style)
            }
        }
        trail.filterIsInstance<MenuNode.Item>().forEach { page ->
            BreadcrumbItem(style = style) { BreadcrumbPage(text = page.label.text(), style = style) }
        }
    }
}

@Composable
private fun Branch(label: String, nodes: List<MenuNode>, entries: MenuEntries, style: BreadcrumbStyle) {
    if (nodes.isEmpty()) {
        BreadcrumbItem(style = style) { Text(label) }
        return
    }
    var isOpen by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { open -> isOpen = open },
        trigger = {
            BreadcrumbItem(style = style) {
                BreadcrumbLink(text = label, onClick = { isOpen = !isOpen }, style = style)
            }
        },
    ) { nodes.forEach { node -> entries.add(scope = this, node = node) } }
}
