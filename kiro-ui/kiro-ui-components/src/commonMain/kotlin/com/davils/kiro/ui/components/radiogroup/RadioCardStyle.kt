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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.StateColors

/**
 * How a [RadioGroupCard] looks: its shape, its colors, its spacing and its texts.
 *
 * @property shape the shape of the card.
 * @property colors the colors of a card that is not selected, in each interaction state.
 * @property checkedColors the colors of the selected card, in each interaction state.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring around the card.
 * @property padding the space between the border and the content.
 * @property gap the space between the picture and the texts.
 * @property textGap the space between the title and the description.
 * @property titleStyle the style of the title.
 * @property descriptionStyle the style of the description.
 * @property descriptionColor the color of the description.
 * @property iconSize the size of an icon in the place of the picture.
 * @property iconColor the color of an icon on a card that is not selected.
 * @property checkedIconColor the color of an icon on the selected card.
 * @property disabledAlpha the alpha of a disabled card.
 * @property colorAnimation the animation of the colors when the selection or the interaction state changes.
 * @since 1.0.0
 */
@Immutable
public class RadioCardStyle(
    public val shape: Shape,
    public val colors: StateColors,
    public val checkedColors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val textGap: Dp,
    public val titleStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val checkedIconColor: Color,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [RadioCardStyle] with the given values replaced and every other value kept.
     *
     * @param shape the new value of [shape].
     * @param colors the new value of [colors].
     * @param checkedColors the new value of [checkedColors].
     * @param borderWidth the new value of [borderWidth].
     * @param ringWidth the new value of [ringWidth].
     * @param padding the new value of [padding].
     * @param gap the new value of [gap].
     * @param textGap the new value of [textGap].
     * @param titleStyle the new value of [titleStyle].
     * @param descriptionStyle the new value of [descriptionStyle].
     * @param descriptionColor the new value of [descriptionColor].
     * @param iconSize the new value of [iconSize].
     * @param iconColor the new value of [iconColor].
     * @param checkedIconColor the new value of [checkedIconColor].
     * @param disabledAlpha the new value of [disabledAlpha].
     * @param colorAnimation the new value of [colorAnimation].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        checkedColors: StateColors = this.checkedColors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        textGap: Dp = this.textGap,
        titleStyle: TextStyle = this.titleStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        checkedIconColor: Color = this.checkedIconColor,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): RadioCardStyle = RadioCardStyle(
        shape = shape,
        colors = colors,
        checkedColors = checkedColors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        padding = padding,
        gap = gap,
        textGap = textGap,
        titleStyle = titleStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        iconSize = iconSize,
        iconColor = iconColor,
        checkedIconColor = checkedIconColor,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is RadioCardStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "RadioCardStyle(" +
        "shape=$shape, " +
        "colors=$colors, " +
        "checkedColors=$checkedColors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "textGap=$textGap, " +
        "titleStyle=$titleStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "checkedIconColor=$checkedIconColor, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        shape,
        colors,
        checkedColors,
        borderWidth,
        ringWidth,
        padding,
        gap,
        textGap,
        titleStyle,
        descriptionStyle,
        descriptionColor,
        iconSize,
        iconColor,
        checkedIconColor,
        disabledAlpha,
        colorAnimation,
    )
}
