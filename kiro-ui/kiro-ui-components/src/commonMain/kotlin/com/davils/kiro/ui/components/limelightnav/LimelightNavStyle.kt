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

package com.davils.kiro.ui.components.limelightnav

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [LimelightNav].
 *
 * @property padding the space between the edge of the bar and its items.
 * @property gap the space between two items.
 * @property shape the shape of the bar.
 * @property containerColor the color of the bar behind its items.
 * @property border the border of the bar.
 * @property itemHeight the minimum height of an item, which grows with the text.
 * @property itemMinWidth the minimum width of an item.
 * @property itemPadding the space before and after the content of an item.
 * @property itemShape the shape of the hover color and of the focus outline of an item.
 * @property contentGap the space between an icon and a text in an item.
 * @property iconSize the size of an icon in an item.
 * @property textStyle the text style of a label.
 * @property content the color of the icon and the label of an item by its state; `selected` is the chosen item.
 * @property hoverColor the color behind an item that is not chosen while the pointer is over it.
 * @property indicatorColor the color of the bar that lights the chosen item.
 * @property indicatorShape the shape of the bar.
 * @property indicatorThickness the thickness of the bar, which lies along the top edge of the navigation.
 * @property indicatorWidth the width of the bar, centered above the chosen item and never wider than it.
 * @property indicatorLeading the animation of the edge of the indicator that moves ahead.
 * @property indicatorTrailing the animation of the edge of the indicator that follows, which makes it stretch on its
 * way.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of an item that cannot be chosen.
 * @since 1.0.0
 */
@Immutable
public class LimelightNavStyle(
    public val padding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val containerColor: Color,
    public val border: Border,
    public val itemHeight: Dp,
    public val itemMinWidth: Dp,
    public val itemPadding: Dp,
    public val itemShape: Shape,
    public val contentGap: Dp,
    public val iconSize: Dp,
    public val textStyle: TextStyle,
    public val content: StateValue<Color>,
    public val hoverColor: Color,
    public val indicatorColor: Color,
    public val indicatorShape: Shape,
    public val indicatorThickness: Dp,
    public val indicatorWidth: Dp,
    public val indicatorLeading: AnimationSpec<Float>,
    public val indicatorTrailing: AnimationSpec<Float>,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
) {
    /**
     * Returns a copy of this [LimelightNavStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        containerColor: Color = this.containerColor,
        border: Border = this.border,
        itemHeight: Dp = this.itemHeight,
        itemMinWidth: Dp = this.itemMinWidth,
        itemPadding: Dp = this.itemPadding,
        itemShape: Shape = this.itemShape,
        contentGap: Dp = this.contentGap,
        iconSize: Dp = this.iconSize,
        textStyle: TextStyle = this.textStyle,
        content: StateValue<Color> = this.content,
        hoverColor: Color = this.hoverColor,
        indicatorColor: Color = this.indicatorColor,
        indicatorShape: Shape = this.indicatorShape,
        indicatorThickness: Dp = this.indicatorThickness,
        indicatorWidth: Dp = this.indicatorWidth,
        indicatorLeading: AnimationSpec<Float> = this.indicatorLeading,
        indicatorTrailing: AnimationSpec<Float> = this.indicatorTrailing,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
    ): LimelightNavStyle = LimelightNavStyle(
        padding = padding,
        gap = gap,
        shape = shape,
        containerColor = containerColor,
        border = border,
        itemHeight = itemHeight,
        itemMinWidth = itemMinWidth,
        itemPadding = itemPadding,
        itemShape = itemShape,
        contentGap = contentGap,
        iconSize = iconSize,
        textStyle = textStyle,
        content = content,
        hoverColor = hoverColor,
        indicatorColor = indicatorColor,
        indicatorShape = indicatorShape,
        indicatorThickness = indicatorThickness,
        indicatorWidth = indicatorWidth,
        indicatorLeading = indicatorLeading,
        indicatorTrailing = indicatorTrailing,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
    )

    override fun equals(other: Any?): Boolean = other is LimelightNavStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "LimelightNavStyle(" +
        "padding=$padding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "containerColor=$containerColor, " +
        "border=$border, " +
        "itemHeight=$itemHeight, " +
        "itemMinWidth=$itemMinWidth, " +
        "itemPadding=$itemPadding, " +
        "itemShape=$itemShape, " +
        "contentGap=$contentGap, " +
        "iconSize=$iconSize, " +
        "textStyle=$textStyle, " +
        "content=$content, " +
        "hoverColor=$hoverColor, " +
        "indicatorColor=$indicatorColor, " +
        "indicatorShape=$indicatorShape, " +
        "indicatorThickness=$indicatorThickness, " +
        "indicatorWidth=$indicatorWidth, " +
        "indicatorLeading=$indicatorLeading, " +
        "indicatorTrailing=$indicatorTrailing, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha)"

    private fun values(): List<Any?> = listOf(
        padding,
        gap,
        shape,
        containerColor,
        border,
        itemHeight,
        itemMinWidth,
        itemPadding,
        itemShape,
        contentGap,
        iconSize,
        textStyle,
        content,
        hoverColor,
        indicatorColor,
        indicatorShape,
        indicatorThickness,
        indicatorWidth,
        indicatorLeading,
        indicatorTrailing,
        colorAnimation,
        disabledAlpha,
    )
}
