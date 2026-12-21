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
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.filetree.FileStatus
import com.davils.kiro.ui.data.filetree.FileTree
import com.davils.kiro.ui.data.rememberTreeState

private const val SOURCES: String = "src"
private const val COMPONENTS: String = "src/components"
private const val README: String = "README.md"
private const val THEME: String = "src/Theme.kt"

private val project: List<TreeNode> = listOf(
    TreeNode(
        id = SOURCES,
        label = "src",
        children = listOf(
            TreeNode(
                id = COMPONENTS,
                label = "components",
                children = listOf(
                    TreeNode(id = "src/components/Button.kt", label = "Button.kt"),
                    TreeNode(id = "src/components/Dialog.kt", label = "Dialog.kt"),
                    TreeNode(id = "src/components/Tooltip.kt", label = "Tooltip.kt"),
                ),
            ),
            TreeNode(id = THEME, label = "Theme.kt"),
            TreeNode(id = "src/Main.kt", label = "Main.kt"),
        ),
    ),
    TreeNode(id = "build.gradle.kts", label = "build.gradle.kts"),
    TreeNode(id = README, label = README),
)

private val changes: Map<String, FileStatus> = mapOf(
    "src/components/Dialog.kt" to FileStatus.Modified,
    "src/components/Tooltip.kt" to FileStatus.Added,
    THEME to FileStatus.Modified,
    README to FileStatus.Deleted,
)

@Composable
internal fun FileTreeDemo() {
    val state = rememberTreeState(expanded = setOf(SOURCES, COMPONENTS), selected = setOf(THEME))
    FileTree(nodes = project, state = state, modifier = Modifier.width(280.dp), statuses = changes)
}
