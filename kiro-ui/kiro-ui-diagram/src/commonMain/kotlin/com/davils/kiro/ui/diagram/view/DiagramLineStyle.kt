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

package com.davils.kiro.ui.diagram.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * The look of the links of a diagram.
 *
 * @property color the color of the lines and their ends.
 * @property width the width of a line; a thick link is twice as wide.
 * @property labelColor the color of the text at a link.
 * @property labelFill the color behind the text at a link.
 * @since 1.0.0
 */
@Immutable
public class DiagramLineStyle(
    public val color: Color,
    public val width: Dp,
    public val labelColor: Color,
    public val labelFill: Color,
) {
    /**
     * Returns a copy of this [DiagramLineStyle] with the given values replaced and every other value kept.
     *
     * @param color the new value of [color].
     * @param width the new value of [width].
     * @param labelColor the new value of [labelColor].
     * @param labelFill the new value of [labelFill].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        color: Color = this.color,
        width: Dp = this.width,
        labelColor: Color = this.labelColor,
        labelFill: Color = this.labelFill,
    ): DiagramLineStyle = DiagramLineStyle(
        color = color,
        width = width,
        labelColor = labelColor,
        labelFill = labelFill,
    )

    override fun equals(other: Any?): Boolean = other is DiagramLineStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DiagramLineStyle(" +
        "color=$color, " +
        "width=$width, " +
        "labelColor=$labelColor, " +
        "labelFill=$labelFill)"

    private fun values(): List<Any?> = listOf(
        color,
        width,
        labelColor,
        labelFill,
    )
}
