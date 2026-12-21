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

package com.davils.kiro.ui.components.pinlist

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [PinList].
 *
 * @property gap the space between two rows.
 * @property groupGap the space above the label of a section that is not the first.
 * @property labelStyle the text style of the label of a section.
 * @property labelColor the color of the label of a section.
 * @property rowHeight the minimum height of a row, which grows with the text.
 * @property rowPadding the space between the edge of a row and its button, above, below and at the end.
 * @property rowStart the space between the start edge of a row and its content.
 * @property rowGap the space between the content and the button of a row.
 * @property rowShape the shape of a row.
 * @property rowColor the color of a row that is not pinned.
 * @property rowBorder the border of a row that is not pinned.
 * @property pinnedColor the color of a pinned row.
 * @property pinnedBorder the border of a pinned row.
 * @property textStyle the text style of the content of a row.
 * @property contentColor the color of the content of a row.
 * @property button the look of the button that pins and unpins a row.
 * @property pinIcon the icon of the button of a row that is not pinned.
 * @property unpinIcon the icon of the button of a pinned row.
 * @property glide the animation in which a row moves to its new place; a snap moves it at once.
 * @property colorAnimation the animation of the colors of a row that is pinned or unpinned.
 * @property pinnedLabel the label above the pinned rows.
 * @property othersLabel the label above the rows that are not pinned.
 * @property pinLabel the spoken label of the button that pins the row with a name.
 * @property unpinLabel the spoken label of the button that unpins the row with a name.
 * @property pinnedText the text said when the row with a name was pinned.
 * @property unpinnedText the text said when the row with a name was unpinned.
 * @since 1.0.0
 */
@Immutable
public class PinListStyle(
    public val gap: Dp,
    public val groupGap: Dp,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val rowHeight: Dp,
    public val rowPadding: Dp,
    public val rowStart: Dp,
    public val rowGap: Dp,
    public val rowShape: Shape,
    public val rowColor: Color,
    public val rowBorder: Border,
    public val pinnedColor: Color,
    public val pinnedBorder: Border,
    public val textStyle: TextStyle,
    public val contentColor: Color,
    public val button: ButtonStyle,
    public val pinIcon: IconGraphic,
    public val unpinIcon: IconGraphic,
    public val glide: AnimationSpec<Float>,
    public val colorAnimation: AnimationSpec<Color>,
    public val pinnedLabel: String,
    public val othersLabel: String,
    public val pinLabel: (name: String) -> String,
    public val unpinLabel: (name: String) -> String,
    public val pinnedText: (name: String) -> String,
    public val unpinnedText: (name: String) -> String,
) {
    /**
     * Returns a copy of this [PinListStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        groupGap: Dp = this.groupGap,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        rowHeight: Dp = this.rowHeight,
        rowPadding: Dp = this.rowPadding,
        rowStart: Dp = this.rowStart,
        rowGap: Dp = this.rowGap,
        rowShape: Shape = this.rowShape,
        rowColor: Color = this.rowColor,
        rowBorder: Border = this.rowBorder,
        pinnedColor: Color = this.pinnedColor,
        pinnedBorder: Border = this.pinnedBorder,
        textStyle: TextStyle = this.textStyle,
        contentColor: Color = this.contentColor,
        button: ButtonStyle = this.button,
        pinIcon: IconGraphic = this.pinIcon,
        unpinIcon: IconGraphic = this.unpinIcon,
        glide: AnimationSpec<Float> = this.glide,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        pinnedLabel: String = this.pinnedLabel,
        othersLabel: String = this.othersLabel,
        pinLabel: (name: String) -> String = this.pinLabel,
        unpinLabel: (name: String) -> String = this.unpinLabel,
        pinnedText: (name: String) -> String = this.pinnedText,
        unpinnedText: (name: String) -> String = this.unpinnedText,
    ): PinListStyle = PinListStyle(
        gap = gap,
        groupGap = groupGap,
        labelStyle = labelStyle,
        labelColor = labelColor,
        rowHeight = rowHeight,
        rowPadding = rowPadding,
        rowStart = rowStart,
        rowGap = rowGap,
        rowShape = rowShape,
        rowColor = rowColor,
        rowBorder = rowBorder,
        pinnedColor = pinnedColor,
        pinnedBorder = pinnedBorder,
        textStyle = textStyle,
        contentColor = contentColor,
        button = button,
        pinIcon = pinIcon,
        unpinIcon = unpinIcon,
        glide = glide,
        colorAnimation = colorAnimation,
        pinnedLabel = pinnedLabel,
        othersLabel = othersLabel,
        pinLabel = pinLabel,
        unpinLabel = unpinLabel,
        pinnedText = pinnedText,
        unpinnedText = unpinnedText,
    )

    override fun equals(other: Any?): Boolean = other is PinListStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PinListStyle(" +
        "gap=$gap, " +
        "groupGap=$groupGap, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "rowHeight=$rowHeight, " +
        "rowPadding=$rowPadding, " +
        "rowStart=$rowStart, " +
        "rowGap=$rowGap, " +
        "rowShape=$rowShape, " +
        "rowColor=$rowColor, " +
        "rowBorder=$rowBorder, " +
        "pinnedColor=$pinnedColor, " +
        "pinnedBorder=$pinnedBorder, " +
        "textStyle=$textStyle, " +
        "contentColor=$contentColor, " +
        "button=$button, " +
        "pinIcon=$pinIcon, " +
        "unpinIcon=$unpinIcon, " +
        "glide=$glide, " +
        "colorAnimation=$colorAnimation, " +
        "pinnedLabel=$pinnedLabel, " +
        "othersLabel=$othersLabel, " +
        "pinLabel=$pinLabel, " +
        "unpinLabel=$unpinLabel, " +
        "pinnedText=$pinnedText, " +
        "unpinnedText=$unpinnedText)"

    private fun values(): List<Any?> = listOf(
        gap,
        groupGap,
        labelStyle,
        labelColor,
        rowHeight,
        rowPadding,
        rowStart,
        rowGap,
        rowShape,
        rowColor,
        rowBorder,
        pinnedColor,
        pinnedBorder,
        textStyle,
        contentColor,
        button,
        pinIcon,
        unpinIcon,
        glide,
        colorAnimation,
        pinnedLabel,
        othersLabel,
        pinLabel,
        unpinLabel,
        pinnedText,
        unpinnedText,
    )
}
