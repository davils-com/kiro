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

/**
 * How many nodes of a [TreeView] can be chosen.
 *
 * @since 1.0.0
 */
public enum class TreeSelectionMode {
    /**
     * No node is chosen; a click on a branch opens or closes it.
     *
     * @since 1.0.0
     */
    None,

    /**
     * One node is chosen at a time; a click or Enter chooses a node.
     *
     * @since 1.0.0
     */
    Single,

    /**
     * Any number of nodes is chosen; a click, Enter or the space bar adds a node or takes it away, and Control or
     * Command with A chooses every node that is shown.
     *
     * @since 1.0.0
     */
    Multiple,
}
