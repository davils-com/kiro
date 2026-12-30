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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.internal.HeldView
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.IconGraphic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow

internal class ViewItems(
    private val workspace: Workspace,
    private val state: WorkspaceState,
    private val icon: (WorkspaceView) -> IconGraphic?,
    private val badge: (Badge) -> String,
    private val isFocusMoved: Boolean,
    private val hasActions: Boolean,
    private val placeholder: @Composable (WorkspaceView) -> Unit,
) {
    @Composable
    fun itemOf(id: String): DockItem {
        val view = state.viewOf(id) ?: return DockItem(title = id) {}
        val message by view.title.collectAsState()
        val shown by view.state.collectAsState()
        val title = message.text()
        LaunchedEffect(view, title) { (view as? HeldView)?.rename(title) }
        val actions = shown.takeIf { hasActions }?.toolActions()
        return DockItem(title = title, icon = icon(view), badge = badgeOf(view.tool), actions = actions) {
            ViewContent(
                view = view,
                workspace = workspace,
                isFocusMoved = isFocusMoved,
                placeholder = placeholder,
            )
        }
    }

    @Composable
    private fun badgeOf(tool: Tool<*>?): String? {
        val badges: Flow<Badge?> = tool?.badge ?: emptyFlow()
        val contained = remember(tool) { badges.catch { emit(null) } }
        val found by contained.collectAsState(initial = null)
        return found?.let(badge)
    }
}
