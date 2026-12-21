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

package com.davils.kiro.ui.ai.plan

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of a [Plan].
 *
 * @property disclosure the look of the header that shows or hides the steps and of the motion of the steps.
 * @property container the color of the card.
 * @property border the width and color of the border of the card.
 * @property shape the shape of the card.
 * @property padding the space between the border of the card and its content.
 * @property icon the icon in front of the title.
 * @property iconSize the size of the icon, which grows with the text.
 * @property titleStyle the text style of the title.
 * @property descriptionStyle the text style of the description.
 * @property descriptionColor the color of the description.
 * @property stepStyle the text style of a step and its number.
 * @property stepColor the color of a step.
 * @property numberColor the color of the number in front of a step.
 * @property stepNumber the text of the number in front of a step, counted from one.
 * @property stepGap the space between two steps.
 * @property numberGap the space between the number of a step and its text.
 * @property indent the space in front of the steps, which lines them up with the title.
 * @property footerGap the space above the footer and between its actions.
 * @property shimmerColor the color the title and the steps turn to and back from while the plan streams.
 * @property shimmerPeriod how long the texts take to turn to the shimmer color.
 * @property shimmerEasing the easing of the turn to the shimmer color.
 * @property isShimmering whether the texts change their color while the plan streams; `false` keeps them still.
 * @since 1.0.0
 */
@Immutable
public class PlanStyle(
    public val disclosure: DisclosureStyle,
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val titleStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val stepStyle: TextStyle,
    public val stepColor: Color,
    public val numberColor: Color,
    public val stepNumber: (number: Int) -> String,
    public val stepGap: Dp,
    public val numberGap: Dp,
    public val indent: Dp,
    public val footerGap: Dp,
    public val shimmerColor: Color,
    public val shimmerPeriod: Duration,
    public val shimmerEasing: Easing,
    public val isShimmering: Boolean,
) {
    /**
     * Returns a copy of this [PlanStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        titleStyle: TextStyle = this.titleStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        stepStyle: TextStyle = this.stepStyle,
        stepColor: Color = this.stepColor,
        numberColor: Color = this.numberColor,
        stepNumber: (number: Int) -> String = this.stepNumber,
        stepGap: Dp = this.stepGap,
        numberGap: Dp = this.numberGap,
        indent: Dp = this.indent,
        footerGap: Dp = this.footerGap,
        shimmerColor: Color = this.shimmerColor,
        shimmerPeriod: Duration = this.shimmerPeriod,
        shimmerEasing: Easing = this.shimmerEasing,
        isShimmering: Boolean = this.isShimmering,
    ): PlanStyle = PlanStyle(
        disclosure = disclosure,
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        icon = icon,
        iconSize = iconSize,
        titleStyle = titleStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        stepStyle = stepStyle,
        stepColor = stepColor,
        numberColor = numberColor,
        stepNumber = stepNumber,
        stepGap = stepGap,
        numberGap = numberGap,
        indent = indent,
        footerGap = footerGap,
        shimmerColor = shimmerColor,
        shimmerPeriod = shimmerPeriod,
        shimmerEasing = shimmerEasing,
        isShimmering = isShimmering,
    )

    override fun equals(other: Any?): Boolean = other is PlanStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PlanStyle(" +
        "disclosure=$disclosure, " +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "titleStyle=$titleStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "stepStyle=$stepStyle, " +
        "stepColor=$stepColor, " +
        "numberColor=$numberColor, " +
        "stepNumber=$stepNumber, " +
        "stepGap=$stepGap, " +
        "numberGap=$numberGap, " +
        "indent=$indent, " +
        "footerGap=$footerGap, " +
        "shimmerColor=$shimmerColor, " +
        "shimmerPeriod=$shimmerPeriod, " +
        "shimmerEasing=$shimmerEasing, " +
        "isShimmering=$isShimmering)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        container,
        border,
        shape,
        padding,
        icon,
        iconSize,
        titleStyle,
        descriptionStyle,
        descriptionColor,
        stepStyle,
        stepColor,
        numberColor,
        stepNumber,
        stepGap,
        numberGap,
        indent,
        footerGap,
        shimmerColor,
        shimmerPeriod,
        shimmerEasing,
        isShimmering,
    )
}
