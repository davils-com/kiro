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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.rememberTreeState
import com.davils.kiro.ui.data.treeview.TreeCheckStrategy
import com.davils.kiro.ui.data.treeview.TreeSelectionMode
import com.davils.kiro.ui.data.treeview.TreeView
import com.davils.kiro.ui.data.treeview.TreeViewOptions

private const val BILLING: String = "billing"
private const val PROJECTS: String = "projects"

private val permissions: List<TreeNode> = listOf(
    TreeNode(
        id = PROJECTS,
        label = "Projects",
        children = listOf(
            TreeNode(id = "projects.read", label = "View projects"),
            TreeNode(id = "projects.write", label = "Edit projects"),
            TreeNode(id = "projects.delete", label = "Delete projects"),
        ),
    ),
    TreeNode(
        id = BILLING,
        label = "Billing",
        children = listOf(
            TreeNode(id = "billing.invoices", label = "Download invoices"),
            TreeNode(id = "billing.plan", label = "Change the plan"),
        ),
    ),
)

@Composable
internal fun TreeViewChecksDemo() {
    val state = rememberTreeState(expanded = setOf(PROJECTS, BILLING), checked = setOf("projects.read"))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TreeView(
            nodes = permissions,
            state = state,
            modifier = Modifier.width(300.dp),
            options = TreeViewOptions(selection = TreeSelectionMode.None, checks = TreeCheckStrategy.Cascade),
        )
        Text(text = "Granted: ${state.checked.count { id -> "." in id }} of 5 permissions")
    }
}
