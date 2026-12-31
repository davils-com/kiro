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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockRules

internal class WorkspaceSettings<C : Controller>(
    val edges: Set<DockEdge>,
    val isDetachable: Boolean,
    val windowWidth: Int,
    val windowHeight: Int,
    val rules: DockRules,
    val isActionRowShown: Boolean,
    val isToolAnimated: Boolean,
    val store: (controller: C) -> WorkspaceStore?,
) {
    fun edgeOf(wanted: DockEdge): DockEdge = wanted.takeIf { edge -> edge in edges } ?: edges.first()

    fun edgesOf(tool: Tool<*>): Set<DockEdge> {
        val offered = tool.edges.filter { edge -> edge in edges }
        return offered.toSet().ifEmpty { setOf(edges.first()) }
    }

    override fun toString(): String = "WorkspaceSettings(edges=${edges.size}, isDetachable=$isDetachable)"
}
