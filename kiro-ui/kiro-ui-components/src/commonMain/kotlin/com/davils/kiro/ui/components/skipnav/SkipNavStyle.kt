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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.StateColors

/**
 * The look and the text of a [SkipNavLink].
 *
 * @property label the text of the link.
 * @property height the minimum height of the link, which grows with the text.
 * @property padding the space before and after the text of the link.
 * @property shape the shape of the link.
 * @property textStyle the text style of the link.
 * @property colors the colors of the container, the text and the focus ring in each interaction state.
 * @property ringWidth the width of the focus ring.
 * @property offset the distance of the shown link from the top and the start of its place.
 * @property zIndex the drawing order of the link among its siblings, which keeps it above the page.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class SkipNavStyle(
    public val label: String,
    public val height: Dp,
    public val padding: Dp,
    public val shape: Shape,
    public val textStyle: TextStyle,
    public val colors: StateColors,
    public val ringWidth: Dp,
    public val offset: Dp,
    public val zIndex: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [SkipNavStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        label: String = this.label,
        height: Dp = this.height,
        padding: Dp = this.padding,
        shape: Shape = this.shape,
        textStyle: TextStyle = this.textStyle,
        colors: StateColors = this.colors,
        ringWidth: Dp = this.ringWidth,
        offset: Dp = this.offset,
        zIndex: Float = this.zIndex,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): SkipNavStyle = SkipNavStyle(
        label = label,
        height = height,
        padding = padding,
        shape = shape,
        textStyle = textStyle,
        colors = colors,
        ringWidth = ringWidth,
        offset = offset,
        zIndex = zIndex,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is SkipNavStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SkipNavStyle(" +
        "label=$label, " +
        "height=$height, " +
        "padding=$padding, " +
        "shape=$shape, " +
        "textStyle=$textStyle, " +
        "colors=$colors, " +
        "ringWidth=$ringWidth, " +
        "offset=$offset, " +
        "zIndex=$zIndex, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        label,
        height,
        padding,
        shape,
        textStyle,
        colors,
        ringWidth,
        offset,
        zIndex,
        colorAnimation,
    )
}
