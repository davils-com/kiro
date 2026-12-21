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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.runtime.Immutable

/**
 * A point an [AnimatedCursor] travels to, given as fractions of the width and the height of its area, so that the
 * script fits every size of the area.
 *
 * @property x the horizontal place, from `0` at the left edge to `1` at the right edge.
 * @property y the vertical place, from `0` at the top edge to `1` at the bottom edge.
 * @property isClick whether the cursor clicks when it arrives.
 * @property label the label the cursor shows on its way to this stop and while it rests there, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class CursorStop(
    public val x: Float,
    public val y: Float,
    public val isClick: Boolean = false,
    public val label: String? = null,
) {
    /**
     * Returns a copy of this [CursorStop] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        x: Float = this.x,
        y: Float = this.y,
        isClick: Boolean = this.isClick,
        label: String? = this.label,
    ): CursorStop = CursorStop(x = x, y = y, isClick = isClick, label = label)

    override fun equals(other: Any?): Boolean = other is CursorStop && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CursorStop(x=$x, y=$y, isClick=$isClick, label=${label ?: "null"})"

    private fun values(): List<Any?> = listOf(x, y, isClick, label)
}
