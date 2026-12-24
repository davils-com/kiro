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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Where a view lies in its window, in points from the upper left corner of what the window shows.
 *
 * @property left the left edge.
 * @property top the upper edge.
 * @property width the width.
 * @property height the height.
 * @since 1.0.0
 */
@DavilsInternal
public class ViewBounds(
    public val left: Double,
    public val top: Double,
    public val width: Double,
    public val height: Double,
) {
    override fun equals(other: Any?): Boolean = other is ViewBounds && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ViewBounds(left=$left, top=$top, width=$width, height=$height)"

    internal fun within(room: ViewBounds): ViewBounds {
        val start = left.coerceIn(minimumValue = 0.0, maximumValue = room.width)
        val head = top.coerceIn(minimumValue = 0.0, maximumValue = room.height)
        val end = (left + width).coerceIn(minimumValue = start, maximumValue = room.width)
        val foot = (top + height).coerceIn(minimumValue = head, maximumValue = room.height)
        return ViewBounds(left = start, top = head, width = end - start, height = foot - head)
    }

    private fun values(): List<Any?> = listOf(left, top, width, height)
}
