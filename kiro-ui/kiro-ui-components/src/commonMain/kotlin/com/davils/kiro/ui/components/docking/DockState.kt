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
package com.davils.kiro.ui.components.docking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.docking.content.KeptViews
import com.davils.kiro.ui.components.docking.drag.DockDrag
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.internal.used

/**
 * Connects the [DockArea]s of one [DockLayout], such as the one of a main window and those of the windows its views
 * were popped out to: it takes their changes, follows a view that is dragged from one to another and keeps what the
 * views remember while they move.
 *
 * Use it on the thread of the user interface.
 *
 * @param onChange called with a change of the layout, to apply to the current one.
 * @property isDetachable whether a view can leave for a window of its own, which the host then opens for each of
 * [DockLayout.windows].
 * @property edges the edges at which a view may lie; views on other edges are not shown.
 * @param onClose called with the ids of the views the user closes; the default closes them at once.
 * @since 1.0.0
 */
@Stable
public class DockState(
    private val onChange: (change: (DockLayout) -> DockLayout) -> Unit,
    public val isDetachable: Boolean = false,
    public val edges: Set<DockEdge> = DockEdge.entries.toSet(),
    private val onClose: (views: List<String>) -> Unit = { views ->
        onChange { layout -> views.fold(layout) { rest, view -> rest.close(view) } }
    },
) {
    internal val kept: KeptViews = KeptViews()

    internal val drag: DockDrag = DockDrag(isDetachable = isDetachable, onMove = ::move)

    internal var wanted: String? by mutableStateOf(null)
        private set

    private val closing: MutableSet<String> = mutableSetOf()

    /**
     * The id of the view that is dragged right now, or `null`.
     *
     * @since 1.0.0
     */
    public val dragged: String? get() = drag.held?.view

    /**
     * Forgets what a view remembered, so that it starts anew, at once if it is shown. What a closed view remembered is
     * forgotten without it.
     *
     * @param view the id of the view.
     * @since 1.0.0
     */
    public fun forget(view: String) {
        kept.forget(view)
    }

    /**
     * Moves the focus of the keyboard into a view as soon as it is shown, such as one that was just opened from a menu.
     *
     * @param view the id of the view, or `null` to leave the focus where it is.
     * @since 1.0.0
     */
    public fun focus(view: String?) {
        wanted = view
    }

    override fun toString(): String = "DockState(isDetachable=$isDetachable, isDragged=${dragged != null})"

    internal fun change(change: (DockLayout) -> DockLayout) {
        onChange(change)
    }

    internal fun close(views: List<String>) {
        closing += views
        if (views.isNotEmpty()) onClose(views)
    }

    internal fun hide(view: String) {
        onChange { layout -> layout.toggle(view = view, isOpen = false) }
        focus(drag.layout.used?.active)
    }

    internal fun follow(layout: DockLayout) {
        drag.layout = layout
        kept.retain(layout.views)
        val isGone = closing.removeAll { view -> view !in layout.views }
        if (isGone) focus(layout.used?.active)
    }

    internal fun move(view: String, target: DockTarget, isOpened: Boolean = false) {
        onChange { layout ->
            val moved = layout.move(view = view, target = target)
            moved.takeUnless { isOpened } ?: moved.toggle(view = view, isOpen = true)
        }
        focus(view)
    }

    internal fun showIcon(view: String, isShown: Boolean) {
        val isLeaving = !isShown && drag.layout.panelOf(view)?.isOpen == true
        onChange { layout -> layout.showIcon(view = view, isShown = isShown) }
        if (isLeaving) focus(drag.layout.used?.active)
    }
}

/**
 * Remembers a [DockState] that always calls the latest functions.
 *
 * ```
 * var layout by remember { mutableStateOf(DockLayout.EMPTY.open("report")) }
 * val state = rememberDockState(onChange = { change -> layout = change(layout) })
 * DockArea(layout = layout, state = state) { view -> DockItem(title = view) { Text(view) } }
 * ```
 *
 * @param onChange called with a change of the layout, to apply to the current one.
 * @param isDetachable whether a view can leave for a window of its own.
 * @param edges the edges at which a view may lie; views on other edges are not shown.
 * @param onClose called with the ids of the views the user closes, or `null` to close them at once.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberDockState(
    onChange: (change: (DockLayout) -> DockLayout) -> Unit,
    isDetachable: Boolean = false,
    edges: Set<DockEdge> = DockEdge.entries.toSet(),
    onClose: ((views: List<String>) -> Unit)? = null,
): DockState {
    val changes by rememberUpdatedState(onChange)
    val closes by rememberUpdatedState(onClose)
    return remember(isDetachable, edges) {
        DockState(
            onChange = { change -> changes(change) },
            isDetachable = isDetachable,
            edges = edges,
            onClose = { views ->
                closes?.invoke(views) ?: changes { layout -> views.fold(layout) { rest, view -> rest.close(view) } }
            },
        )
    }
}
