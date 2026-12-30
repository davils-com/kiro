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
package com.davils.kiro.ui.components.docking.drag

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.internal.groups

@Stable
internal class DropArea(val window: Int?) {
    private val marks: MutableMap<DropMark, LayoutCoordinates> = mutableMapOf()

    val key: Any = Any()
    var edges: Set<DockEdge> = emptySet()
    var density: Float = 1f
    var isReversed: Boolean = false
    var rim: Float = 0f
    var strip: Float = 0f
    var root: LayoutCoordinates? = null

    fun place(mark: DropMark, coordinates: LayoutCoordinates) {
        marks[mark] = coordinates
    }

    fun holds(pointer: Offset): Boolean = isInside(pointer = pointer, part = windowOf())

    fun covers(pointer: Offset): Boolean = isInside(pointer = pointer, part = attached())

    fun isBeside(other: DropArea): Boolean = windowOf() == other.windowOf()

    fun localOf(pointer: Offset): Offset {
        val found = attached() ?: return Offset.Unspecified
        return found.screenToLocal(pointer * density)
    }

    fun spotAt(pointer: Offset, layout: DockLayout, view: String): DropSpot? {
        val position = localOf(pointer)
        if (!position.isSpecified) return null
        return zonesOf(layout = layout, view = view)?.spotAt(position)
    }

    fun hiddenStripes(layout: DockLayout, view: String): List<Rect> {
        val size = root?.run { size.toSize() } ?: return emptyList()
        val shown = layout.panels.map { panel -> panel.edge }.toSet()
        return (edgesFor(layout = layout, view = view) - shown).map { edge -> stripOf(edge = edge, size = size) }
    }

    override fun toString(): String = "DropArea(window=${window ?: "null"})"

    private fun attached(): LayoutCoordinates? = root?.takeIf { found -> found.isAttached }

    private fun windowOf(): LayoutCoordinates? = attached()?.findRootCoordinates()

    private fun isInside(pointer: Offset, part: LayoutCoordinates?): Boolean {
        val position = part?.screenToLocal(pointer * density) ?: return false
        val size = part.size.toSize()
        return position.isSpecified && position in size.toRect()
    }

    private fun edgesFor(layout: DockLayout, view: String): List<DockEdge> =
        edges.filter { edge -> layout.allows(view = view, target = DockTarget.Stripe(edge)) }

    private fun zonesOf(layout: DockLayout, view: String): DropZones? {
        marks.values.retainAll { coordinates -> coordinates.isAttached }
        val main = boundsOf(DropMark(DropKind.Main)) ?: return null
        val center = boundsOf(DropMark(DropKind.Center)) ?: main
        val offered = edgesFor(layout = layout, view = view)
        val sides = DropSides(isReversed)
        val stripes = offered.mapNotNull { edge -> stripeOf(edge = edge, layout = layout) }
        val isTabbable = layout.allows(view = view, target = DockTarget.Rim(side = DockSide.End, window = window))
        val regions = DropRegions(center = center, sides = sides).of(layout = layout, view = view, edges = offered)
        val own = layout.windows.firstOrNull { found -> found.id == window }
        val node = layout.root.takeIf { window == null } ?: own?.root
        val shown = node?.takeIf { isTabbable }
        val groups = shown?.groups().orEmpty()
        return DropZones(
            main = main.takeIf { isTabbable } ?: Rect.Zero,
            stripes = stripes,
            groups = groups.mapNotNull(::groupOf),
            panels = panelsOf(layout).filter { isTabbable },
            regions = regions.filterNot { isTabbable },
            sides = sides,
            rim = rim,
            window = window,
        )
    }

    private fun stripeOf(edge: DockEdge, layout: DockLayout): DropStripe? {
        val size = root?.run { size.toSize() } ?: return null
        val held = layout.panels.filter { panel -> panel.edge == edge }
        val buttons = held.map { panel -> boundsOf(DropMark(kind = DropKind.Button, id = panel.view)) }
        val places = buttons.indices.filter { index -> buttons[index] != null } + held.size
        val shown = boundsOf(DropMark(kind = DropKind.Stripe, id = edge))
        val row = DropRow(
            bounds = shown ?: stripOf(edge = edge, size = size),
            items = buttons.filterNotNull(),
            isVertical = edge != DockEdge.Bottom,
            isReversed = isReversed,
        )
        return DropStripe(edge = edge, row = row, isShown = shown != null, places = places)
    }

    private fun stripOf(edge: DockEdge, size: Size): Rect {
        val area = size.toRect()
        val isStart = edge == DockEdge.Start
        val isLeft = isStart != isReversed
        return when (edge) {
            DockEdge.Start, DockEdge.End -> sideStripOf(area = area, isLeft = isLeft)
            DockEdge.Bottom -> area.copy(top = area.bottom - strip)
        }
    }

    private fun sideStripOf(area: Rect, isLeft: Boolean): Rect {
        if (isLeft) return area.copy(right = area.left + strip)
        return area.copy(left = area.right - strip)
    }

    private fun groupOf(group: DockGroup): DropGroup? {
        val bar = boundsOf(DropMark(kind = DropKind.Bar, id = group.id))
        val body = boundsOf(DropMark(kind = DropKind.Body, id = group.id))
        val tabs = group.views.mapNotNull { view -> boundsOf(DropMark(kind = DropKind.Tab, id = view)) }
        if (bar == null || body == null) return null
        val row = DropRow(bounds = bar, items = tabs, isVertical = false, isReversed = isReversed)
        return DropGroup(id = group.id, tabs = row, body = body)
    }

    private fun panelsOf(layout: DockLayout): List<DropPanel> {
        val held = layout.panels.groupBy { panel -> panel.edge }
        return held.flatMap { [edge, panels] ->
            panels.mapIndexedNotNull { index, panel ->
                val bounds = boundsOf(DropMark(kind = DropKind.Panel, id = panel.view))
                bounds?.let { found -> DropPanel(edge = edge, index = index + 1, bounds = found) }
            }
        }
    }

    private fun boundsOf(mark: DropMark): Rect? {
        val area = attached()
        val part = marks[mark]?.takeIf { found -> found.isAttached }
        if (area == null || part == null) return null
        return area.localBoundingBoxOf(sourceCoordinates = part, clipBounds = false)
    }
}
