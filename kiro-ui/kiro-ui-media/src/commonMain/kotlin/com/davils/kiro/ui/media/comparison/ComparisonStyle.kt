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

package com.davils.kiro.ui.media.comparison

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a [Comparison] and the texts it speaks.
 *
 * @property shape the shape of the comparison, which clips both contents.
 * @property border the border around the comparison.
 * @property dividerWidth the width of the line between the two contents.
 * @property dividerColor the color of the line between the two contents.
 * @property handleSize the width and the height of the handle on the line.
 * @property handleShape the shape of the handle.
 * @property handleContainer the color of the handle at rest.
 * @property handleActiveContainer the color of the handle while the comparison is hovered, dragged or focused.
 * @property handleContent the color of the icon of the handle at rest.
 * @property handleActiveContent the color of the icon of the handle while the comparison is active.
 * @property handleBorder the border of the handle.
 * @property handleIcon the icon on the handle.
 * @property iconSize the size of the icon on the handle.
 * @property focusRing the ring around the comparison while the keyboard is on it.
 * @property colorAnimation how the colors of the handle change.
 * @property step how far an arrow key moves the line, as a fraction of the width.
 * @property largeStep how far an arrow key with shift or a page key moves the line, as a fraction of the width.
 * @property label the spoken name of the comparison.
 * @property valueText the spoken position of the line, from the percent of the width that shows the first content.
 * @since 1.0.0
 */
@Immutable
public class ComparisonStyle(
    public val shape: Shape,
    public val border: Border,
    public val dividerWidth: Dp,
    public val dividerColor: Color,
    public val handleSize: Dp,
    public val handleShape: Shape,
    public val handleContainer: Color,
    public val handleActiveContainer: Color,
    public val handleContent: Color,
    public val handleActiveContent: Color,
    public val handleBorder: Border,
    public val handleIcon: IconGraphic,
    public val iconSize: Dp,
    public val focusRing: Border,
    public val colorAnimation: AnimationSpec<Color>,
    public val step: Float,
    public val largeStep: Float,
    public val label: String,
    public val valueText: (percent: Int) -> String,
) {
    /**
     * Returns a copy of this [ComparisonStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        border: Border = this.border,
        dividerWidth: Dp = this.dividerWidth,
        dividerColor: Color = this.dividerColor,
        handleSize: Dp = this.handleSize,
        handleShape: Shape = this.handleShape,
        handleContainer: Color = this.handleContainer,
        handleActiveContainer: Color = this.handleActiveContainer,
        handleContent: Color = this.handleContent,
        handleActiveContent: Color = this.handleActiveContent,
        handleBorder: Border = this.handleBorder,
        handleIcon: IconGraphic = this.handleIcon,
        iconSize: Dp = this.iconSize,
        focusRing: Border = this.focusRing,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        step: Float = this.step,
        largeStep: Float = this.largeStep,
        label: String = this.label,
        valueText: (percent: Int) -> String = this.valueText,
    ): ComparisonStyle = ComparisonStyle(
        shape = shape,
        border = border,
        dividerWidth = dividerWidth,
        dividerColor = dividerColor,
        handleSize = handleSize,
        handleShape = handleShape,
        handleContainer = handleContainer,
        handleActiveContainer = handleActiveContainer,
        handleContent = handleContent,
        handleActiveContent = handleActiveContent,
        handleBorder = handleBorder,
        handleIcon = handleIcon,
        iconSize = iconSize,
        focusRing = focusRing,
        colorAnimation = colorAnimation,
        step = step,
        largeStep = largeStep,
        label = label,
        valueText = valueText,
    )

    override fun equals(other: Any?): Boolean = other is ComparisonStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ComparisonStyle(" +
        "shape=$shape, " +
        "border=$border, " +
        "dividerWidth=$dividerWidth, " +
        "dividerColor=$dividerColor, " +
        "handleSize=$handleSize, " +
        "handleShape=$handleShape, " +
        "handleContainer=$handleContainer, " +
        "handleActiveContainer=$handleActiveContainer, " +
        "handleContent=$handleContent, " +
        "handleActiveContent=$handleActiveContent, " +
        "handleBorder=$handleBorder, " +
        "handleIcon=$handleIcon, " +
        "iconSize=$iconSize, " +
        "focusRing=$focusRing, " +
        "colorAnimation=$colorAnimation, " +
        "step=$step, " +
        "largeStep=$largeStep, " +
        "label=$label, " +
        "valueText=$valueText)"

    private fun values(): List<Any?> = listOf(
        shape,
        border,
        dividerWidth,
        dividerColor,
        handleSize,
        handleShape,
        handleContainer,
        handleActiveContainer,
        handleContent,
        handleActiveContent,
        handleBorder,
        handleIcon,
        iconSize,
        focusRing,
        colorAnimation,
        step,
        largeStep,
        label,
        valueText,
    )
}
