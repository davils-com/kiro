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

package com.davils.kiro.ui.ai.inlinecitation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.tooltip.TooltipStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [InlineCitation].
 *
 * @property pillColor the color of the pill.
 * @property pillHoverColor the color of the pill while the pointer is over it.
 * @property pillPressedColor the color of the pill while it is pressed.
 * @property pillShape the shape of the pill and of its focus outline.
 * @property pillHorizontalPadding the space at the start and the end of the pill.
 * @property pillVerticalPadding the space above and below the text of the pill.
 * @property pillTextStyle the text style of the pill.
 * @property pillTextColor the color of the text of the pill.
 * @property more the text after the site of the first source, with the number of the others.
 * @property tooltip the look of the card that shows a source, which opens on hover and on keyboard focus.
 * @property cardWidth the width of the card, which grows with the text.
 * @property cardGap the space between the parts of the card.
 * @property page the text of the pager, with the number of the shown source counted from one.
 * @property label what a screen reader says of the shown source.
 * @property previousIcon the icon of the button that shows the previous source.
 * @property nextIcon the icon of the button that shows the next source.
 * @property previousLabel the name of the button that shows the previous source.
 * @property nextLabel the name of the button that shows the next source.
 * @property pagerIconSize the size of the icons of the pager, which grows with the text.
 * @property pagerStyle the text style of the pager and of the site.
 * @property titleStyle the text style of the title of the source.
 * @property descriptionStyle the text style of the description and of the quote of the source.
 * @since 1.0.0
 */
@Immutable
public class InlineCitationStyle(
    public val pillColor: Color,
    public val pillHoverColor: Color,
    public val pillPressedColor: Color,
    public val pillShape: Shape,
    public val pillHorizontalPadding: Dp,
    public val pillVerticalPadding: Dp,
    public val pillTextStyle: TextStyle,
    public val pillTextColor: Color,
    public val more: (count: Int) -> String,
    public val tooltip: TooltipStyle,
    public val cardWidth: Dp,
    public val cardGap: Dp,
    public val page: (index: Int, count: Int) -> String,
    public val label: (index: Int, count: Int, title: String) -> String,
    public val previousIcon: IconGraphic,
    public val nextIcon: IconGraphic,
    public val previousLabel: String,
    public val nextLabel: String,
    public val pagerIconSize: Dp,
    public val pagerStyle: TextStyle,
    public val titleStyle: TextStyle,
    public val descriptionStyle: TextStyle,
) {
    /**
     * Returns a copy of this [InlineCitationStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        pillColor: Color = this.pillColor,
        pillHoverColor: Color = this.pillHoverColor,
        pillPressedColor: Color = this.pillPressedColor,
        pillShape: Shape = this.pillShape,
        pillHorizontalPadding: Dp = this.pillHorizontalPadding,
        pillVerticalPadding: Dp = this.pillVerticalPadding,
        pillTextStyle: TextStyle = this.pillTextStyle,
        pillTextColor: Color = this.pillTextColor,
        more: (count: Int) -> String = this.more,
        tooltip: TooltipStyle = this.tooltip,
        cardWidth: Dp = this.cardWidth,
        cardGap: Dp = this.cardGap,
        page: (index: Int, count: Int) -> String = this.page,
        label: (index: Int, count: Int, title: String) -> String = this.label,
        previousIcon: IconGraphic = this.previousIcon,
        nextIcon: IconGraphic = this.nextIcon,
        previousLabel: String = this.previousLabel,
        nextLabel: String = this.nextLabel,
        pagerIconSize: Dp = this.pagerIconSize,
        pagerStyle: TextStyle = this.pagerStyle,
        titleStyle: TextStyle = this.titleStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
    ): InlineCitationStyle = InlineCitationStyle(
        pillColor = pillColor,
        pillHoverColor = pillHoverColor,
        pillPressedColor = pillPressedColor,
        pillShape = pillShape,
        pillHorizontalPadding = pillHorizontalPadding,
        pillVerticalPadding = pillVerticalPadding,
        pillTextStyle = pillTextStyle,
        pillTextColor = pillTextColor,
        more = more,
        tooltip = tooltip,
        cardWidth = cardWidth,
        cardGap = cardGap,
        page = page,
        label = label,
        previousIcon = previousIcon,
        nextIcon = nextIcon,
        previousLabel = previousLabel,
        nextLabel = nextLabel,
        pagerIconSize = pagerIconSize,
        pagerStyle = pagerStyle,
        titleStyle = titleStyle,
        descriptionStyle = descriptionStyle,
    )

    override fun equals(other: Any?): Boolean = other is InlineCitationStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "InlineCitationStyle(" +
        "pillColor=$pillColor, " +
        "pillHoverColor=$pillHoverColor, " +
        "pillPressedColor=$pillPressedColor, " +
        "pillShape=$pillShape, " +
        "pillHorizontalPadding=$pillHorizontalPadding, " +
        "pillVerticalPadding=$pillVerticalPadding, " +
        "pillTextStyle=$pillTextStyle, " +
        "pillTextColor=$pillTextColor, " +
        "more=$more, " +
        "tooltip=$tooltip, " +
        "cardWidth=$cardWidth, " +
        "cardGap=$cardGap, " +
        "page=$page, " +
        "label=$label, " +
        "previousIcon=$previousIcon, " +
        "nextIcon=$nextIcon, " +
        "previousLabel=$previousLabel, " +
        "nextLabel=$nextLabel, " +
        "pagerIconSize=$pagerIconSize, " +
        "pagerStyle=$pagerStyle, " +
        "titleStyle=$titleStyle, " +
        "descriptionStyle=$descriptionStyle)"

    private fun values(): List<Any?> = listOf(
        pillColor,
        pillHoverColor,
        pillPressedColor,
        pillShape,
        pillHorizontalPadding,
        pillVerticalPadding,
        pillTextStyle,
        pillTextColor,
        more,
        tooltip,
        cardWidth,
        cardGap,
        page,
        label,
        previousIcon,
        nextIcon,
        previousLabel,
        nextLabel,
        pagerIconSize,
        pagerStyle,
        titleStyle,
        descriptionStyle,
    )
}
