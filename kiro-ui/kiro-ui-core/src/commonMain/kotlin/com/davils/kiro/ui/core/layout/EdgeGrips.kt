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

package com.davils.kiro.ui.core.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import com.davils.kiro.ui.core.layout.internal.EdgeGripElement
import com.davils.kiro.ui.core.layout.internal.EdgeGripNode
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The [EdgeGrips] of the window around the content, or `null` where no edge of a window lies over it.
 *
 * @since 1.0.0
 */
@DavilsInternal
public val LocalEdgeGrips: ProvidableCompositionLocal<EdgeGrips?> = staticCompositionLocalOf { null }

/**
 * Knows where the elements with an [edgeGrip] are, so that the edges that resize a window leave the pointer to them.
 *
 * @since 1.0.0
 */
@DavilsInternal
@Stable
public class EdgeGrips {
    private val places: SnapshotStateMap<EdgeGripNode, Rect> = mutableStateMapOf()

    /**
     * Returns the visible bounds of the elements with an [edgeGrip] in the layout that [area] belongs to. What lies in
     * a layer above that layout, such as a popup, is left out. Read it in a snapshot to follow it.
     *
     * @param area the attached place whose upper left corner the bounds are measured from.
     * @return the bounds in pixels, in no particular order.
     * @since 1.0.0
     */
    public fun within(area: LayoutCoordinates): List<Rect> {
        val root = area.findRootCoordinates()
        val origin = area.positionInRoot()
        val neighbours = places.filterKeys { grip -> grip.root === root }
        return neighbours.values.map { bounds -> bounds.translate(-origin) }
    }

    override fun toString(): String = "EdgeGrips(places=${places.size})"

    internal fun place(grip: EdgeGripNode, bounds: Rect) {
        places[grip] = bounds
    }

    internal fun remove(grip: EdgeGripNode): Rect? = places.remove(grip)
}

/**
 * Keeps the pointer for this element where the edge of a window that Kiro frames lies over it, such as for a scrollbar
 * at the end of the window. The edge still resizes the window with its outermost part. Anywhere else, and in a window
 * with the frame of the operating system, nothing changes.
 *
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.edgeGrip(): Modifier {
    val grips = LocalEdgeGrips.current ?: return this
    return this.then(EdgeGripElement(grips))
}
