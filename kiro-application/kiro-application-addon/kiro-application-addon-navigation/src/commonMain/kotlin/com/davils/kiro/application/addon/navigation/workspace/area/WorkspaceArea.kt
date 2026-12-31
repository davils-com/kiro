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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.widget.badgeText
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.area.internal.ForgottenViews
import com.davils.kiro.application.addon.navigation.workspace.area.internal.ViewItems
import com.davils.kiro.application.addon.navigation.workspace.area.internal.WorkspaceKeys
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.components.docking.DockArea
import com.davils.kiro.ui.components.docking.style.DockAreaStyle
import com.davils.kiro.ui.components.docking.style.dockAreaStyle
import kotlinx.coroutines.launch

/**
 * Shows the [Workspace] of the window: its tabs with the pages in them, its tool windows and, while no tab is open, its
 * start page. In a window a view was moved to it shows the views of that window, so one shell serves both. A window
 * without a workspace shows its pages as `Outlet` does.
 *
 * - **State.** What a page keeps with `rememberSaveable` stays while its view moves, also into another window.
 * - **Focus.** A page that opens in a view with the focus takes it; a view the user opens or moves gets it.
 * - **Questions.** The question of a leave guard appears in the window that shows the view it is about.
 * - **Shortcuts.** [WorkspaceActions] work on the tab in front.
 * - **Actions.** A tool window in a window of its own has its actions in a row above it, unless `isActionRowShown` of
 *   the workspace gives that room to the view and [ViewActions] shows them elsewhere.
 * - **Motion.** The pages of a tab change with the transition of the outlet. Those of a tool window change at once,
 *   since the tool window itself slides open, unless `isToolAnimated` of the workspace says otherwise.
 * - **Redirects.** While a redirect covers the workspace, the window of its owner shows its page in place of the tabs,
 *   and the other windows show nothing.
 *
 * ```
 * val EditorShell = Shell { WorkspaceArea(sidebar = { menu(Main)?.let { tree -> MenuSidebar(tree) } }) }
 * ```
 *
 * @param modifier the modifier of the area.
 * @param style the look of the tabs, the stripes and the tool windows.
 * @param isFocusMoved whether a page that opens takes the focus; see the outlet.
 * @param icon returns the icon of a view, the one of its tool by default.
 * @param icons turns the icon keys into graphics.
 * @param badge the text of the badge of a tool window.
 * @param sidebar what stands at the start of the window, as far down as [DockAreaStyle.sidebarSpan] says, or `null` for
 *   nothing.
 * @param placeholder what a view shows in place of its pages while it has none to show; it gets the function that loads
 *   the view again.
 * @since 1.0.0
 */
@Composable
public fun ShellScope.WorkspaceArea(
    modifier: Modifier = Modifier,
    style: DockAreaStyle = dockAreaStyle(),
    isFocusMoved: Boolean = true,
    icon: (view: WorkspaceView) -> IconKey? = { view -> view.tool?.icon },
    icons: IconResolver = IconResolver.Lucide,
    badge: (badge: Badge) -> String = ::badgeText,
    sidebar: (@Composable () -> Unit)? = null,
    placeholder: @Composable (view: WorkspaceView, onReload: () -> Unit) -> Unit = { view, onReload ->
        ViewPlaceholder(view = view, onReload = onReload)
    },
) {
    val workspace = window.workspace
    if (workspace == null) {
        Outlet(modifier = modifier, isFocusMoved = isFocusMoved)
        return
    }
    val state by workspace.state.collectAsState()
    val isCovered by workspace.covered.collectAsState()
    val part = window.part
    val bar by rememberUpdatedState(sidebar)
    val held = remember { movableContentOf { bar?.invoke() } }
    val scope = rememberCoroutineScope()
    val items = ViewItems(
        workspace = workspace,
        state = state,
        icon = { view -> icon(view)?.let(icons::resolve) },
        badge = badge,
        isFocusMoved = isFocusMoved,
        hasActions = part == null || (workspace as? WorkspaceImpl)?.run { settings.isActionRowShown } != false,
        placeholder = { view -> placeholder(view) { scope.launch { val _ = workspace.reload(view.id) } } },
    )
    val start = @Composable { if (part == null) Outlet(pages = workspace.home, isFocusMoved = isFocusMoved) }
    LeaveQuestions {
        if (part == null) ForgottenViews(workspace = workspace, views = state.views)
        WorkspaceKeys(workspace = workspace, layout = state.layout, part = part, isEnabled = !isCovered)
        when (isCovered) {
            true -> {
                Row(modifier = modifier) {
                    held()
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) { start() }
                }
            }

            false -> {
                DockArea(
                    layout = state.layout,
                    state = workspace.dock,
                    modifier = modifier,
                    window = part,
                    style = style,
                    sidebar = held,
                    empty = start,
                ) { view -> items.itemOf(view) }
            }
        }
    }
}
