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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.elevation.BoxShadow
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [ActionBar].
 *
 * @property height the minimum height of the bar, which grows with the text.
 * @property padding the space before and after the content of the bar.
 * @property gap the space between two parts of the bar.
 * @property shape the shape of the bar.
 * @property containerColor the color of the bar.
 * @property border the border of the bar.
 * @property shadow the shadow of the bar, which lifts it off the content below.
 * @property contentColor the color of the content of the bar.
 * @property textStyle the text style of the content of the bar.
 * @property selectionColor the color of the text that says how much is selected.
 * @property selectionTextStyle the text style of the text that says how much is selected.
 * @property selectionPadding the space before and after the text that says how much is selected.
 * @property separatorColor the color of a separator.
 * @property separatorThickness the thickness of a separator.
 * @property separatorHeight the height of a separator.
 * @property closeIcon the icon of the close button.
 * @property closeLabel the spoken label of the close button.
 * @property close the look of the close button.
 * @property label the name of the bar, which is announced when the bar appears.
 * @property selection the text that says how many things are selected.
 * @property slideDistance how far the bar slides in from its side.
 * @property enterAnimation the animation with which the bar appears.
 * @property exitAnimation the animation with which the bar disappears.
 * @since 1.0.0
 */
@Immutable
public class ActionBarStyle(
    public val height: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val containerColor: Color,
    public val border: Border,
    public val shadow: BoxShadow,
    public val contentColor: Color,
    public val textStyle: TextStyle,
    public val selectionColor: Color,
    public val selectionTextStyle: TextStyle,
    public val selectionPadding: Dp,
    public val separatorColor: Color,
    public val separatorThickness: Dp,
    public val separatorHeight: Dp,
    public val closeIcon: IconGraphic,
    public val closeLabel: String,
    public val close: ButtonStyle,
    public val label: String,
    public val selection: (count: Int) -> String,
    public val slideDistance: Dp,
    public val enterAnimation: AnimationSpec<Float>,
    public val exitAnimation: AnimationSpec<Float>,
) {
    /**
     * Returns a copy of this [ActionBarStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        containerColor: Color = this.containerColor,
        border: Border = this.border,
        shadow: BoxShadow = this.shadow,
        contentColor: Color = this.contentColor,
        textStyle: TextStyle = this.textStyle,
        selectionColor: Color = this.selectionColor,
        selectionTextStyle: TextStyle = this.selectionTextStyle,
        selectionPadding: Dp = this.selectionPadding,
        separatorColor: Color = this.separatorColor,
        separatorThickness: Dp = this.separatorThickness,
        separatorHeight: Dp = this.separatorHeight,
        closeIcon: IconGraphic = this.closeIcon,
        closeLabel: String = this.closeLabel,
        close: ButtonStyle = this.close,
        label: String = this.label,
        selection: (count: Int) -> String = this.selection,
        slideDistance: Dp = this.slideDistance,
        enterAnimation: AnimationSpec<Float> = this.enterAnimation,
        exitAnimation: AnimationSpec<Float> = this.exitAnimation,
    ): ActionBarStyle = ActionBarStyle(
        height = height,
        padding = padding,
        gap = gap,
        shape = shape,
        containerColor = containerColor,
        border = border,
        shadow = shadow,
        contentColor = contentColor,
        textStyle = textStyle,
        selectionColor = selectionColor,
        selectionTextStyle = selectionTextStyle,
        selectionPadding = selectionPadding,
        separatorColor = separatorColor,
        separatorThickness = separatorThickness,
        separatorHeight = separatorHeight,
        closeIcon = closeIcon,
        closeLabel = closeLabel,
        close = close,
        label = label,
        selection = selection,
        slideDistance = slideDistance,
        enterAnimation = enterAnimation,
        exitAnimation = exitAnimation,
    )

    override fun equals(other: Any?): Boolean = other is ActionBarStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ActionBarStyle(" +
        "height=$height, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "containerColor=$containerColor, " +
        "border=$border, " +
        "shadow=$shadow, " +
        "contentColor=$contentColor, " +
        "textStyle=$textStyle, " +
        "selectionColor=$selectionColor, " +
        "selectionTextStyle=$selectionTextStyle, " +
        "selectionPadding=$selectionPadding, " +
        "separatorColor=$separatorColor, " +
        "separatorThickness=$separatorThickness, " +
        "separatorHeight=$separatorHeight, " +
        "closeIcon=$closeIcon, " +
        "closeLabel=$closeLabel, " +
        "close=$close, " +
        "label=$label, " +
        "selection=$selection, " +
        "slideDistance=$slideDistance, " +
        "enterAnimation=$enterAnimation, " +
        "exitAnimation=$exitAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        padding,
        gap,
        shape,
        containerColor,
        border,
        shadow,
        contentColor,
        textStyle,
        selectionColor,
        selectionTextStyle,
        selectionPadding,
        separatorColor,
        separatorThickness,
        separatorHeight,
        closeIcon,
        closeLabel,
        close,
        label,
        selection,
        slideDistance,
        enterAnimation,
        exitAnimation,
    )
}
