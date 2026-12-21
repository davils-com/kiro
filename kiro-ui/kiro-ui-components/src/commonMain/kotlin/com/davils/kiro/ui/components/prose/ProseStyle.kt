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

package com.davils.kiro.ui.components.prose

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle

/**
 * The typography of a [Prose]: its text styles, colors and distances.
 *
 * @property maxWidth the longest line, which grows with the text.
 * @property blockGap the space between two blocks.
 * @property headingGap the space that is added above a heading that is not the first block.
 * @property contentColor the color of the running text.
 * @property headingColor the color of the headings.
 * @property heading1Style the text style of a heading of the first level.
 * @property heading2Style the text style of a heading of the second level.
 * @property heading3Style the text style of a heading of the third level.
 * @property heading4Style the text style of a heading of the fourth level.
 * @property paragraphStyle the text style of paragraphs and list items.
 * @property strongWeight the weight of a strong text.
 * @property linkColor the color of a link, which is underlined.
 * @property linkShape the shape of the focus outline of a link.
 * @property codeFamily the font family of code in a line.
 * @property codeColor the color of code in a line.
 * @property codeBackground the color behind code in a line.
 * @property listIndent the width of the column that holds the bullets and the numbers, which grows with the text.
 * @property listGap the space between two items of a list.
 * @property bulletSize the size of a bullet, which grows with the text.
 * @property bulletShape the shape of a bullet.
 * @property markerColor the color of the bullets and the numbers.
 * @property markerGap the space between a bullet or a number and the text of its item.
 * @property number writes the number of an item, counted from one.
 * @property quoteBarWidth the width of the bar before a block quote.
 * @property quoteBarColor the color of the bar before a block quote.
 * @property quoteGap the space between the bar and the text of a block quote.
 * @property quoteStyle the text style of a block quote.
 * @property quoteColor the color of the text of a block quote.
 * @property codeBlock the look of a block of code.
 * @property ruleThickness the thickness of a horizontal rule.
 * @property ruleColor the color of a horizontal rule.
 * @since 1.0.0
 */
@Immutable
public class ProseStyle(
    public val maxWidth: Dp,
    public val blockGap: Dp,
    public val headingGap: Dp,
    public val contentColor: Color,
    public val headingColor: Color,
    public val heading1Style: TextStyle,
    public val heading2Style: TextStyle,
    public val heading3Style: TextStyle,
    public val heading4Style: TextStyle,
    public val paragraphStyle: TextStyle,
    public val strongWeight: FontWeight,
    public val linkColor: Color,
    public val linkShape: Shape,
    public val codeFamily: FontFamily,
    public val codeColor: Color,
    public val codeBackground: Color,
    public val listIndent: Dp,
    public val listGap: Dp,
    public val bulletSize: Dp,
    public val bulletShape: Shape,
    public val markerColor: Color,
    public val markerGap: Dp,
    public val number: (index: Int) -> String,
    public val quoteBarWidth: Dp,
    public val quoteBarColor: Color,
    public val quoteGap: Dp,
    public val quoteStyle: TextStyle,
    public val quoteColor: Color,
    public val codeBlock: CodeBlockStyle,
    public val ruleThickness: Dp,
    public val ruleColor: Color,
) {
    /**
     * Returns a copy of this [ProseStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        maxWidth: Dp = this.maxWidth,
        blockGap: Dp = this.blockGap,
        headingGap: Dp = this.headingGap,
        contentColor: Color = this.contentColor,
        headingColor: Color = this.headingColor,
        heading1Style: TextStyle = this.heading1Style,
        heading2Style: TextStyle = this.heading2Style,
        heading3Style: TextStyle = this.heading3Style,
        heading4Style: TextStyle = this.heading4Style,
        paragraphStyle: TextStyle = this.paragraphStyle,
        strongWeight: FontWeight = this.strongWeight,
        linkColor: Color = this.linkColor,
        linkShape: Shape = this.linkShape,
        codeFamily: FontFamily = this.codeFamily,
        codeColor: Color = this.codeColor,
        codeBackground: Color = this.codeBackground,
        listIndent: Dp = this.listIndent,
        listGap: Dp = this.listGap,
        bulletSize: Dp = this.bulletSize,
        bulletShape: Shape = this.bulletShape,
        markerColor: Color = this.markerColor,
        markerGap: Dp = this.markerGap,
        number: (index: Int) -> String = this.number,
        quoteBarWidth: Dp = this.quoteBarWidth,
        quoteBarColor: Color = this.quoteBarColor,
        quoteGap: Dp = this.quoteGap,
        quoteStyle: TextStyle = this.quoteStyle,
        quoteColor: Color = this.quoteColor,
        codeBlock: CodeBlockStyle = this.codeBlock,
        ruleThickness: Dp = this.ruleThickness,
        ruleColor: Color = this.ruleColor,
    ): ProseStyle = ProseStyle(
        maxWidth = maxWidth,
        blockGap = blockGap,
        headingGap = headingGap,
        contentColor = contentColor,
        headingColor = headingColor,
        heading1Style = heading1Style,
        heading2Style = heading2Style,
        heading3Style = heading3Style,
        heading4Style = heading4Style,
        paragraphStyle = paragraphStyle,
        strongWeight = strongWeight,
        linkColor = linkColor,
        linkShape = linkShape,
        codeFamily = codeFamily,
        codeColor = codeColor,
        codeBackground = codeBackground,
        listIndent = listIndent,
        listGap = listGap,
        bulletSize = bulletSize,
        bulletShape = bulletShape,
        markerColor = markerColor,
        markerGap = markerGap,
        number = number,
        quoteBarWidth = quoteBarWidth,
        quoteBarColor = quoteBarColor,
        quoteGap = quoteGap,
        quoteStyle = quoteStyle,
        quoteColor = quoteColor,
        codeBlock = codeBlock,
        ruleThickness = ruleThickness,
        ruleColor = ruleColor,
    )

    override fun equals(other: Any?): Boolean = other is ProseStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ProseStyle(" +
        "maxWidth=$maxWidth, " +
        "blockGap=$blockGap, " +
        "headingGap=$headingGap, " +
        "contentColor=$contentColor, " +
        "headingColor=$headingColor, " +
        "heading1Style=$heading1Style, " +
        "heading2Style=$heading2Style, " +
        "heading3Style=$heading3Style, " +
        "heading4Style=$heading4Style, " +
        "paragraphStyle=$paragraphStyle, " +
        "strongWeight=$strongWeight, " +
        "linkColor=$linkColor, " +
        "linkShape=$linkShape, " +
        "codeFamily=$codeFamily, " +
        "codeColor=$codeColor, " +
        "codeBackground=$codeBackground, " +
        "listIndent=$listIndent, " +
        "listGap=$listGap, " +
        "bulletSize=$bulletSize, " +
        "bulletShape=$bulletShape, " +
        "markerColor=$markerColor, " +
        "markerGap=$markerGap, " +
        "number=$number, " +
        "quoteBarWidth=$quoteBarWidth, " +
        "quoteBarColor=$quoteBarColor, " +
        "quoteGap=$quoteGap, " +
        "quoteStyle=$quoteStyle, " +
        "quoteColor=$quoteColor, " +
        "codeBlock=$codeBlock, " +
        "ruleThickness=$ruleThickness, " +
        "ruleColor=$ruleColor)"

    private fun values(): List<Any?> = listOf(
        maxWidth,
        blockGap,
        headingGap,
        contentColor,
        headingColor,
        heading1Style,
        heading2Style,
        heading3Style,
        heading4Style,
        paragraphStyle,
        strongWeight,
        linkColor,
        linkShape,
        codeFamily,
        codeColor,
        codeBackground,
        listIndent,
        listGap,
        bulletSize,
        bulletShape,
        markerColor,
        markerGap,
        number,
        quoteBarWidth,
        quoteBarColor,
        quoteGap,
        quoteStyle,
        quoteColor,
        codeBlock,
        ruleThickness,
        ruleColor,
    )
}
