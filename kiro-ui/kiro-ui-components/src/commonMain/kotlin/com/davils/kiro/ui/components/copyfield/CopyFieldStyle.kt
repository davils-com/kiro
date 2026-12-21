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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.input.InputTextStyle
import com.davils.kiro.ui.core.style.StateColors

/**
 * The look of a [CopyField].
 *
 * @property height the minimum height of the field, which grows with the text.
 * @property shape the shape of the field.
 * @property colors the colors of the field, the value, the border and the focus ring in each state.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring.
 * @property startPadding the space between the start of the field and its content.
 * @property endPadding the space between the copy button and the end of the field.
 * @property gap the space between the label, the value and the copy button.
 * @property text the text style, cursor color and selection colors of the value.
 * @property labelStyle the text style of the label.
 * @property labelColor the color of the label.
 * @property button the look, the icons and the texts of the copy button.
 * @property disabledAlpha the opacity of a disabled field, from 0 to 1.
 * @property colorAnimation the animation of the colors when the state changes.
 * @since 1.0.0
 */
@Immutable
public class CopyFieldStyle(
    public val height: Dp,
    public val shape: Shape,
    public val colors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val startPadding: Dp,
    public val endPadding: Dp,
    public val gap: Dp,
    public val text: InputTextStyle,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val button: CopyButtonStyle,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [CopyFieldStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        startPadding: Dp = this.startPadding,
        endPadding: Dp = this.endPadding,
        gap: Dp = this.gap,
        text: InputTextStyle = this.text,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        button: CopyButtonStyle = this.button,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): CopyFieldStyle = CopyFieldStyle(
        height = height,
        shape = shape,
        colors = colors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        startPadding = startPadding,
        endPadding = endPadding,
        gap = gap,
        text = text,
        labelStyle = labelStyle,
        labelColor = labelColor,
        button = button,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is CopyFieldStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CopyFieldStyle(" +
        "height=$height, " +
        "shape=$shape, " +
        "colors=$colors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "startPadding=$startPadding, " +
        "endPadding=$endPadding, " +
        "gap=$gap, " +
        "text=$text, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "button=$button, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        shape,
        colors,
        borderWidth,
        ringWidth,
        startPadding,
        endPadding,
        gap,
        text,
        labelStyle,
        labelColor,
        button,
        disabledAlpha,
        colorAnimation,
    )
}
