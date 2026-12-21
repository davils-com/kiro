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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.filetree.FileStatus
import com.davils.kiro.ui.data.filetree.FileTree
import com.davils.kiro.ui.data.rememberTreeState

private const val API: String = "api"
private const val WEB: String = "web"
private const val ORDERS: String = "api/orders.ts"
private const val USERS: String = "api/users.ts"
private const val APP: String = "web/App.tsx"
private const val PACKAGE: String = "package.json"

private val sizes: Map<String, String> = mapOf(
    ORDERS to "4.2 KB, changed 3 minutes ago",
    USERS to "2.8 KB, new in this branch",
    APP to "6.1 KB, renamed from Root.tsx",
    PACKAGE to "1.1 KB, unchanged",
)

private val repository: List<TreeNode> = listOf(
    TreeNode(
        id = API,
        label = "api",
        children = listOf(
            TreeNode(id = ORDERS, label = "orders.ts"),
            TreeNode(id = USERS, label = "users.ts"),
        ),
    ),
    TreeNode(id = WEB, label = WEB, children = listOf(TreeNode(id = APP, label = "App.tsx"))),
    TreeNode(id = PACKAGE, label = "package.json"),
)

@Composable
internal fun FileTreeEditorDemo() {
    val state = rememberTreeState(expanded = setOf(API, WEB))
    var open by remember { mutableStateOf<TreeNode?>(null) }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        FileTree(
            nodes = repository,
            state = state,
            modifier = Modifier.width(220.dp),
            statuses = mapOf(
                ORDERS to FileStatus.Modified,
                USERS to FileStatus.Untracked,
                APP to FileStatus.Renamed,
            ),
            onSelect = { node -> open = node },
        )
        Card(modifier = Modifier.width(300.dp)) {
            CardHeader {
                CardTitle(text = open?.label ?: "No file open")
                CardDescription(text = "Choose a file in the tree to see its details.")
            }
            CardContent {
                Column {
                    Text(text = open?.let { node -> sizes[node.id] } ?: "Nothing chosen yet.")
                }
            }
        }
    }
}
