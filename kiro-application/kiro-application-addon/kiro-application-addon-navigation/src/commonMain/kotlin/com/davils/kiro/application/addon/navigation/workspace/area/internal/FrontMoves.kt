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

package com.davils.kiro.application.addon.navigation.workspace.area.internal

import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.internal.groupIn
import com.davils.kiro.application.addon.navigation.workspace.internal.viewsIn
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget

internal class FrontMoves(private val workspace: Workspace, private val part: Int?) {
    private val group: DockGroup?
        get() {
            val state = workspace.state.value
            return state.layout.groupIn(part)
        }

    suspend fun close() {
        val view = group?.active ?: return
        val _ = workspace.close(listOf(view))
        focus(group?.active)
    }

    fun step(by: Int) {
        val found = group ?: return
        val views = found.views
        val next = views[(views.indexOf(found.active) + by).mod(views.size)]
        val _ = workspace.change { layout -> layout.open(next) }
        focus(next)
    }

    fun split(side: DockSide) {
        val found = group?.takeIf { shown -> shown.views.size > 1 } ?: return
        move(view = found.active, target = DockTarget.Beside(group = found.id, side = side))
    }

    fun detach() {
        val found = group ?: return
        val state = workspace.state.value
        val isAlone = part != null && state.layout.viewsIn(part).size == 1
        if (!isAlone) move(view = found.active, target = DockTarget.Window())
    }

    fun attach() {
        val window = part ?: return
        val view = group?.active
        val _ = workspace.change { layout -> layout.attach(window) }
        focus(view)
    }

    fun hideTools() {
        val _ = workspace.change { layout ->
            val open = layout.panels.filter { panel -> panel.isOpen }
            open.fold(layout) { rest, panel -> rest.toggle(view = panel.view, isOpen = false) }
        }
    }

    override fun toString(): String = "FrontMoves(part=${part ?: "null"})"

    private fun move(view: String?, target: DockTarget) {
        val moved = view ?: return
        val _ = workspace.change { layout -> layout.move(view = moved, target = target) }
        focus(moved)
    }

    private fun focus(view: String?) {
        workspace.dock.focus(view)
    }
}
