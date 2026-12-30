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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.area.internal.Traced
import com.davils.kiro.application.addon.navigation.workspace.area.internal.toolActions
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.components.docking.style.DockPanelStyle
import com.davils.kiro.ui.components.docking.style.dockAreaStyle

/**
 * Shows the actions of the tool window that stands in a window of its own, for a place outside of its [WorkspaceArea]
 * such as the title bar. Any other window has none, and neither has a page.
 *
 * Turn the row above the tool window off, or its actions show twice:
 *
 * ```
 * windowKind(id = "editor") { workspace { isActionRowShown = false } }
 * titleBar { _, window, _ -> end { ViewActions(window) } }
 * ```
 *
 * @param window the window.
 * @param modifier the modifier of the row.
 * @param style the look of the head of a tool window, for the gap between the actions.
 * @since 1.0.0
 */
@Composable
public fun ViewActions(
    window: WindowHandle,
    modifier: Modifier = Modifier,
    style: DockPanelStyle = dockAreaStyle().panels,
) {
    val part = window.part ?: return
    val workspace = window.workspace ?: return
    val state by workspace.state.collectAsState()
    val front = state.frontOf(part)
    front?.let { view -> Actions(view = view, workspace = workspace, modifier = modifier, style = style) }
}

@Composable
private fun Actions(view: WorkspaceView, workspace: Workspace, modifier: Modifier, style: DockPanelStyle) {
    val state by view.state.collectAsState()
    state.toolActions()?.let { actions ->
        Traced(view = view.id, trace = (workspace as? WorkspaceImpl)?.trace) { traced ->
            Row(
                modifier = modifier.then(traced),
                horizontalArrangement = Arrangement.spacedBy(style.headerGap),
                verticalAlignment = Alignment.CenterVertically,
            ) { actions() }
        }
    }
}

private fun WorkspaceState.frontOf(part: Int): WorkspaceView? {
    val shown = layout.groups.filter { group -> layout.windowOf(group.views.first())?.id == part }
    val front = shown.firstOrNull { group -> group.id == layout.current } ?: shown.firstOrNull()
    return front?.active?.let(::viewOf)
}
