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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.tooltip.TooltipStyle
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [Dock].
 *
 * @property padding the space between the edge of the bar and its items.
 * @property gap the space between two items.
 * @property shape the shape of the bar.
 * @property containerColor the color of the bar behind its items.
 * @property border the border of the bar.
 * @property itemSize the width and the height of an item at rest, which grow with the text.
 * @property itemShape the shape of an item and of its focus outline.
 * @property itemColors the color behind the icon of an item by its state.
 * @property contentColor the color of the icon of an item.
 * @property iconSize the size of the icon of an item at rest.
 * @property magnification how many times its size an item directly under the pointer grows to; `1` keeps every item at
 * rest.
 * @property reach the distance from the pointer within which an item still grows.
 * @property curve how the growth falls off with the distance, from the edge of the reach to the pointer.
 * @property sizeAnimation the animation of the size of an item.
 * @property indicatorSize the size of the dot below an active item.
 * @property indicatorGap the space between an item and its dot.
 * @property indicatorColor the color of the dot.
 * @property separatorColor the color of a separator between two groups of items.
 * @property separatorThickness the thickness of a separator.
 * @property labelOffset the space between an item and its label.
 * @property label the look of the label that names an item while the pointer or the keyboard is on it.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of an item that cannot be pressed.
 * @since 1.0.0
 */
@Immutable
public class DockStyle(
    public val padding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val containerColor: Color,
    public val border: Border,
    public val itemSize: Dp,
    public val itemShape: Shape,
    public val itemColors: StateValue<Color>,
    public val contentColor: Color,
    public val iconSize: Dp,
    public val magnification: Float,
    public val reach: Dp,
    public val curve: Easing,
    public val sizeAnimation: AnimationSpec<Float>,
    public val indicatorSize: Dp,
    public val indicatorGap: Dp,
    public val indicatorColor: Color,
    public val separatorColor: Color,
    public val separatorThickness: Dp,
    public val labelOffset: Dp,
    public val label: TooltipStyle,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
) {
    /**
     * Returns a copy of this [DockStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        containerColor: Color = this.containerColor,
        border: Border = this.border,
        itemSize: Dp = this.itemSize,
        itemShape: Shape = this.itemShape,
        itemColors: StateValue<Color> = this.itemColors,
        contentColor: Color = this.contentColor,
        iconSize: Dp = this.iconSize,
        magnification: Float = this.magnification,
        reach: Dp = this.reach,
        curve: Easing = this.curve,
        sizeAnimation: AnimationSpec<Float> = this.sizeAnimation,
        indicatorSize: Dp = this.indicatorSize,
        indicatorGap: Dp = this.indicatorGap,
        indicatorColor: Color = this.indicatorColor,
        separatorColor: Color = this.separatorColor,
        separatorThickness: Dp = this.separatorThickness,
        labelOffset: Dp = this.labelOffset,
        label: TooltipStyle = this.label,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
    ): DockStyle = DockStyle(
        padding = padding,
        gap = gap,
        shape = shape,
        containerColor = containerColor,
        border = border,
        itemSize = itemSize,
        itemShape = itemShape,
        itemColors = itemColors,
        contentColor = contentColor,
        iconSize = iconSize,
        magnification = magnification,
        reach = reach,
        curve = curve,
        sizeAnimation = sizeAnimation,
        indicatorSize = indicatorSize,
        indicatorGap = indicatorGap,
        indicatorColor = indicatorColor,
        separatorColor = separatorColor,
        separatorThickness = separatorThickness,
        labelOffset = labelOffset,
        label = label,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
    )

    override fun equals(other: Any?): Boolean = other is DockStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockStyle(" +
        "padding=$padding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "containerColor=$containerColor, " +
        "border=$border, " +
        "itemSize=$itemSize, " +
        "itemShape=$itemShape, " +
        "itemColors=$itemColors, " +
        "contentColor=$contentColor, " +
        "iconSize=$iconSize, " +
        "magnification=$magnification, " +
        "reach=$reach, " +
        "curve=$curve, " +
        "sizeAnimation=$sizeAnimation, " +
        "indicatorSize=$indicatorSize, " +
        "indicatorGap=$indicatorGap, " +
        "indicatorColor=$indicatorColor, " +
        "separatorColor=$separatorColor, " +
        "separatorThickness=$separatorThickness, " +
        "labelOffset=$labelOffset, " +
        "label=$label, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha)"

    private fun values(): List<Any?> = listOf(
        padding,
        gap,
        shape,
        containerColor,
        border,
        itemSize,
        itemShape,
        itemColors,
        contentColor,
        iconSize,
        magnification,
        reach,
        curve,
        sizeAnimation,
        indicatorSize,
        indicatorGap,
        indicatorColor,
        separatorColor,
        separatorThickness,
        labelOffset,
        label,
        colorAnimation,
        disabledAlpha,
    )
}
