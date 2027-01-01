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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelState
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PlaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.SplitRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.layout.DockWindow
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull

internal class WorkspaceChecks(private val record: WorkspaceRecord) {
    private var refusal: SnapshotRefusal? = null

    fun snapshot(): Outcome<WorkspaceSnapshot, SnapshotRefusal> {
        val views = record.views.mapNotNull(::viewOf)
        val layout = DockLayout.of(
            root = record.main.takeIf { areas -> areas.isNotEmpty() }?.let(::rootOf),
            panels = record.panels.mapNotNull(::panelOf),
            windows = record.windows.mapNotNull(::windowOf),
            homes = record.homes.mapValues { [view, home] -> homeOf(view = view, edge = home.edge) },
            edgeSizes = record.edges.map { [edge, share] -> edge.edge to sizeOf(share) }.toMap(),
            rules = WorkspaceRecords.RULES,
        )
        val snapshot = WorkspaceSnapshot(views = views, layout = layout)
        val found = refusal ?: refusalOf(snapshot)
        return found?.let { cause -> Outcome.Failure(cause) } ?: Outcome.Success(snapshot)
    }

    override fun toString(): String = "WorkspaceChecks($record)"

    private fun refusalOf(snapshot: WorkspaceSnapshot): SnapshotRefusal? {
        val layout = snapshot.layout
        val declared = snapshot.views.map { view -> view.id }
        val pages = layout.views.filter(::isPage)
        val isTooMany = pages.size > Limits.MAX_VIEWS || layout.homes.size > Limits.MAX_DESTINATIONS
        val tools = layout.views - pages.toSet()
        val isDeclared = declared.toSet().size == declared.size && declared.containsAll(pages)
        val isKnown = isDeclared && layout.homes.keys == tools.toSet()
        return SnapshotRefusal.TooManyViews.takeIf { isTooMany } ?: SnapshotRefusal.Malformed.takeUnless { isKnown }
    }

    private fun refused(cause: SnapshotRefusal) {
        refusal = refusal ?: cause
    }

    private fun require(isKept: Boolean, cause: SnapshotRefusal = SnapshotRefusal.Malformed) {
        if (!isKept) refused(cause)
    }

    private fun viewOf(view: ViewRecord): ViewSnapshot? {
        val name = view.name
        require(isView(view.id), SnapshotRefusal.InvalidKind)
        require(view.links.size <= Limits.MAX_STACK_DEPTH, SnapshotRefusal.TooManyLinks)
        val links = view.links.take(Limits.MAX_STACK_DEPTH).mapNotNull(::linkOf)
        return ViewSnapshot(id = view.id, name = name, links = links).takeIf { refusal == null }
    }

    private fun linkOf(text: String): RouteLink? {
        val link = RouteLink.parse(text).getOrNull()
        require(link?.text == text, SnapshotRefusal.InvalidLink)
        return link
    }

    private fun homeOf(view: String, edge: DockEdge): DockEdge {
        require(isView(view) && !isPage(view))
        return edge
    }

    private fun sizeOf(share: Int): Float {
        require(share in SHARES)
        return share.toFloat() / WorkspaceRecords.SHARE_FACTOR
    }

    private fun panelOf(panel: PanelRecord): DockPanel? {
        require(isView(panel.view))
        return DockPanel(
            view = panel.view,
            edge = panel.edge.edge,
            isOpen = panel.state == PanelState.Open,
            isIconShown = panel.state != PanelState.Hidden,
        ).takeIf { refusal == null }
    }

    private fun windowOf(window: WindowRecord): DockWindow? {
        val place = window.place
        require(place == null || isReachable(place), SnapshotRefusal.InvalidGeometry)
        val root = rootOf(window.areas) ?: return null
        return DockWindow(root = root, place = place?.let(::placeOf))
    }

    private fun isReachable(place: PlaceRecord): Boolean {
        val isPlaced = place.x in POSITIONS && place.y in POSITIONS
        val sizes = listOfNotNull(place.width, place.height)
        return isPlaced && sizes.all { size -> size in SIZES }
    }

    private fun placeOf(place: PlaceRecord): DockPlace = DockPlace(
        x = place.x,
        y = place.y,
        width = place.width,
        height = place.height,
        isMaximized = place.isMaximized,
    )

    private fun rootOf(areas: List<AreaRecord>): DockNode? {
        val rest = ArrayDeque(areas)
        val root = nodeOf(rest = rest, depth = 0)
        require(root != null && rest.isEmpty())
        return root
    }

    private fun nodeOf(rest: ArrayDeque<AreaRecord>, depth: Int): DockNode? {
        val isGoingOn = refusal == null && depth < Limits.MAX_VIEWS
        val area = rest.takeIf { isGoingOn }?.removeFirstOrNull() ?: return null
        val split = area.split
        return when (split) {
            null -> groupOf(area)
            is SplitRecord -> splitOf(area = area, split = split, rest = rest, depth = depth)
        }
    }

    private fun splitOf(area: AreaRecord, split: SplitRecord, rest: ArrayDeque<AreaRecord>, depth: Int): DockSplit? {
        val isShared = area.shares.size in PARTS && area.views.isEmpty()
        require(isShared)
        val shares = area.shares.takeIf { isShared }.orEmpty()
        val parts = shares.mapNotNull { _ -> nodeOf(rest = rest, depth = depth + 1) }
        if (!isShared || parts.size != shares.size) return null
        return DockSplit(orientation = split.orientation, parts = parts, sizes = shares.map(::sizeOf))
    }

    private fun groupOf(area: AreaRecord): DockGroup? {
        val isWhole = area.active in area.views && area.views.all(::isView) && area.shares.isEmpty()
        return DockGroup(views = area.views, active = area.active).takeIf { isWhole }
    }

    private fun isPage(view: String): Boolean = view.startsWith(HeldView.PAGE)

    private fun isView(id: String): Boolean {
        val digits = id.removePrefix(HeldView.PAGE)
        val number = digits.toIntOrNull()?.takeIf { found -> "$found" == digits }
        val isNumbered = isPage(id) && number != null && number > 0
        return isNumbered || Names.DESTINATION.matches(id)
    }

    private companion object {
        val PARTS: IntRange = 2..Limits.MAX_VIEWS
        val SHARES: IntRange = 1..100 * WorkspaceRecords.SHARE_FACTOR
        val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT
        val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT
    }
}
