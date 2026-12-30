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

import androidx.compose.runtime.Stable
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.components.docking.DockState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import kotlinx.coroutines.flow.StateFlow

/**
 * The workspace of a window: every page it opens is a tab with a history of its own, destinations with a [Tool] are
 * tool windows, and the user arranges both freely, also in windows of their own.
 *
 * A window gets one when its kind declares it with
 * [com.davils.kiro.application.addon.navigation.window.WindowKindBuilder.workspace], and a shell draws it with
 * [com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceArea]. A window that a view was moved to
 * belongs to the same workspace: its views stay open while they move, only the window that draws them changes.
 *
 * The router of the window, [WindowHandle.pages], works on the tab in front: a navigation shows the tab of the page if
 * there is one and opens one otherwise, back and forward go through the history of the tab. The start page of the kind
 * is shown while no tab is open. A redirect of the kind or of the navigation covers the whole workspace.
 *
 * @since 1.0.0
 */
@Stable
public interface Workspace {
    /**
     * The window the workspace belongs to. It closes together with every window of its own.
     *
     * @since 1.0.0
     */
    public val owner: WindowHandle

    /**
     * The router of the start page, which a shell shows while no tab is open or [isCovered] is `true`.
     *
     * @since 1.0.0
     */
    public val home: PageRouter

    /**
     * Whether a redirect covers the workspace, such as to a page that asks to sign in. A shell then shows [home] in the
     * window of [owner] and nothing in the others.
     *
     * @since 1.0.0
     */
    public val covered: StateFlow<Boolean>

    /**
     * The layout and the views in it.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<WorkspaceState>

    /**
     * What a [com.davils.kiro.ui.components.docking.DockArea] needs to draw the workspace, for a shell that draws it by
     * itself.
     *
     * @since 1.0.0
     */
    public val dock: DockState

    /**
     * Shows [route]: brings the tab or the tool window of it to the front, or opens a tab.
     *
     * @param route the route.
     * @param isBeside whether a new tab gets a group of its own beside the one used last.
     * @return the result; `Denied` with [com.davils.kiro.application.addon.navigation.guard.Denial.WORKSPACE_FULL] if
     * the workspace holds as many tabs as it may.
     * @since 1.0.0
     */
    public suspend fun open(route: Route, isBeside: Boolean = false): NavigationResult

    /**
     * Closes views once the leave guards of all of them agreed; if one refuses, all of them stay. A tool window has
     * nothing to ask and goes back to its stripe instead.
     *
     * @param views the ids of the views.
     * @return whether every view was closed.
     * @since 1.0.0
     */
    public suspend fun close(views: List<String>): Boolean

    /**
     * Changes the layout. A change that would lose or invent a view, or need more windows than the application may
     * have, is not taken.
     *
     * @param change returns the changed layout; it may run more than once.
     * @return whether the change was taken.
     * @since 1.0.0
     */
    public fun change(change: (layout: DockLayout) -> DockLayout): Boolean

    /**
     * Puts a view aside whose content failed, such as from the failure handler of a window, so that the rest of the
     * workspace can be drawn again. [culpritOf] finds it.
     *
     * @param view the id of the view.
     * @return whether it was shown and is put aside now.
     * @since 1.0.0
     */
    public fun fail(view: String): Boolean

    /**
     * Shows a view again that failed or was refused. After its first failure its pages are kept; if they fail again,
     * the next call opens them anew from their links.
     *
     * @param view the id of the view.
     * @return the result; `NotFound` for a view that neither failed nor was refused.
     * @since 1.0.0
     */
    public suspend fun reload(view: String): NavigationResult
}
