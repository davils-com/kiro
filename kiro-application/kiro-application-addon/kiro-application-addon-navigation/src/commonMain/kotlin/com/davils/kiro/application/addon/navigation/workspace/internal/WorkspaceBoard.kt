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

import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class WorkspaceBoard(private val rules: DockRules, private val hasRoomFor: (windows: Int) -> Boolean) {
    private val states: MutableStateFlow<WorkspaceState> =
        MutableStateFlow(WorkspaceState(whole = DockLayout.EMPTY.ruled(rules), held = emptyMap()))
    val state: StateFlow<WorkspaceState> = states.asStateFlow()
    val layout: DockLayout get() = states.value.layout
    val whole: DockLayout get() = states.value.whole
    val held: Collection<HeldView> get() = states.value.held.values
    val pages: Int get() = held.count { view -> !view.isTool }

    fun viewOf(id: String): HeldView? = states.value.held[id]

    fun viewIn(part: Int?): HeldView? {
        val found = states.value
        val group = found.layout.groupIn(part)
        return group?.active?.let(found.held::get)
    }

    fun change(change: (DockLayout) -> DockLayout): Boolean {
        var isTaken = false
        states.update { before ->
            val layout = change(before.whole).ruled(rules)
            isTaken = isWhole(layout = layout, before = before) && isRoomy(layout = layout, before = before)
            stateOf(before = before, layout = layout).takeIf { isTaken } ?: before
        }
        return isTaken
    }

    fun put(view: HeldView, change: (DockLayout) -> DockLayout) {
        states.update { before ->
            val held = before.held + (view.id to (before.held[view.id] ?: view))
            WorkspaceState(whole = change(before.whole), held = held, hidden = before.hidden - view.id)
        }
    }

    fun remove(views: List<String>) {
        val gone = views.toSet()
        states.update { before ->
            val layout = gone.fold(before.whole) { rest, view -> rest.remove(view) }
            WorkspaceState(whole = layout, held = before.held - gone, hidden = before.hidden - gone)
        }
    }

    fun restore(layout: DockLayout, views: List<HeldView>) {
        states.value = WorkspaceState(whole = layout.ruled(rules), held = views.associateBy { view -> view.id })
    }

    fun hide(views: Set<String>) {
        states.update { before -> WorkspaceState(whole = before.whole, held = before.held, hidden = views) }
    }

    override fun toString(): String = "WorkspaceBoard(${states.value})"

    private fun stateOf(before: WorkspaceState, layout: DockLayout): WorkspaceState =
        WorkspaceState(whole = layout, held = before.held, hidden = before.hidden)

    private fun isWhole(layout: DockLayout, before: WorkspaceState): Boolean = layout.views.toSet() == before.held.keys

    private fun isRoomy(layout: DockLayout, before: WorkspaceState): Boolean {
        val added = layout.windows.size - before.whole.windows.size
        return added <= 0 || hasRoomFor(added)
    }
}
