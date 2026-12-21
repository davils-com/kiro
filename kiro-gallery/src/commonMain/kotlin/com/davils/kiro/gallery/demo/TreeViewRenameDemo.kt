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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.rememberTreeState
import com.davils.kiro.ui.data.treeview.TreeSelectionMode
import com.davils.kiro.ui.data.treeview.TreeView
import com.davils.kiro.ui.data.treeview.TreeViewOptions

private const val HEADER: String = "header"
private const val LOGO: String = "logo"
private const val TITLE: String = "title"
private const val HERO: String = "hero"
private const val FOOTER: String = "footer"

@Composable
internal fun TreeViewRenameDemo() {
    var names by remember {
        mutableStateOf(
            mapOf(
                HEADER to "Header",
                LOGO to "Logo",
                TITLE to "Title",
                HERO to "Hero image",
                FOOTER to "Footer",
            ),
        )
    }
    val state = rememberTreeState(expanded = setOf(HEADER))
    val layers = listOf(
        TreeNode(
            id = HEADER,
            label = names.getValue(HEADER),
            children = listOf(LOGO, TITLE).map { id -> TreeNode(id = id, label = names.getValue(id)) },
        ),
        TreeNode(id = HERO, label = names.getValue(HERO)),
        TreeNode(id = FOOTER, label = names.getValue(FOOTER)),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TreeView(
            nodes = layers,
            state = state,
            modifier = Modifier.width(260.dp),
            options = TreeViewOptions(selection = TreeSelectionMode.Multiple),
            onRename = { node, label -> names = names + (node.id to label) },
        )
        Text(
            text = "Select layers with a click or the space bar, rename one with F2.",
            color = Theme.current.colors.content.subtle,
        )
    }
}
