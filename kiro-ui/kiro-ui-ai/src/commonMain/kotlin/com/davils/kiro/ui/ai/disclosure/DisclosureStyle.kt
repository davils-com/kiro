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

package com.davils.kiro.ui.ai.disclosure

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.collapsible.CollapsibleStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of the foldable block that the assistant views share: a header that shows or hides the content below it,
 * with a chevron that turns while the content is shown.
 *
 * @property chevron the icon at the end of the header that shows whether the content is shown.
 * @property chevronSize the size of the chevron, which grows with the text.
 * @property chevronTurn how many degrees the chevron turns while the content is shown.
 * @property headerColor the color of the texts and icons of the header.
 * @property headerHoverColor the color of the texts and icons of the header while the pointer is over it.
 * @property headerGap the space between the parts of the header.
 * @property headerVerticalPadding the space above and below the header.
 * @property contentGap the space between the header and the content.
 * @property focusShape the shape of the outline around the header while it has the keyboard focus.
 * @property colorAnimation the animation of the color of the header when the pointer comes or goes.
 * @property turnAnimation the animation of the chevron when the content is shown or hidden.
 * @property motion how the content enters and exits.
 * @since 1.0.0
 */
@Immutable
public class DisclosureStyle(
    public val chevron: IconGraphic,
    public val chevronSize: Dp,
    public val chevronTurn: Float,
    public val headerColor: Color,
    public val headerHoverColor: Color,
    public val headerGap: Dp,
    public val headerVerticalPadding: Dp,
    public val contentGap: Dp,
    public val focusShape: Shape,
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
        chevron: IconGraphic = this.chevron,
        chevronSize: Dp = this.chevronSize,
        chevronTurn: Float = this.chevronTurn,
        headerColor: Color = this.headerColor,
        headerHoverColor: Color = this.headerHoverColor,
        headerGap: Dp = this.headerGap,
        headerVerticalPadding: Dp = this.headerVerticalPadding,
        contentGap: Dp = this.contentGap,
        focusShape: Shape = this.focusShape,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        turnAnimation: AnimationSpec<Float> = this.turnAnimation,
        motion: CollapsibleStyle = this.motion,
    ): DisclosureStyle = DisclosureStyle(
        chevron = chevron,
        chevronSize = chevronSize,
        chevronTurn = chevronTurn,
        headerColor = headerColor,
        headerHoverColor = headerHoverColor,
        headerGap = headerGap,
        headerVerticalPadding = headerVerticalPadding,
        contentGap = contentGap,
        focusShape = focusShape,
        colorAnimation = colorAnimation,
        turnAnimation = turnAnimation,
        motion = motion,
    )

    override fun equals(other: Any?): Boolean = other is DisclosureStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DisclosureStyle(" +
        "chevron=$chevron, " +
        "chevronSize=$chevronSize, " +
        "chevronTurn=$chevronTurn, " +
        "headerColor=$headerColor, " +
        "headerHoverColor=$headerHoverColor, " +
        "headerGap=$headerGap, " +
        "headerVerticalPadding=$headerVerticalPadding, " +
        "contentGap=$contentGap, " +
        "focusShape=$focusShape, " +
        "colorAnimation=$colorAnimation, " +
        "turnAnimation=$turnAnimation, " +
        "motion=$motion)"

    private fun values(): List<Any?> = listOf(
        chevron,
        chevronSize,
        chevronTurn,
        headerColor,
        headerHoverColor,
        headerGap,
        headerVerticalPadding,
        contentGap,
        focusShape,
        colorAnimation,
        turnAnimation,
        motion,
    )
}
