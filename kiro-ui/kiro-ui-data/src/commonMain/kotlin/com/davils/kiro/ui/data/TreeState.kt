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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * The state of a file tree or a tree view: which branches are open, which nodes are chosen and which are checked, each
 * as the identifiers of the nodes.
 *
 * A tree changes it as the user works with it; the caller reads it, or sets it to open, choose or check nodes itself.
 * A caller that loads the children of a branch only when it opens watches [expanded].
 *
 * @param expanded the identifiers of the open branches at the start.
 * @param selected the identifiers of the chosen nodes at the start.
 * @param checked the identifiers of the checked nodes at the start.
 * @since 1.0.0
 */
@Stable
public class TreeState(
    expanded: Set<String> = emptySet(),
    selected: Set<String> = emptySet(),
    checked: Set<String> = emptySet(),
) {
    /**
     * The identifiers of the open branches.
     *
     * @since 1.0.0
     */
    public var expanded: Set<String> by mutableStateOf(expanded)

    /**
     * The identifiers of the chosen nodes; a file tree chooses one at most.
     *
     * @since 1.0.0
     */
    public var selected: Set<String> by mutableStateOf(selected)

    /**
     * The identifiers of the checked nodes of a tree view with check boxes. Those that the tree does not have, such as
     * nodes that are not loaded yet, stay in the set.
     *
     * @since 1.0.0
     */
    public var checked: Set<String> by mutableStateOf(checked)

    /**
     * Opens the branch with the given identifier if it is closed, and closes it if it is open.
     *
     * @param id the identifier of the branch.
     * @since 1.0.0
     */
    public fun toggle(id: String) {
        expanded = toggled(names = expanded, name = id)
    }

    override fun toString(): String =
        "TreeState(expanded=${expanded.size}, selected=${selected.size}, checked=${checked.size})"
}

/**
 * Remembers a [TreeState] across recompositions.
 *
 * @param expanded the identifiers of the open branches at the start.
 * @param selected the identifiers of the chosen nodes at the start.
 * @param checked the identifiers of the checked nodes at the start.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberTreeState(
    expanded: Set<String> = emptySet(),
    selected: Set<String> = emptySet(),
    checked: Set<String> = emptySet(),
): TreeState = remember { TreeState(expanded = expanded, selected = selected, checked = checked) }

internal fun toggled(names: Set<String>, name: String): Set<String> {
    if (name in names) return names - name
    return names + name
}
