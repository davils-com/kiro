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
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceActions
import com.davils.kiro.application.addon.navigation.workspace.internal.groupIn
import com.davils.kiro.application.addon.navigation.workspace.internal.viewsIn
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide

@Composable
internal fun WorkspaceKeys(workspace: Workspace, layout: DockLayout, part: Int?, isEnabled: Boolean) {
    val moves = remember(workspace, part) { FrontMoves(workspace = workspace, part = part) }
    val views = layout.groupIn(part)?.views.orEmpty()
    val hasView = isEnabled && views.isNotEmpty()
    val hasOthers = isEnabled && views.size > 1
    val isAlone = part != null && layout.viewsIn(part).size == 1
    val hasTools = isEnabled && layout.panels.any { panel -> panel.isOpen }
    ShortcutHandler(WorkspaceActions.Close, isEnabled = hasView) { moves.close() }
    ShortcutHandler(WorkspaceActions.Next, isEnabled = hasOthers) { moves.step(1) }
    ShortcutHandler(WorkspaceActions.Previous, isEnabled = hasOthers) { moves.step(-1) }
    ShortcutHandler(WorkspaceActions.Beside, isEnabled = hasOthers) { moves.split(DockSide.End) }
    ShortcutHandler(WorkspaceActions.Below, isEnabled = hasOthers) { moves.split(DockSide.Bottom) }
    ShortcutHandler(WorkspaceActions.Detach, isEnabled = hasView && !isAlone && workspace.dock.isDetachable) {
        moves.detach()
    }
    ShortcutHandler(WorkspaceActions.Attach, isEnabled = isEnabled && part != null) { moves.attach() }
    ShortcutHandler(WorkspaceActions.HideTools, isEnabled = hasTools) { moves.hideTools() }
}
