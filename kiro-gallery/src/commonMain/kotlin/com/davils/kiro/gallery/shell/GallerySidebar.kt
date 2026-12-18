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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.navigation.activeIdOf
import com.davils.kiro.gallery.navigation.matchesOf
import com.davils.kiro.gallery.navigation.trimmed
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarBrand
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarFooter
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarHeader
import com.davils.kiro.ui.components.sidebar.SidebarInput
import com.davils.kiro.ui.components.sidebar.tree.SidebarTree
import com.davils.kiro.ui.components.sidebar.tree.SidebarTreeState
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Component
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlinx.coroutines.launch

@Composable
internal fun GallerySidebar(menu: MenuTree, pages: PageRouter, appearance: Appearance) {
    var query by remember { mutableStateOf("") }
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val matches = matchesOf(nodes = nodes, query = query)
    val active = activeIdOf(nodes)
    val tree = remember(menu) { SidebarTreeState(selected = active, expanded = groupIdsOf(nodes)) }
    val open = { item: MenuNode.Item ->
        val _ = scope.launch {
            pages.trimmed()
            val _ = menu.select(item)
        }
    }
    LaunchedEffect(query) { if (query.isNotBlank()) tree.expandAll() }
    LaunchedEffect(active) { active?.let(tree::select) }
    Sidebar {
        SidebarHeader {
            SidebarBrand(title = "Kiro UI", logo = Lucide.Component, subtitle = "${demos.size} components")
            SidebarInput(
                value = query,
                onValueChange = { typed -> query = typed },
                placeholder = "Search components...",
            )
        }
        SidebarContent {
            SidebarGroup {
                if (matches.isEmpty()) {
                    Text(
                        text = "No component matches \"$query\".",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        color = theme.colors.mutedForeground,
                    )
                }
                SidebarTree(state = tree) {
                    matches.forEach { (group, items) ->
                        sub(
                            value = group.id,
                            label = group.label,
                            icon = group.icon?.let(IconResolver.Lucide::resolve),
                            badge = "${items.size}",
                        ) {
                            items.forEach { node ->
                                item(value = node.id, label = node.label, enabled = node.isEnabled) { open(node) }
                            }
                        }
                    }
                }
            }
        }
        SidebarFooter { DarkSwitch(appearance) }
    }
}

@Composable
private fun DarkSwitch(appearance: Appearance) {
    Row(
        modifier = Modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Switch(checked = appearance.isDark, onCheckedChange = { dark -> appearance.isDark = dark })
        Label(text = "Dark")
    }
}

private fun groupIdsOf(nodes: List<MenuNode>): Set<String> {
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    return groups.map { group -> group.id }.toSet()
}
