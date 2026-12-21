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

package com.davils.kiro.ui.media.frame

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [Frame] and of its parts.
 *
 * @property shape the shape of the frame, which also clips its parts.
 * @property container the color of the frame behind and between its parts.
 * @property border the border of the frame, drawn over its parts.
 * @property content the color of the content the frame hands down.
 * @property padding the space between the edge of the frame and its parts.
 * @property gap the space between two parts.
 * @property headerContainer the color behind the header.
 * @property headerPadding the space around the content of the header.
 * @property headerGap the space between the title and the description, and between them and the action.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property descriptionStyle the text style of the description.
 * @property descriptionColor the color of the description.
 * @property panelShape the shape of a panel, which also clips its content.
 * @property panelContainer the color behind the content of a panel.
 * @property panelBorder the border of a panel, drawn over its content.
 * @property panelPadding the space around the content of a panel.
 * @property footerContainer the color behind the footer.
 * @property footerPadding the space around the content of the footer.
 * @property footerGap the space between two elements of the footer.
 * @property footerStyle the text style of the footer.
 * @property footerColor the color of the content of the footer.
 * @since 1.0.0
 */
@Immutable
public class FrameStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val content: Color,
    public val padding: Dp,
    public val gap: Dp,
    public val headerContainer: Color,
    public val headerPadding: Dp,
    public val headerGap: Dp,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val panelShape: Shape,
    public val panelContainer: Color,
    public val panelBorder: Border,
    public val panelPadding: Dp,
    public val footerContainer: Color,
    public val footerPadding: Dp,
    public val footerGap: Dp,
    public val footerStyle: TextStyle,
    public val footerColor: Color,
) {
    /**
     * Returns a copy of this [FrameStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        content: Color = this.content,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        headerContainer: Color = this.headerContainer,
        headerPadding: Dp = this.headerPadding,
        headerGap: Dp = this.headerGap,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        panelShape: Shape = this.panelShape,
        panelContainer: Color = this.panelContainer,
        panelBorder: Border = this.panelBorder,
        panelPadding: Dp = this.panelPadding,
        footerContainer: Color = this.footerContainer,
        footerPadding: Dp = this.footerPadding,
        footerGap: Dp = this.footerGap,
        footerStyle: TextStyle = this.footerStyle,
        footerColor: Color = this.footerColor,
    ): FrameStyle = FrameStyle(
        shape = shape,
        container = container,
        border = border,
        content = content,
        padding = padding,
        gap = gap,
        headerContainer = headerContainer,
        headerPadding = headerPadding,
        headerGap = headerGap,
        titleStyle = titleStyle,
        titleColor = titleColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        panelShape = panelShape,
        panelContainer = panelContainer,
        panelBorder = panelBorder,
        panelPadding = panelPadding,
        footerContainer = footerContainer,
        footerPadding = footerPadding,
        footerGap = footerGap,
        footerStyle = footerStyle,
        footerColor = footerColor,
    )

    override fun equals(other: Any?): Boolean = other is FrameStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FrameStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "content=$content, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "headerContainer=$headerContainer, " +
        "headerPadding=$headerPadding, " +
        "headerGap=$headerGap, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "panelShape=$panelShape, " +
        "panelContainer=$panelContainer, " +
        "panelBorder=$panelBorder, " +
        "panelPadding=$panelPadding, " +
        "footerContainer=$footerContainer, " +
        "footerPadding=$footerPadding, " +
        "footerGap=$footerGap, " +
        "footerStyle=$footerStyle, " +
        "footerColor=$footerColor)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        content,
        padding,
        gap,
        headerContainer,
        headerPadding,
        headerGap,
        titleStyle,
        titleColor,
        descriptionStyle,
        descriptionColor,
        panelShape,
        panelContainer,
        panelBorder,
        panelPadding,
        footerContainer,
        footerPadding,
        footerGap,
        footerStyle,
        footerColor,
    )
}
