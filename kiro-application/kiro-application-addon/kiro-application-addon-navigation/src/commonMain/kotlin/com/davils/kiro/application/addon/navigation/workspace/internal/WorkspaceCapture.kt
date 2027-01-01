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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState

internal object WorkspaceCapture {
    fun recordOf(state: WorkspaceState): WorkspaceRecord {
        val length = state.held.values.sumOf { view -> view.links.sumOf { link -> link.text.length } }
        val isBounded = length <= Limits.MAX_WORKSPACE_LENGTH
        return recordOf(state) { links -> links.takeIf { isBounded } ?: links.takeLast(1) }
    }

    private fun recordOf(state: WorkspaceState, kept: (List<RouteLink>) -> List<RouteLink>): WorkspaceRecord {
        val named = state.held.values.filter { view -> view.links.isNotEmpty() }
        val lost = state.held.values.filter { view -> view.links.isEmpty() && !view.isTool }
        val layout = lost.fold(state.whole) { rest, view -> rest.remove(view.id) }
        val views = named.map { view ->
            val name = view.name?.take(Limits.MAX_TITLE_LENGTH)
            ViewSnapshot(id = view.id, name = name?.ifEmpty { null }, links = kept(view.links))
        }
        return WorkspaceRecords.recordOf(WorkspaceSnapshot(views = views, layout = layout))
    }
}
