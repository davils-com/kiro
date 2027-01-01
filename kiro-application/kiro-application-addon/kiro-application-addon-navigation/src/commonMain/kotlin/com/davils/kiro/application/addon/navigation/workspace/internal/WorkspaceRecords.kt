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

import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.EdgeRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelState
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PlaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.SplitRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kore.core.outcome.Outcome
import kotlin.math.roundToInt

internal object WorkspaceRecords {
    const val SHARE_FACTOR: Int = 100

    val RULES: DockRules = DockRules(isToolTabbed = true, isWindowShared = true)

    fun recordOf(snapshot: WorkspaceSnapshot): WorkspaceRecord {
        val layout = snapshot.layout
        return WorkspaceRecord(
            views = snapshot.views.map(::recordOf),
            homes = layout.homes.mapValues { [_, edge] -> EdgeRecord.of(edge) },
            edges = layout.edgeSizes.map { [edge, size] -> EdgeRecord.of(edge) to shareOf(hundredthsOf(size)) }.toMap(),
            panels = layout.panels.map(::recordOf),
            main = layout.root?.let(::areasOf).orEmpty(),
            windows = layout.windows.map { window ->
                WindowRecord(place = window.place?.let(::recordOf), areas = areasOf(window.root))
            },
        )
    }

    fun snapshotOf(record: WorkspaceRecord): Outcome<WorkspaceSnapshot, SnapshotRefusal> =
        WorkspaceChecks(record).snapshot()

    private fun recordOf(view: ViewSnapshot): ViewRecord =
        ViewRecord(id = view.id, name = view.name, links = view.links.map { link -> link.text })

    private fun recordOf(panel: DockPanel): PanelRecord {
        val closed = PanelState.Closed.takeIf { panel.isIconShown } ?: PanelState.Hidden
        val state = PanelState.Open.takeIf { panel.isOpen } ?: closed
        return PanelRecord(view = panel.view, edge = EdgeRecord.of(panel.edge), state = state)
    }

    private fun recordOf(place: DockPlace): PlaceRecord = PlaceRecord(
        x = place.x,
        y = place.y,
        width = place.width,
        height = place.height,
        isMaximized = place.isMaximized,
    )

    private fun areasOf(node: DockNode): List<AreaRecord> = when (node) {
        is DockGroup -> {
            listOf(AreaRecord(views = node.views, active = node.active))
        }

        is DockSplit -> {
            val split = AreaRecord(split = SplitRecord.of(node.orientation), shares = sharesOf(node.sizes))
            listOf(split) + node.parts.flatMap(::areasOf)
        }
    }

    private fun sharesOf(sizes: List<Float>): List<Int> {
        val ends = sizes.runningFold(0f) { sum, size -> sum + size }
        val rounded = ends.map { end -> hundredthsOf(end) }
        return rounded.zipWithNext { start, end -> shareOf(end - start) }
    }

    private fun hundredthsOf(size: Float): Int {
        val share = size * SHARE_FACTOR
        return share.roundToInt()
    }

    private fun shareOf(hundredths: Int): Int = hundredths.coerceAtLeast(1)
}
