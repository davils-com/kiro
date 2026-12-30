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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget

private const val EDGE_SHARE: Float = 0.25f
private const val HALF: Float = 0.5f
private const val THIRD: Float = 0.33f

internal class DropZones(
    private val main: Rect,
    private val stripes: List<DropStripe>,
    private val groups: List<DropGroup>,
    private val panels: List<DropPanel>,
    private val regions: List<DropRegion> = emptyList(),
    private val sides: DropSides,
    private val rim: Float,
    private val window: Int?,
) {
    fun spotAt(position: Offset): DropSpot? {
        val isAtTop = position.y - main.top < rim
        val tab = tabSpot(position)
        return stripeSpot(position = position, isShown = true)
            ?: tab?.takeUnless { isAtTop }
            ?: stripeSpot(position = position, isShown = false)
            ?: rimSpot(position)
            ?: tab
            ?: bodySpot(position)
            ?: panelSpot(position)
            ?: regionSpot(position)
            ?: emptySpot(position)
    }

    private fun stripeSpot(position: Offset, isShown: Boolean): DropSpot? {
        val offered = stripes.filter { found -> found.isShown == isShown }
        val stripe = offered.firstOrNull { found -> position in found.row.bounds } ?: return null
        val index = stripe.row.indexAt(position)
        return DropSpot(
            target = DockTarget.Stripe(edge = stripe.edge, index = stripe.placeOf(index)),
            bounds = stripe.row.bounds,
            line = stripe.row.lineAt(index),
        )
    }

    private fun rimSpot(position: Offset): DropSpot? {
        val isOffered = position in main && groups.isNotEmpty()
        val distances = sides.distancesOf(position = position, bounds = main)
        val nearest = distances.minByOrNull { [_, distance] -> distance }
        val near = nearest?.takeIf { [_, distance] -> isOffered && distance < rim }
        return near?.let { [side, _] ->
            DropSpot(
                target = DockTarget.Rim(side = side, window = window),
                bounds = sides.partOf(bounds = main, side = side, share = THIRD),
            )
        }
    }

    private fun tabSpot(position: Offset): DropSpot? {
        val group = groups.firstOrNull { found -> position in found.tabs.bounds } ?: return null
        val index = group.tabs.indexAt(position)
        return DropSpot(
            target = DockTarget.Tab(group = group.id, index = index),
            bounds = group.tabs.bounds,
            line = group.tabs.lineAt(index),
        )
    }

    private fun bodySpot(position: Offset): DropSpot? {
        val group = groups.firstOrNull { found -> position in found.body } ?: return null
        val side = sideAt(position = position, bounds = group.body)
        val beside = side?.let { found ->
            DropSpot(
                target = DockTarget.Beside(group = group.id, side = found),
                bounds = sides.partOf(bounds = group.body, side = found, share = HALF),
            )
        }
        return beside ?: DropSpot(target = DockTarget.Tab(group = group.id), bounds = group.body)
    }

    private fun sideAt(position: Offset, bounds: Rect): DockSide? {
        val shares = sides.distancesOf(position = position, bounds = bounds).mapValues { [side, distance] ->
            distance / lengthOf(side = side, bounds = bounds)
        }
        val nearest = shares.minByOrNull { [_, share] -> share }
        return nearest?.takeIf { [_, share] -> share < EDGE_SHARE }?.key
    }

    private fun lengthOf(side: DockSide, bounds: Rect): Float = when (side) {
        DockSide.Start, DockSide.End -> bounds.width
        DockSide.Top, DockSide.Bottom -> bounds.height
    }

    private fun panelSpot(position: Offset): DropSpot? {
        val panel = panels.firstOrNull { found -> position in found.bounds }
        return panel?.let { found ->
            DropSpot(target = DockTarget.Stripe(edge = found.edge, index = found.index), bounds = found.bounds)
        }
    }

    private fun regionSpot(position: Offset): DropSpot? {
        val near = regions.filter { found -> position in found.reach }
        val nearest = near.minByOrNull { found ->
            val side = found.target.edge.side
            val distances = sides.distancesOf(position = position, bounds = found.reach)
            distances.getValue(side) / lengthOf(side = side, bounds = found.reach)
        }
        return nearest?.let { found -> DropSpot(target = found.target, bounds = found.bounds, isOpened = true) }
    }

    private fun emptySpot(position: Offset): DropSpot? {
        val isEmpty = groups.isEmpty() && position in main
        return DropSpot(target = DockTarget.Tab(), bounds = main).takeIf { isEmpty }
    }
}
