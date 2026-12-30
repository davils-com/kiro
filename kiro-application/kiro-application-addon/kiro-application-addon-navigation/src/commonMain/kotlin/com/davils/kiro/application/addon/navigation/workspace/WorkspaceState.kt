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

import com.davils.kiro.application.addon.navigation.workspace.internal.HeldView
import com.davils.kiro.ui.components.docking.layout.DockLayout

/**
 * What a [Workspace] holds at one moment: the layout and the views in it, which always belong together.
 *
 * @since 1.0.0
 */
public class WorkspaceState internal constructor(
    internal val whole: DockLayout,
    internal val held: Map<String, HeldView>,
    internal val hidden: Set<String> = emptySet(),
) {
    /**
     * Where the views lie. Tool windows on a stripe whose destination is missing or not permitted are left out; they
     * come back at their place.
     *
     * @since 1.0.0
     */
    public val layout: DockLayout = hidden.fold(whole) { rest, view -> rest.remove(view) }

    /**
     * The views of [layout].
     *
     * @since 1.0.0
     */
    public val views: List<WorkspaceView> = layout.views.mapNotNull(held::get)

    /**
     * Returns a view of [layout].
     *
     * @param id the id of the view.
     * @return the view, or `null` if the layout has none of that id.
     * @since 1.0.0
     */
    public fun viewOf(id: String): WorkspaceView? = held[id]?.takeIf { found -> found in views }

    override fun toString(): String = "WorkspaceState($layout, hidden=${hidden.size})"

    internal companion object {
        val EMPTY: WorkspaceState = WorkspaceState(whole = DockLayout.EMPTY, held = emptyMap())
    }
}
