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

package com.davils.kiro.ui.components.docking.layout.internal

import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.DockWindow

internal fun DockLayout.lastGroup(view: String): DockGroup? =
    used?.takeIf { group -> isOpenTo(view = view, window = windowWith(group.id)) } ?: mainGroup()

internal val DockLayout.used: DockGroup? get() = groups.firstOrNull { group -> group.id == current }

internal fun DockLayout.mainGroup(): DockGroup? {
    val main = root?.groups().orEmpty()
    return main.firstOrNull { group -> group.id == current } ?: main.firstOrNull()
}

internal fun DockLayout.changed(id: Int, change: (DockNode) -> DockNode): DockLayout = copy(
    root = root?.updated(id = id, change = change),
    windows = windows.map { window -> window.holding(window.root.updated(id = id, change = change)) },
)

internal fun DockLayout.removed(view: String): DockLayout = copy(
    root = root?.without(view),
    panels = panels.filterNot { panel -> panel.view == view },
    windows = windows.mapNotNull { window -> window.root.without(view)?.let { node -> window.holding(node) } },
)

internal fun DockLayout.activated(group: DockGroup, view: String): DockLayout {
    val shown = DockGroup(id = group.id, views = group.views, active = view)
    return changed(id = group.id, change = { _ -> shown }).copy(current = group.id)
}

internal fun DockLayout.tabbed(view: String, target: DockTarget.Tab): DockLayout {
    val known = groups.firstOrNull { group -> group.id == target.group }
    val group = known ?: lastGroup(view)
    val isAlone = group?.views == listOf(view)
    val kept = group?.takeIf { isAlone }?.let { found -> activated(group = found, view = view) }
    return kept ?: group?.let { found -> entered(view = view, group = found, target = target) } ?: rooted(view)
}

private fun DockLayout.entered(view: String, group: DockGroup, target: DockTarget.Tab): DockLayout {
    val index = target.index?.let { wanted -> placeAfterLeaving(place = group.views.indexOf(view), wanted = wanted) }
    val change = { node: DockNode -> (node as DockGroup).added(view = view, index = index) }
    val added = removed(view).changed(id = group.id, change = change)
    return added.copy(current = group.id)
}

internal fun DockLayout.besides(view: String, target: DockTarget.Beside): DockLayout {
    val group = groups.firstOrNull { found -> found.id == target.group }
    val isAlone = group?.views == listOf(view)
    if (group == null || isAlone) return tabbed(view = view, target = DockTarget.Tab(target.group))
    val change = { node: DockNode -> node.beside(part = DockGroup(listOf(view)), side = target.side) }
    val split = removed(view).changed(id = group.id, change = change)
    return split.focused(view)
}

internal fun DockLayout.rimmed(view: String, target: DockTarget.Rim): DockLayout {
    val rest = removed(view)
    val part = DockGroup(listOf(view))
    val window = rest.windows.firstOrNull { found -> found.id == target.window }
    val grown = window?.run { holding(root.rimmed(part = part, side = target.side)) }
    val others = rest.windows.map { found -> grown.takeIf { found === window } ?: found }
    val main = rest.root?.rimmed(part = part, side = target.side) ?: part
    val changed = rest.copy(root = rest.root.takeIf { window != null } ?: main, windows = others)
    return changed.focused(view)
}

internal fun DockLayout.striped(view: String, target: DockTarget.Stripe): DockLayout {
    val isReturning = panelOf(view) == null && homes[view] == target.edge && target.index == null
    if (isReturning) return removed(view).returned(view)
    val isOpen = panelOf(view)?.isOpen ?: true
    val before = panels.filter { panel -> panel.edge == target.edge }
    val place = before.indexOfFirst { panel -> panel.view == view }
    val rest = removed(view)
    val [same, others] = rest.panels.partition { panel -> panel.edge == target.edge }
    val wanted = target.index?.let { index -> placeAfterLeaving(place = place, wanted = index) } ?: same.size
    val index = wanted.coerceIn(range = 0..same.size)
    val moved = rest.copy(
        panels = others + same.take(index) + DockPanel(view = view, edge = target.edge) + same.drop(index),
        homes = homes + listOf(view to target.edge).filter { view in homes },
    )
    return moved.toggle(view = view, isOpen = isOpen)
}

internal fun DockLayout.detached(view: String, place: DockPlace?): DockLayout {
    val rest = copy(homes = homesAsShown()).removed(view)
    val window = DockWindow(root = DockGroup(listOf(view)), place = place)
    return rest.copy(windows = rest.windows + window).focused(view)
}

internal fun DockLayout.attached(window: DockWindow): DockLayout {
    val held = window.root.groups().flatMap { group -> group.views }
    val [tools, tabs] = held.partition { view -> view in homes }
    val returned = tools.fold(copy(windows = windows - window)) { layout, view -> layout.returned(view) }
    val part = window.root.withoutAll(tools).takeIf { tabs.isNotEmpty() }
    return part?.let { node -> returned.joined(part = node, tabs = tabs) } ?: returned
}

private fun DockLayout.returned(view: String): DockLayout = settledAtHome(view).toggle(view = view, isOpen = true)

private fun DockLayout.joined(part: DockNode, tabs: List<String>): DockLayout {
    val group = mainGroup()
    val isWhole = part is DockSplit || group == null
    if (isWhole) return copy(root = root?.rimmed(part = part, side = DockSide.End) ?: part)
    return tabs.fold(this) { layout, view -> layout.tabbed(view = view, target = DockTarget.Tab(group.id)) }
}

private fun DockLayout.rooted(view: String): DockLayout {
    val rest = removed(view)
    return rest.copy(root = DockGroup(listOf(view))).focused(view)
}

private fun DockLayout.focused(view: String): DockLayout = copy(current = groupOf(view)?.id ?: current)

private fun DockWindow.holding(root: DockNode): DockWindow = DockWindow(id = id, root = root, place = place)

private fun placeAfterLeaving(place: Int, wanted: Int): Int {
    if (place in 0 until wanted) return wanted - 1
    return wanted
}
