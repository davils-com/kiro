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

package com.davils.kiro.ui.components.editable

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.input.InputTextStyle
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the icons and the texts of an [Editable].
 *
 * @property height the minimum height of the text and of the input, which grows with the text.
 * @property horizontalPadding the space before and after the text, in both modes.
 * @property gap the space between the text and the buttons.
 * @property shape the shape of the text and of the input.
 * @property colors the colors behind and of the text while it is shown, by its state.
 * @property editColors the colors of the input while the text is edited, by its state.
 * @property borderWidth the width of the border, which takes its room in both modes.
 * @property ringWidth the width of the focus ring.
 * @property text the text style in both modes, the color of the placeholder, the cursor and the selection.
 * @property button the look of the buttons that start, keep and drop an edit.
 * @property editIcon the icon of the button that starts editing.
 * @property submitIcon the icon of the button that keeps what was typed.
 * @property cancelIcon the icon of the button that drops what was typed.
 * @property editLabel the spoken label of the button that starts editing, and the name of an empty text without a
 * placeholder.
 * @property submitLabel the spoken label of the button that keeps what was typed.
 * @property cancelLabel the spoken label of the button that drops what was typed.
 * @property disabledAlpha the opacity of a text that cannot be edited, from 0 to 1.
 * @property colorAnimation the animation of the colors when the state changes.
 * @since 1.0.0
 */
@Immutable
public class EditableStyle(
    public val height: Dp,
    public val horizontalPadding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val colors: StateColors,
    public val editColors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val text: InputTextStyle,
    public val button: ButtonStyle,
    public val editIcon: IconGraphic,
    public val submitIcon: IconGraphic,
    public val cancelIcon: IconGraphic,
    public val editLabel: String,
    public val submitLabel: String,
    public val cancelLabel: String,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [EditableStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        horizontalPadding: Dp = this.horizontalPadding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        editColors: StateColors = this.editColors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        text: InputTextStyle = this.text,
        button: ButtonStyle = this.button,
        editIcon: IconGraphic = this.editIcon,
        submitIcon: IconGraphic = this.submitIcon,
        cancelIcon: IconGraphic = this.cancelIcon,
        editLabel: String = this.editLabel,
        submitLabel: String = this.submitLabel,
        cancelLabel: String = this.cancelLabel,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): EditableStyle = EditableStyle(
        height = height,
        horizontalPadding = horizontalPadding,
        gap = gap,
        shape = shape,
        colors = colors,
        editColors = editColors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        text = text,
        button = button,
        editIcon = editIcon,
        submitIcon = submitIcon,
        cancelIcon = cancelIcon,
        editLabel = editLabel,
        submitLabel = submitLabel,
        cancelLabel = cancelLabel,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is EditableStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "EditableStyle(" +
        "height=$height, " +
        "horizontalPadding=$horizontalPadding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "colors=$colors, " +
        "editColors=$editColors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "text=$text, " +
        "button=$button, " +
        "editIcon=$editIcon, " +
        "submitIcon=$submitIcon, " +
        "cancelIcon=$cancelIcon, " +
        "editLabel=$editLabel, " +
        "submitLabel=$submitLabel, " +
        "cancelLabel=$cancelLabel, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        horizontalPadding,
        gap,
        shape,
        colors,
        editColors,
        borderWidth,
        ringWidth,
        text,
        button,
        editIcon,
        submitIcon,
        cancelIcon,
        editLabel,
        submitLabel,
        cancelLabel,
        disabledAlpha,
        colorAnimation,
    )
}
