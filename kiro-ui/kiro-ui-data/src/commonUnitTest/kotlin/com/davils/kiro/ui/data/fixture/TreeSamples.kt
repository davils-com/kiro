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

package com.davils.kiro.ui.data.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.filetree.FileStatusMark
import com.davils.kiro.ui.data.filetree.FileTreeStyles
import com.davils.kiro.ui.data.treeview.TreeCheckStrategy
import com.davils.kiro.ui.data.treeview.TreeViewOptions
import com.davils.kiro.ui.data.treeview.TreeViewStyles

internal fun treeSamples(): List<ValueSample> {
    val theme = Theme.light()
    val fileTree = FileTreeStyles.Default.resolve(theme)
    val treeView = TreeViewStyles.Default.resolve(theme)
    val mark = FileStatusMark(letter = "A", label = "Added", color = Color.Green)
    val node = TreeNode(id = "src", label = "src", children = listOf(TreeNode(id = "main", label = "Main.kt")))
    val options = TreeViewOptions()
    return listOf(
        ValueSample(name = "TreeNode", value = node, copy = node.copy(), changed = node.copy(isDisabled = true)),
        ValueSample(
            name = "FileTreeStyle",
            value = fileTree,
            copy = fileTree.copy(),
            changed = fileTree.copy(marks = emptyMap()),
        ),
        ValueSample(name = "FileStatusMark", value = mark, copy = mark.copy(), changed = mark.copy(letter = "N")),
        ValueSample(
            name = "TreeViewStyle",
            value = treeView,
            copy = treeView.copy(),
            changed = treeView.copy(renameLabel = "Name"),
        ),
        ValueSample(
            name = "TreeViewOptions",
            value = options,
            copy = options.copy(),
            changed = options.copy(checks = TreeCheckStrategy.Cascade),
        ),
    )
}
