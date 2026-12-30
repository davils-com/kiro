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

package com.davils.kiro.application.addon.navigation.workspace

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.coroutines.flow.StateFlow

/**
 * Describes the [Tool] of a destination.
 *
 * @param C the class of the controller of the destination.
 * @since 1.0.0
 */
@DavilsDsl
public class ToolBuilder<C : Controller> internal constructor() {
    private var actions: (@Composable RowScope.(controller: C) -> Unit)? = null

    /**
     * The icon of its button and its tab; the first letter of the title without one.
     *
     * @since 1.0.0
     */
    public var icon: IconKey? = null

    /**
     * The edge it comes to first; [DockEdge.End] by default.
     *
     * @since 1.0.0
     */
    public var edge: DockEdge = DockEdge.End

    /**
     * The only edges it may lie at, among them [edge]; all by default. The user moves it between these. Where the
     * workspace has a stripe at none of them, it comes to the first edge with one and stays there.
     *
     * @since 1.0.0
     */
    public var edges: Set<DockEdge> = DockEdge.entries.toSet()

    /**
     * Whether it is open the first time; `false` by default.
     *
     * @since 1.0.0
     */
    public var isOpen: Boolean = false

    /**
     * The badge on its button; none by default. A flow that fails shows none.
     *
     * @since 1.0.0
     */
    public var badge: StateFlow<Badge?>? = null

    /**
     * Draws further actions in its header, beside those of the workspace, replacing a block given before.
     *
     * @param block draws the actions with the controller of the destination.
     * @since 1.0.0
     */
    public fun actions(block: @Composable RowScope.(controller: C) -> Unit) {
        actions = block
    }

    internal fun build(): Tool<C> {
        require(edge in edges) { "A tool window comes to an edge it may lie at first" }
        return Tool(
            icon = icon,
            edge = edge,
            edges = edges.toSet(),
            isOpen = isOpen,
            badge = badge,
            actions = actions,
        )
    }
}
