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

package com.davils.kiro.ui.components.announcement

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of an [Announcement].
 *
 * @property height the minimum height of the announcement, which grows with the text.
 * @property padding the space between the edge of the announcement and its title or its icon.
 * @property tagInset the space between the edge of the announcement and its tag.
 * @property gap the space between the tag, the title and the icon.
 * @property shape the shape of the announcement.
 * @property textStyle the text style of the title.
 * @property colors the colors of the container, the title, the border and the focus ring in each interaction state.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring.
 * @property tagHeight the minimum height of the tag, which grows with the text.
 * @property tagPadding the space between the edge of the tag and its text.
 * @property tagShape the shape of the tag.
 * @property tagTextStyle the text style of the tag.
 * @property tagColor the color of the tag.
 * @property tagContentColor the color of the text of the tag.
 * @property icon the icon at the end of an announcement that can be clicked, mirrored where the text runs from right to
 * left.
 * @property iconSize the size of the icon.
 * @property iconColor the color of the icon.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class AnnouncementStyle(
    public val height: Dp,
    public val padding: Dp,
    public val tagInset: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val textStyle: TextStyle,
    public val colors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val tagHeight: Dp,
    public val tagPadding: Dp,
    public val tagShape: Shape,
    public val tagTextStyle: TextStyle,
    public val tagColor: Color,
    public val tagContentColor: Color,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [AnnouncementStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        padding: Dp = this.padding,
        tagInset: Dp = this.tagInset,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        textStyle: TextStyle = this.textStyle,
        colors: StateColors = this.colors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        tagHeight: Dp = this.tagHeight,
        tagPadding: Dp = this.tagPadding,
        tagShape: Shape = this.tagShape,
        tagTextStyle: TextStyle = this.tagTextStyle,
        tagColor: Color = this.tagColor,
        tagContentColor: Color = this.tagContentColor,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): AnnouncementStyle = AnnouncementStyle(
        height = height,
        padding = padding,
        tagInset = tagInset,
        gap = gap,
        shape = shape,
        textStyle = textStyle,
        colors = colors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        tagHeight = tagHeight,
        tagPadding = tagPadding,
        tagShape = tagShape,
        tagTextStyle = tagTextStyle,
        tagColor = tagColor,
        tagContentColor = tagContentColor,
        icon = icon,
        iconSize = iconSize,
        iconColor = iconColor,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is AnnouncementStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnnouncementStyle(" +
        "height=$height, " +
        "padding=$padding, " +
        "tagInset=$tagInset, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "textStyle=$textStyle, " +
        "colors=$colors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "tagHeight=$tagHeight, " +
        "tagPadding=$tagPadding, " +
        "tagShape=$tagShape, " +
        "tagTextStyle=$tagTextStyle, " +
        "tagColor=$tagColor, " +
        "tagContentColor=$tagContentColor, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        padding,
        tagInset,
        gap,
        shape,
        textStyle,
        colors,
        borderWidth,
        ringWidth,
        tagHeight,
        tagPadding,
        tagShape,
        tagTextStyle,
        tagColor,
        tagContentColor,
        icon,
        iconSize,
        iconColor,
        colorAnimation,
    )
}
