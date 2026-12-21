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

package com.davils.kiro.ui.data.treeview

import androidx.compose.runtime.Immutable

/**
 * What the user can do with a [TreeView] besides opening and closing its branches.
 *
 * @property selection how many nodes can be chosen.
 * @property checks how the check boxes depend on each other; `null` shows none.
 * @since 1.0.0
 */
@Immutable
public class TreeViewOptions(
    public val selection: TreeSelectionMode = TreeSelectionMode.Single,
    public val checks: TreeCheckStrategy? = null,
) {
    /**
     * Returns a copy of these [TreeViewOptions] with the given values replaced and every other value kept.
     *
     * @param selection the new value of [selection].
     * @param checks the new value of [checks].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        selection: TreeSelectionMode = this.selection,
        checks: TreeCheckStrategy? = this.checks,
    ): TreeViewOptions = TreeViewOptions(selection = selection, checks = checks)

    override fun equals(other: Any?): Boolean =
        other is TreeViewOptions && selection == other.selection && checks == other.checks

    override fun hashCode(): Int = listOf(selection, checks).hashCode()

    override fun toString(): String = "TreeViewOptions(selection=$selection, checks=${checks?.name ?: "none"})"
}
