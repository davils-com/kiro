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

internal class DropRow(
    val bounds: Rect,
    private val items: List<Rect>,
    private val isVertical: Boolean,
    private val isReversed: Boolean = false,
) {
    fun indexAt(position: Offset): Int = items.count { item -> isAfter(position = position, item = item) }

    fun lineAt(index: Int): Rect {
        val next = items.getOrNull(index)
        val last = items.lastOrNull()
        val edge = next?.let(::startOf) ?: last?.let(::endOf) ?: startOf(bounds)
        if (isVertical) return Rect(left = bounds.left, top = edge, right = bounds.right, bottom = edge)
        return Rect(left = edge, top = bounds.top, right = edge, bottom = bounds.bottom)
    }

    private fun isAfter(position: Offset, item: Rect): Boolean {
        if (isVertical) return position.y > item.center.y
        val isRight = position.x > item.center.x
        return isRight != isReversed
    }

    private fun startOf(item: Rect): Float {
        if (isVertical) return item.top
        return item.right.takeIf { isReversed } ?: item.left
    }

    private fun endOf(item: Rect): Float {
        if (isVertical) return item.bottom
        return item.left.takeIf { isReversed } ?: item.right
    }
}
