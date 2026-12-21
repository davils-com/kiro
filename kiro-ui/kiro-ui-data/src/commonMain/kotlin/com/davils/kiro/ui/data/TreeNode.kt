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

package com.davils.kiro.ui.data

import androidx.compose.runtime.Immutable

/**
 * A node of a tree, such as a folder or a file of a file tree or an entry of a tree view.
 *
 * A node is a branch when it has children or says that it has some that are not loaded yet; a tree shows a branch
 * with no children that is open as loading, until the caller hands in its children.
 *
 * @property id the identifier of the node, unique in the whole tree.
 * @property label the text that names the node.
 * @property children the children of the node, in their order.
 * @property isBranch whether the node can be opened, by default whether it has children.
 * @property isDisabled whether the node can be neither reached by the keys nor chosen.
 * @since 1.0.0
 */
@Immutable
public class TreeNode(
    public val id: String,
    public val label: String,
    public val children: List<TreeNode> = emptyList(),
    public val isBranch: Boolean = children.isNotEmpty(),
    public val isDisabled: Boolean = false,
) {
    /**
     * Returns a copy of this [TreeNode] with the given values replaced and every other value kept.
     *
     * @param id the new value of [id].
     * @param label the new value of [label].
     * @param children the new value of [children].
     * @param isBranch the new value of [isBranch].
     * @param isDisabled the new value of [isDisabled].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        label: String = this.label,
        children: List<TreeNode> = this.children,
        isBranch: Boolean = this.isBranch,
        isDisabled: Boolean = this.isDisabled,
    ): TreeNode = TreeNode(id = id, label = label, children = children, isBranch = isBranch, isDisabled = isDisabled)

    override fun equals(other: Any?): Boolean = other is TreeNode && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "TreeNode(id=$id, label=$label, children=$children, isBranch=$isBranch, isDisabled=$isDisabled)"

    private fun values(): List<Any> = listOf(id, label, children, isBranch, isDisabled)
}
