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

package com.davils.kiro.ui.components.steps

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of [Steps].
 *
 * @property indicatorSize the width and height of the indicator of a step, which grows with the text.
 * @property indicatorShape the shape of the indicator.
 * @property indicatorBorder the width of the border of the indicator.
 * @property indicatorTextStyle the text style of the number in the indicator.
 * @property iconSize the size of the icon in the indicator.
 * @property completedIcon the icon in the indicator of a step that is done.
 * @property completed the colors of the indicator of a step that is done, by its state.
 * @property current the colors of the indicator of the current step, by its state.
 * @property upcoming the colors of the indicator of a step that was not reached yet, by its state.
 * @property gap the space between the indicator and the texts of a step.
 * @property titleStyle the text style of the title of a step.
 * @property titleColor the color of the title of a step that is done and of the current step.
 * @property upcomingTitleColor the color of the title of a step that was not reached yet.
 * @property descriptionStyle the text style of the description of a step.
 * @property descriptionColor the color of the description of a step.
 * @property triggerShape the shape of the hover color and of the focus outline of a step that can be chosen.
 * @property triggerPadding the space between the edge of a step and its indicator and texts.
 * @property hoverColor the color behind a step that can be chosen while the pointer is over it.
 * @property outline the outline around the step the keyboard is on.
 * @property separatorThickness the thickness of the line between two steps.
 * @property separatorLength the smallest length of the line between two steps.
 * @property separatorGap the space between the line and the steps it joins.
 * @property separatorColor the color of the line after a step that is not done.
 * @property completedSeparatorColor the color of the line after a step that is done.
 * @property contentGap the space between the steps and the content of the current step.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of a step that cannot be chosen.
 * @property number writes the number of a step, counted from one, as the text of its indicator.
 * @property positionLabel the spoken place of a step: its number and the number of steps.
 * @property completedLabel the spoken state of a step that is done.
 * @property currentLabel the spoken state of the current step.
 * @property upcomingLabel the spoken state of a step that was not reached yet.
 * @since 1.0.0
 */
@Immutable
public class StepsStyle(
    public val indicatorSize: Dp,
    public val indicatorShape: Shape,
    public val indicatorBorder: Dp,
    public val indicatorTextStyle: TextStyle,
    public val iconSize: Dp,
    public val completedIcon: IconGraphic,
    public val completed: StateColors,
    public val current: StateColors,
    public val upcoming: StateColors,
    public val gap: Dp,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val upcomingTitleColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val triggerShape: Shape,
    public val triggerPadding: Dp,
    public val hoverColor: Color,
    public val outline: Border,
    public val separatorThickness: Dp,
    public val separatorLength: Dp,
    public val separatorGap: Dp,
    public val separatorColor: Color,
    public val completedSeparatorColor: Color,
    public val contentGap: Dp,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
    public val number: (step: Int) -> String,
    public val positionLabel: (position: Int, count: Int) -> String,
    public val completedLabel: String,
    public val currentLabel: String,
    public val upcomingLabel: String,
) {
    /**
     * Returns a copy of this [StepsStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        indicatorSize: Dp = this.indicatorSize,
        indicatorShape: Shape = this.indicatorShape,
        indicatorBorder: Dp = this.indicatorBorder,
        indicatorTextStyle: TextStyle = this.indicatorTextStyle,
        iconSize: Dp = this.iconSize,
        completedIcon: IconGraphic = this.completedIcon,
        completed: StateColors = this.completed,
        current: StateColors = this.current,
        upcoming: StateColors = this.upcoming,
        gap: Dp = this.gap,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        upcomingTitleColor: Color = this.upcomingTitleColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        triggerShape: Shape = this.triggerShape,
        triggerPadding: Dp = this.triggerPadding,
        hoverColor: Color = this.hoverColor,
        outline: Border = this.outline,
        separatorThickness: Dp = this.separatorThickness,
        separatorLength: Dp = this.separatorLength,
        separatorGap: Dp = this.separatorGap,
        separatorColor: Color = this.separatorColor,
        completedSeparatorColor: Color = this.completedSeparatorColor,
        contentGap: Dp = this.contentGap,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
        number: (step: Int) -> String = this.number,
        positionLabel: (position: Int, count: Int) -> String = this.positionLabel,
        completedLabel: String = this.completedLabel,
        currentLabel: String = this.currentLabel,
        upcomingLabel: String = this.upcomingLabel,
    ): StepsStyle = StepsStyle(
        indicatorSize = indicatorSize,
        indicatorShape = indicatorShape,
        indicatorBorder = indicatorBorder,
        indicatorTextStyle = indicatorTextStyle,
        iconSize = iconSize,
        completedIcon = completedIcon,
        completed = completed,
        current = current,
        upcoming = upcoming,
        gap = gap,
        titleStyle = titleStyle,
        titleColor = titleColor,
        upcomingTitleColor = upcomingTitleColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        triggerShape = triggerShape,
        triggerPadding = triggerPadding,
        hoverColor = hoverColor,
        outline = outline,
        separatorThickness = separatorThickness,
        separatorLength = separatorLength,
        separatorGap = separatorGap,
        separatorColor = separatorColor,
        completedSeparatorColor = completedSeparatorColor,
        contentGap = contentGap,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
        number = number,
        positionLabel = positionLabel,
        completedLabel = completedLabel,
        currentLabel = currentLabel,
        upcomingLabel = upcomingLabel,
    )

    override fun equals(other: Any?): Boolean = other is StepsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StepsStyle(" +
        "indicatorSize=$indicatorSize, " +
        "indicatorShape=$indicatorShape, " +
        "indicatorBorder=$indicatorBorder, " +
        "indicatorTextStyle=$indicatorTextStyle, " +
        "iconSize=$iconSize, " +
        "completedIcon=$completedIcon, " +
        "completed=$completed, " +
        "current=$current, " +
        "upcoming=$upcoming, " +
        "gap=$gap, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "upcomingTitleColor=$upcomingTitleColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "triggerShape=$triggerShape, " +
        "triggerPadding=$triggerPadding, " +
        "hoverColor=$hoverColor, " +
        "outline=$outline, " +
        "separatorThickness=$separatorThickness, " +
        "separatorLength=$separatorLength, " +
        "separatorGap=$separatorGap, " +
        "separatorColor=$separatorColor, " +
        "completedSeparatorColor=$completedSeparatorColor, " +
        "contentGap=$contentGap, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha, " +
        "number=$number, " +
        "positionLabel=$positionLabel, " +
        "completedLabel=$completedLabel, " +
        "currentLabel=$currentLabel, " +
        "upcomingLabel=$upcomingLabel)"

    private fun values(): List<Any?> = listOf(
        indicatorSize,
        indicatorShape,
        indicatorBorder,
        indicatorTextStyle,
        iconSize,
        completedIcon,
        completed,
        current,
        upcoming,
        gap,
        titleStyle,
        titleColor,
        upcomingTitleColor,
        descriptionStyle,
        descriptionColor,
        triggerShape,
        triggerPadding,
        hoverColor,
        outline,
        separatorThickness,
        separatorLength,
        separatorGap,
        separatorColor,
        completedSeparatorColor,
        contentGap,
        colorAnimation,
        disabledAlpha,
        number,
        positionLabel,
        completedLabel,
        currentLabel,
        upcomingLabel,
    )
}
