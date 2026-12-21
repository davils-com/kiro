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

package com.davils.kiro.ui.code.disclosure

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.collapsible.CollapsibleStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of the rows that show and hide a part of a developer view, such as the files of a commit or the frames of a
 * stack trace.
 *
 * @property shape the shape of the row.
 * @property minHeight the least height of the row, which grows with its text.
 * @property padding the padding inside the row.
 * @property gap the space between the chevron and the content of the row.
 * @property container the background color of the row at rest.
 * @property hover the background color of the row while the pointer is over it.
 * @property pressed the background color of the row while it is held down.
 * @property focusColor the color of the outline while the row shows the keyboard focus.
 * @property focusWidth the width of the outline while the row shows the keyboard focus.
 * @property chevron the icon that points down while the part is shown and to the side while it is hidden.
 * @property chevronSize the size of the chevron.
 * @property chevronColor the color of the chevron.
 * @property colorAnimation the animation of the background color.
 * @property turnAnimation the animation of the chevron when the part is shown or hidden.
 * @property motion the transitions with which the part enters and exits.
 * @since 1.0.0
 */
@Immutable
public class DisclosureStyle(
    public val shape: Shape,
    public val minHeight: Dp,
    public val padding: PaddingValues,
    public val gap: Dp,
    public val container: Color,
    public val hover: Color,
    public val pressed: Color,
    public val focusColor: Color,
    public val focusWidth: Dp,
    public val chevron: IconGraphic,
    public val chevronSize: Dp,
    public val chevronColor: Color,
    public val colorAnimation: AnimationSpec<Color>,
    public val turnAnimation: AnimationSpec<Float>,
    public val motion: CollapsibleStyle,
) {
    /**
     * Returns a copy of this [DisclosureStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        minHeight: Dp = this.minHeight,
        padding: PaddingValues = this.padding,
        gap: Dp = this.gap,
        container: Color = this.container,
        hover: Color = this.hover,
        pressed: Color = this.pressed,
        focusColor: Color = this.focusColor,
        focusWidth: Dp = this.focusWidth,
        chevron: IconGraphic = this.chevron,
        chevronSize: Dp = this.chevronSize,
        chevronColor: Color = this.chevronColor,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        turnAnimation: AnimationSpec<Float> = this.turnAnimation,
        motion: CollapsibleStyle = this.motion,
    ): DisclosureStyle = DisclosureStyle(
        shape = shape,
        minHeight = minHeight,
        padding = padding,
        gap = gap,
        container = container,
        hover = hover,
        pressed = pressed,
        focusColor = focusColor,
        focusWidth = focusWidth,
        chevron = chevron,
        chevronSize = chevronSize,
        chevronColor = chevronColor,
        colorAnimation = colorAnimation,
        turnAnimation = turnAnimation,
        motion = motion,
    )

    override fun equals(other: Any?): Boolean = other is DisclosureStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DisclosureStyle(" +
        "shape=$shape, " +
        "minHeight=$minHeight, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "container=$container, " +
        "hover=$hover, " +
        "pressed=$pressed, " +
        "focusColor=$focusColor, " +
        "focusWidth=$focusWidth, " +
        "chevron=$chevron, " +
        "chevronSize=$chevronSize, " +
        "chevronColor=$chevronColor, " +
        "colorAnimation=$colorAnimation, " +
        "turnAnimation=$turnAnimation, " +
        "motion=$motion)"

    private fun values(): List<Any?> = listOf(
        shape,
        minHeight,
        padding,
        gap,
        container,
        hover,
        pressed,
        focusColor,
        focusWidth,
        chevron,
        chevronSize,
        chevronColor,
        colorAnimation,
        turnAnimation,
        motion,
    )
}
