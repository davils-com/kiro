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

package com.davils.kiro.ui.core.spacing

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

/**
 * The measures of a control of one size, such as a small button or a large input.
 *
 * @property height the height of the control.
 * @property padding the space between the edge of the control and its content, at its start and its end.
 * @property gap the space between the parts of the content, such as an icon and a label.
 * @property icon the size of an icon in the control.
 * @since 1.0.0
 */
@Immutable
public class ControlSize(
    public val height: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val icon: Dp,
) {
    /**
     * Returns a copy of this [ControlSize] with the given values replaced and every other value kept.
     *
     * @param height the new value of [height].
     * @param padding the new value of [padding].
     * @param gap the new value of [gap].
     * @param icon the new value of [icon].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        icon: Dp = this.icon,
    ): ControlSize = ControlSize(
        height = height,
        padding = padding,
        gap = gap,
        icon = icon,
    )

    override fun equals(other: Any?): Boolean = other is ControlSize && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ControlSize(" +
        "height=$height, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "icon=$icon)"

    private fun values(): List<Any?> = listOf(
        height,
        padding,
        gap,
        icon,
    )
}
