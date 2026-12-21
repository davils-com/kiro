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

package com.davils.kiro.ui.components.linkoverlay

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.StateColors

/**
 * The look of a [LinkBox] and of its [LinkOverlay].
 *
 * @property shape the shape of the box.
 * @property colors the colors of the container, the content, the border and the focus ring in each interaction state of
 * the link.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring around the box.
 * @property padding the space between the edge of the box and its content.
 * @property gap the space between the parts of the content.
 * @property textStyle the text style of the content.
 * @property linkStyle the text style of the link.
 * @property linkColor the color of the link.
 * @property linkHeight the minimum height of the link, which grows with the text.
 * @property isUnderlinedOnHover whether the link is underlined while the pointer is over the box or the link holds the
 * focus of the keyboard.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class LinkBoxStyle(
    public val shape: Shape,
    public val colors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val textStyle: TextStyle,
    public val linkStyle: TextStyle,
    public val linkColor: Color,
    public val linkHeight: Dp,
    public val isUnderlinedOnHover: Boolean,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [LinkBoxStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        textStyle: TextStyle = this.textStyle,
        linkStyle: TextStyle = this.linkStyle,
        linkColor: Color = this.linkColor,
        linkHeight: Dp = this.linkHeight,
        isUnderlinedOnHover: Boolean = this.isUnderlinedOnHover,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): LinkBoxStyle = LinkBoxStyle(
        shape = shape,
        colors = colors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        padding = padding,
        gap = gap,
        textStyle = textStyle,
        linkStyle = linkStyle,
        linkColor = linkColor,
        linkHeight = linkHeight,
        isUnderlinedOnHover = isUnderlinedOnHover,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is LinkBoxStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "LinkBoxStyle(" +
        "shape=$shape, " +
        "colors=$colors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "textStyle=$textStyle, " +
        "linkStyle=$linkStyle, " +
        "linkColor=$linkColor, " +
        "linkHeight=$linkHeight, " +
        "isUnderlinedOnHover=$isUnderlinedOnHover, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        shape,
        colors,
        borderWidth,
        ringWidth,
        padding,
        gap,
        textStyle,
        linkStyle,
        linkColor,
        linkHeight,
        isUnderlinedOnHover,
        colorAnimation,
    )
}
