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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.docking.content.DockContents
import com.davils.kiro.ui.components.docking.content.ViewBody
import com.davils.kiro.ui.components.docking.content.lastWhile
import com.davils.kiro.ui.components.docking.drag.DropArea
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.DropOverlay
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.drag.heldFocus
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.part.DockNodeView
import com.davils.kiro.ui.components.docking.part.MainParts
import com.davils.kiro.ui.components.docking.stripe.DockStripe
import com.davils.kiro.ui.components.docking.style.DockAreaStyle
import com.davils.kiro.ui.components.docking.style.DockSidebarSpan
import com.davils.kiro.ui.components.docking.style.dockAreaStyle

/**
 * Shows a [DockLayout]: tabs in groups that split the area, and stripes of icons at its edges whose tool windows open
 * beside the tabs.
 *
 * The user drags every view by its tab, its icon or its title to any other place: among other tabs, beside or below a
 * group, along a whole side, to a stripe and, with [DockState.isDetachable], out of the window. Escape gives a drag up.
 * The menu of a view offers the same without a pointer; the arrow keys move between tabs and between icons, Delete
 * closes a tab, and F6 moves between the groups, the tool windows and the stripes within `FocusRegions`.
 *
 * The [DockLayout.rules] say how far that goes: by default a tool window never becomes a tab, and a window of its own
 * shows one view without tabs, with the actions of the view above it.
 *
 * An edge without a view shows no stripe. While a view is dragged, a place to drop it appears there; a tool window also
 * finds its place anywhere it would open. The button behind the icons of a stripe takes single icons away and brings
 * them back.
 *
 * @param layout the layout to show.
 * @param state the state that every area of the layout shares.
 * @param modifier the modifier of the area.
 * @param window the id of the window of the layout this area shows, or `null` for the main area.
 * @param style the look of the area.
 * @param sidebar what stands at the start of the area, as far down as [DockAreaStyle.sidebarSpan] says, or `null` for
 *   nothing.
 * @param empty what the area shows while no tab is open.
 * @param item returns what the area shows for the view with the given id.
 * @since 1.0.0
 */
@Composable
public fun DockArea(
    layout: DockLayout,
    state: DockState,
    modifier: Modifier = Modifier,
    window: Int? = null,
    style: DockAreaStyle = dockAreaStyle(),
    sidebar: (@Composable () -> Unit)? = null,
    empty: @Composable () -> Unit = {},
    item: @Composable (view: String) -> DockItem,
) {
    val area = remember(state, window) { DropArea(window) }
    val isGone = window != null && layout.windows.none { found -> found.id == window }
    val shown = lastWhile(isKept = isGone, value = layout)
    val drawn = lastWhile(isKept = isGone, value = item)
    val latest by rememberUpdatedState(drawn)
    val contents = remember(state) {
        DockContents { view ->
            state.kept.Kept(view = view, owner = area.key) {
                ViewBody(view = view, state = state) { latest(view).content() }
            }
        }
    }
    val scene = DockScene(layout = shown, state = state, area = area, contents = contents, style = style, item = drawn)
    Placed(scene = scene, layout = layout)
    val root = Modifier
        .onGloballyPositioned { coordinates -> area.root = coordinates }
        .heldFocus(state.drag)
        .onPreviewKeyEvent { event ->
            val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
            isEscape && state.drag.cancel()
        }
    Box(modifier = modifier.then(root)) {
        Beside(sidebar = sidebar.takeIf { style.sidebarSpan == DockSidebarSpan.Full }, scene = scene) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                DockStripe(edge = DockEdge.Start, scene = scene)
                sidebar.takeIf { style.sidebarSpan == DockSidebarSpan.AboveStripe }?.invoke()
                val center = Modifier.weight(1f).fillMaxHeight().dropMark(area = area, kind = DropKind.Center)
                Box(modifier = center) {
                    MainParts(scene = scene) { Main(scene = scene, empty = empty) }
                }
                DockStripe(edge = DockEdge.End, scene = scene)
            }
            DockStripe(edge = DockEdge.Bottom, scene = scene)
        }
        DropOverlay(scene)
    }
}

@Composable
private fun Beside(sidebar: (@Composable () -> Unit)?, scene: DockScene, content: @Composable ColumnScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxSize()) {
        sidebar?.invoke()
        val rest = Modifier.weight(1f).fillMaxHeight().dropMark(area = scene.area, kind = DropKind.Whole)
        Column(modifier = rest, content = content)
    }
}

@Composable
private fun Main(scene: DockScene, empty: @Composable () -> Unit) {
    val own = scene.layout.windows.firstOrNull { found -> found.id == scene.window }
    val root = scene.layout.root.takeIf { scene.window == null } ?: own?.root
    Box(modifier = Modifier.fillMaxSize().dropMark(area = scene.area, kind = DropKind.Main)) {
        root?.let { node -> DockNodeView(node = node, scene = scene) } ?: empty()
    }
}

@Composable
private fun Placed(scene: DockScene, layout: DockLayout) {
    val area = scene.area
    val drag = scene.state.drag
    val density = LocalDensity.current
    val drop = scene.style.drop
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val edges = scene.state.edges
    area.edges = edges.takeIf { scene.window == null }.orEmpty()
    SideEffect {
        area.density = density.density
        area.isReversed = isReversed
        area.rim = with(density) { drop.rim.toPx() }
        area.strip = with(density) { drop.strip.toPx() }
        scene.contents.retain(scene.layout.views)
        scene.state.follow(layout)
    }
    DisposableEffect(drag, area) {
        drag.add(area)
        onDispose {
            drag.remove(area)
            scene.state.kept.leave(area.key)
        }
    }
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) { if (isFocused) drag.raise(area) }
}
