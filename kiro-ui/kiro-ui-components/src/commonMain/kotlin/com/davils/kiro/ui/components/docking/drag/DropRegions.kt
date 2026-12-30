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

import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget

private const val PERCENT: Float = 100f
private const val LEAST_REACH: Float = 0.25f

internal val DockEdge.side: DockSide
    get() = when (this) {
        DockEdge.Start -> DockSide.Start
        DockEdge.End -> DockSide.End
        DockEdge.Bottom -> DockSide.Bottom
    }

internal class DropRegions(private val center: Rect, private val sides: DropSides) {
    fun of(layout: DockLayout, view: String, edges: Collection<DockEdge>): List<DropRegion> {
        val isLowerOpen = layout.panels.any { panel ->
            panel.edge == DockEdge.Bottom && panel.isOpen && panel.view != view
        }
        val lower = partOf(bounds = center, edge = DockEdge.Bottom, share = layout.shareOf(DockEdge.Bottom))
        val upper = center.copy(bottom = lower.top).takeIf { isLowerOpen } ?: center
        return edges.map { edge ->
            val room = center.takeIf { edge == DockEdge.Bottom } ?: upper
            val share = layout.shareOf(edge)
            val held = layout.panels.filter { panel -> panel.edge == edge }
            val index = held.indexOfFirst { panel -> panel.view == view }
            DropRegion(
                target = DockTarget.Stripe(edge = edge, index = index.takeIf { place -> place >= 0 }),
                bounds = partOf(bounds = room, edge = edge, share = share),
                reach = partOf(bounds = room, edge = edge, share = share.coerceAtLeast(LEAST_REACH)),
            )
        }
    }

    private fun partOf(bounds: Rect, edge: DockEdge, share: Float): Rect =
        sides.partOf(bounds = bounds, side = edge.side, share = share)

    private fun DockLayout.shareOf(edge: DockEdge): Float = edgeSizes.getValue(edge) / PERCENT
}
