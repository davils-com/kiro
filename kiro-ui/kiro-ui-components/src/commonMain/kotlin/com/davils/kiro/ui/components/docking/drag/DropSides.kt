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

internal class DropSides(private val isReversed: Boolean) {
    fun distancesOf(position: Offset, bounds: Rect): Map<DockSide, Float> {
        val left = position.x - bounds.left
        val right = bounds.right - position.x
        return mapOf(
            DockSide.Start to (right.takeIf { isReversed } ?: left),
            DockSide.End to (left.takeIf { isReversed } ?: right),
            DockSide.Top to position.y - bounds.top,
            DockSide.Bottom to bounds.bottom - position.y,
        )
    }

    fun partOf(bounds: Rect, side: DockSide, share: Float): Rect {
        val width = bounds.width * share
        val height = bounds.height * share
        val isLeft = side.isBefore != isReversed
        return when (side) {
            DockSide.Start, DockSide.End -> besideOf(bounds = bounds, isLeft = isLeft, width = width)
            DockSide.Top -> bounds.copy(bottom = bounds.top + height)
            DockSide.Bottom -> bounds.copy(top = bounds.bottom - height)
        }
    }

    private fun besideOf(bounds: Rect, isLeft: Boolean, width: Float): Rect {
        if (isLeft) return bounds.copy(right = bounds.left + width)
        return bounds.copy(left = bounds.right - width)
    }
}
