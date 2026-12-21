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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.rememberTreeState
import com.davils.kiro.ui.data.treeview.TreeView
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.House
import com.davils.kiro.ui.icons.lucide.Lucide

private const val HOME: String = "home"
private const val GUIDES: String = "guides"

private val pages: List<TreeNode> = listOf(
    TreeNode(id = HOME, label = "Home"),
    TreeNode(
        id = GUIDES,
        label = "Guides",
        children = listOf(
            TreeNode(id = "guides/install", label = "Installation"),
            TreeNode(id = "guides/theme", label = "Theming"),
            TreeNode(id = "guides/forms", label = "Building forms"),
        ),
    ),
    TreeNode(
        id = "reference",
        label = "Reference",
        children = listOf(
            TreeNode(id = "reference/button", label = "Button"),
            TreeNode(id = "reference/dialog", label = "Dialog"),
        ),
    ),
    TreeNode(id = "changelog", label = "Changelog", isDisabled = true),
)

private val drafts: Map<String, Int> = mapOf(GUIDES to 2, "reference" to 1)

@Composable
internal fun TreeViewDemo() {
    val state = rememberTreeState(expanded = setOf(GUIDES), selected = setOf("guides/theme"))
    TreeView(
        nodes = pages,
        state = state,
        modifier = Modifier.width(280.dp),
        icon = { node, _ ->
            val icon = Lucide.House.takeIf { node.id == HOME } ?: Lucide.Folder.takeIf { node.isBranch }
            Icon(icon = icon ?: Lucide.FileText, contentDescription = null)
        },
        trailing = { node ->
            drafts[node.id]?.let { count -> Badge(variant = BadgeVariant.Secondary) { Text("$count drafts") } }
        },
    )
}
