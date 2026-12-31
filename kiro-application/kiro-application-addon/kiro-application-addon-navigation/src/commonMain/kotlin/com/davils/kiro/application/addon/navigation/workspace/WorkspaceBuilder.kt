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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceSettings
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kore.core.annotation.DavilsDsl

private const val WIDTH: Int = 900
private const val HEIGHT: Int = 640

/**
 * Describes the [Workspace] of each window of a kind.
 *
 * @param C the class of the controller of the window.
 * @since 1.0.0
 */
@DavilsDsl
public class WorkspaceBuilder<C : Controller> internal constructor() {
    private var store: (controller: C) -> WorkspaceStore? = { _ -> null }

    /**
     * The edges with a stripe for tool windows, at least one; all by default. A tool window whose edge has none comes
     * to the first one of these.
     *
     * @since 1.0.0
     */
    public var edges: Set<DockEdge> = DockEdge.entries.toSet()
        set(value) {
            require(value.isNotEmpty()) { "A workspace needs an edge for its tool windows" }
            field = value
        }

    /**
     * Whether a view can move to a window of its own; it can by default. It never can where the platform has a single
     * window.
     *
     * @since 1.0.0
     */
    public var isDetachable: Boolean = true

    /**
     * What the views may do. By default a tool window never becomes a tab, and a window of its own shows a single view
     * without tabs; a page that is opened from there becomes a tab of the main window. A layout that is loaded with
     * other rules is changed to follow these.
     *
     * @since 1.0.0
     */
    public var rules: DockRules = DockRules()

    /**
     * Whether a window of its own that shows a tool window without tabs has a row with the actions of it; it has by
     * default. Without the row the view gets the whole window, and
     * [com.davils.kiro.application.addon.navigation.workspace.area.ViewActions] shows the actions somewhere else, such
     * as in the title bar.
     *
     * @since 1.0.0
     */
    public var isActionRowShown: Boolean = true

    /**
     * Whether the pages of a tool window change with the transition of the outlet, as those of a tab do. By default
     * they change at once, since the tool window itself slides open and shut.
     *
     * @since 1.0.0
     */
    public var isToolAnimated: Boolean = false

    /**
     * How wide a window of its own opens, in density independent pixels, until the user resizes it.
     *
     * @since 1.0.0
     */
    public var windowWidth: Int = WIDTH
        set(value) {
            require(value in 1..Limits.MAX_WINDOW_EXTENT) { "The width of a window is out of range" }
            field = value
        }

    /**
     * How high a window of its own opens, in density independent pixels, until the user resizes it.
     *
     * @since 1.0.0
     */
    public var windowHeight: Int = HEIGHT
        set(value) {
            require(value in 1..Limits.MAX_WINDOW_EXTENT) { "The height of a window is out of range" }
            field = value
        }

    /**
     * Declares where the workspace of a window is kept, replacing what was declared before. Without it every window
     * starts empty.
     *
     * @param factory returns the store for the controller of the window, or `null` to keep nothing. It runs contained.
     * @since 1.0.0
     */
    public fun store(factory: (controller: C) -> WorkspaceStore?) {
        store = factory
    }

    internal fun build(): WorkspaceSettings<C> = WorkspaceSettings(
        edges = edges.toSet(),
        isDetachable = isDetachable,
        windowWidth = windowWidth,
        windowHeight = windowHeight,
        rules = rules,
        isActionRowShown = isActionRowShown,
        isToolAnimated = isToolAnimated,
        store = store,
    )
}
