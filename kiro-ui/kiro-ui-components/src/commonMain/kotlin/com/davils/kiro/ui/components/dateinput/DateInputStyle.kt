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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.StateColors

/**
 * The look and the texts of a [DateInput] and a [DateTimeInput].
 *
 * @property height the minimum height of the field, which grows with the text.
 * @property shape the shape of the field.
 * @property colors the colors of the field, the numbers, the border and the focus ring in each state.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring.
 * @property horizontalPadding the space between the start and the end of the field and its parts.
 * @property textStyle the text style of the numbers, the placeholders and the separators.
 * @property separatorColor the color of the separators between the parts.
 * @property placeholderColor the color of a part that holds no number yet.
 * @property segmentMinWidth the smallest width of a part, which grows with the text.
 * @property segmentHeight the minimum height of a part, which grows with the text.
 * @property segmentPadding the space before and after the text of a part.
 * @property segmentShape the shape of the color behind the part that has the focus.
 * @property focusColor the color behind the part that has the focus.
 * @property focusContent the color of the text of the part that has the focus.
 * @property segmentLabel the spoken name of a part.
 * @property segmentPlaceholder the text a part shows while it holds no number.
 * @property emptyLabel the spoken value of a part that holds no number.
 * @property disabledAlpha the opacity of a disabled field, from 0 to 1.
 * @property colorAnimation the animation of the colors when the state changes.
 * @since 1.0.0
 */
@Immutable
public class DateInputStyle(
    public val height: Dp,
    public val shape: Shape,
    public val colors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val horizontalPadding: Dp,
    public val textStyle: TextStyle,
    public val separatorColor: Color,
    public val placeholderColor: Color,
    public val segmentMinWidth: Dp,
    public val segmentHeight: Dp,
    public val segmentPadding: Dp,
    public val segmentShape: Shape,
    public val focusColor: Color,
    public val focusContent: Color,
    public val segmentLabel: (segment: DateSegment) -> String,
    public val segmentPlaceholder: (segment: DateSegment) -> String,
    public val emptyLabel: String,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [DateInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        horizontalPadding: Dp = this.horizontalPadding,
        textStyle: TextStyle = this.textStyle,
        separatorColor: Color = this.separatorColor,
        placeholderColor: Color = this.placeholderColor,
        segmentMinWidth: Dp = this.segmentMinWidth,
        segmentHeight: Dp = this.segmentHeight,
        segmentPadding: Dp = this.segmentPadding,
        segmentShape: Shape = this.segmentShape,
        focusColor: Color = this.focusColor,
        focusContent: Color = this.focusContent,
        segmentLabel: (segment: DateSegment) -> String = this.segmentLabel,
        segmentPlaceholder: (segment: DateSegment) -> String = this.segmentPlaceholder,
        emptyLabel: String = this.emptyLabel,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): DateInputStyle = DateInputStyle(
        height = height,
        shape = shape,
        colors = colors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        horizontalPadding = horizontalPadding,
        textStyle = textStyle,
        separatorColor = separatorColor,
        placeholderColor = placeholderColor,
        segmentMinWidth = segmentMinWidth,
        segmentHeight = segmentHeight,
        segmentPadding = segmentPadding,
        segmentShape = segmentShape,
        focusColor = focusColor,
        focusContent = focusContent,
        segmentLabel = segmentLabel,
        segmentPlaceholder = segmentPlaceholder,
        emptyLabel = emptyLabel,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is DateInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DateInputStyle(" +
        "height=$height, " +
        "shape=$shape, " +
        "colors=$colors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "horizontalPadding=$horizontalPadding, " +
        "textStyle=$textStyle, " +
        "separatorColor=$separatorColor, " +
        "placeholderColor=$placeholderColor, " +
        "segmentMinWidth=$segmentMinWidth, " +
        "segmentHeight=$segmentHeight, " +
        "segmentPadding=$segmentPadding, " +
        "segmentShape=$segmentShape, " +
        "focusColor=$focusColor, " +
        "focusContent=$focusContent, " +
        "segmentLabel=$segmentLabel, " +
        "segmentPlaceholder=$segmentPlaceholder, " +
        "emptyLabel=$emptyLabel, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        shape,
        colors,
        borderWidth,
        ringWidth,
        horizontalPadding,
        textStyle,
        separatorColor,
        placeholderColor,
        segmentMinWidth,
        segmentHeight,
        segmentPadding,
        segmentShape,
        focusColor,
        focusContent,
        segmentLabel,
        segmentPlaceholder,
        emptyLabel,
        disabledAlpha,
        colorAnimation,
    )
}
