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

package com.davils.kiro.ui.components.rating

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the spoken text of a [Rating] and a [RatingDisplay].
 *
 * @property icon the icon of a star that is not given.
 * @property filledIcon the icon of a star that is given, drawn over [icon] as far as the score fills it.
 * @property size the size of a star, which grows with the text.
 * @property gap the space between two stars.
 * @property emptyColor the color of a star that is not given.
 * @property filledColor the color of a star that is given.
 * @property filledOutlineColor the color of the line around a star that is given.
 * @property focusShape the shape of the focus outline around the stars.
 * @property disabledAlpha the opacity of a rating that cannot be changed.
 * @property label the spoken text for a score and the highest score.
 * @since 1.0.0
 */
@Immutable
public class RatingStyle(
    public val icon: IconGraphic,
    public val filledIcon: IconGraphic,
    public val size: Dp,
    public val gap: Dp,
    public val emptyColor: Color,
    public val filledColor: Color,
    public val filledOutlineColor: Color,
    public val focusShape: Shape,
    public val disabledAlpha: Float,
    public val label: (value: Float, max: Int) -> String,
) {
    /**
     * Returns a copy of this [RatingStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        icon: IconGraphic = this.icon,
        filledIcon: IconGraphic = this.filledIcon,
        size: Dp = this.size,
        gap: Dp = this.gap,
        emptyColor: Color = this.emptyColor,
        filledColor: Color = this.filledColor,
        filledOutlineColor: Color = this.filledOutlineColor,
        focusShape: Shape = this.focusShape,
        disabledAlpha: Float = this.disabledAlpha,
        label: (value: Float, max: Int) -> String = this.label,
    ): RatingStyle = RatingStyle(
        icon = icon,
        filledIcon = filledIcon,
        size = size,
        gap = gap,
        emptyColor = emptyColor,
        filledColor = filledColor,
        filledOutlineColor = filledOutlineColor,
        focusShape = focusShape,
        disabledAlpha = disabledAlpha,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is RatingStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "RatingStyle(" +
        "icon=$icon, " +
        "filledIcon=$filledIcon, " +
        "size=$size, " +
        "gap=$gap, " +
        "emptyColor=$emptyColor, " +
        "filledColor=$filledColor, " +
        "filledOutlineColor=$filledOutlineColor, " +
        "focusShape=$focusShape, " +
        "disabledAlpha=$disabledAlpha, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        icon,
        filledIcon,
        size,
        gap,
        emptyColor,
        filledColor,
        filledOutlineColor,
        focusShape,
        disabledAlpha,
        label,
    )
}
