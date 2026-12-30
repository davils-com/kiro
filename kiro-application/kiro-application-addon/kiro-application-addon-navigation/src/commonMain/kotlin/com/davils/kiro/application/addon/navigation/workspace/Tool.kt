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
import androidx.compose.runtime.Immutable
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.ui.components.docking.layout.DockEdge
import kotlinx.coroutines.flow.StateFlow

/**
 * What makes a destination a tool window of a [Workspace]: the place it comes to first and what its button and its
 * header show. In a window without a workspace such a destination is a page like every other one.
 *
 * Declare it with [com.davils.kiro.application.addon.navigation.route.DestinationBuilder.tool].
 *
 * @param C the class of the controller of the destination.
 * @property icon the icon of its button and its tab, or `null` for the first letter of the title.
 * @property edge the edge it comes to first; afterwards the user decides within [edges].
 * @property edges the only edges it may lie at.
 * @property isOpen whether it is open the first time.
 * @property badge the badge on its button, such as the number of unread entries.
 * @property actions draws further actions in its header.
 * @since 1.0.0
 */
@Immutable
public class Tool<C : Controller> internal constructor(
    public val icon: IconKey?,
    public val edge: DockEdge,
    public val edges: Set<DockEdge>,
    public val isOpen: Boolean,
    public val badge: StateFlow<Badge?>?,
    public val actions: (@Composable RowScope.(controller: C) -> Unit)?,
) {
    override fun toString(): String = "Tool(edge=$edge, isOpen=$isOpen)"
}
