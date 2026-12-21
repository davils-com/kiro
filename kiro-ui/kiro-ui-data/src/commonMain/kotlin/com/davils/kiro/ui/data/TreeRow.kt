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

internal class TreeRow(
    val index: Int,
    val node: TreeNode,
    val depth: Int,
    val parent: String?,
    val isExpanded: Boolean,
    val position: Int,
    val count: Int,
) {
    val id: String get() = node.id

    val isLoading: Boolean get() = isExpanded && node.isBranch && node.children.isEmpty()
}
