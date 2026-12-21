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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.state.StateValue

/**
 * The look of a [TableOfContents].
 *
 * @property gap the space between the title and the entries.
 * @property titleTextStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property entryHeight the minimum height of an entry, which grows with the text.
 * @property entryPadding the space between the line along the start edge and the text of an entry of the first level,
 * and after the text.
 * @property indent how far an entry moves in with every level below the first.
 * @property entryShape the shape of the hover color and of the focus outline of an entry.
 * @property textStyle the text style of an entry.
 * @property content the color of the text of an entry by its state; `selected` is the entry of the section in view.
 * @property hoverColor the color behind an entry while the pointer is over it.
 * @property trackColor the color of the line along the start edge of the entries.
 * @property trackThickness the thickness of the line along the start edge.
 * @property indicatorColor the color of the indicator that marks the entry of the section in view.
 * @property indicatorThickness the thickness of the indicator, which lies on the line along the start edge.
 * @property indicatorShape the shape of the indicator.
 * @property indicatorLeading the animation of the edge of the indicator that moves ahead.
 * @property indicatorTrailing the animation of the edge of the indicator that follows, which makes it stretch on its
 * way.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class TableOfContentsStyle(
    public val gap: Dp,
    public val titleTextStyle: TextStyle,
    public val titleColor: Color,
    public val entryHeight: Dp,
    public val entryPadding: Dp,
    public val indent: Dp,
    public val entryShape: Shape,
    public val textStyle: TextStyle,
    public val content: StateValue<Color>,
    public val hoverColor: Color,
    public val trackColor: Color,
    public val trackThickness: Dp,
    public val indicatorColor: Color,
    public val indicatorThickness: Dp,
    public val indicatorShape: Shape,
    public val indicatorLeading: AnimationSpec<Float>,
    public val indicatorTrailing: AnimationSpec<Float>,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [TableOfContentsStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        titleTextStyle: TextStyle = this.titleTextStyle,
        titleColor: Color = this.titleColor,
        entryHeight: Dp = this.entryHeight,
        entryPadding: Dp = this.entryPadding,
        indent: Dp = this.indent,
        entryShape: Shape = this.entryShape,
        textStyle: TextStyle = this.textStyle,
        content: StateValue<Color> = this.content,
        hoverColor: Color = this.hoverColor,
        trackColor: Color = this.trackColor,
        trackThickness: Dp = this.trackThickness,
        indicatorColor: Color = this.indicatorColor,
        indicatorThickness: Dp = this.indicatorThickness,
        indicatorShape: Shape = this.indicatorShape,
        indicatorLeading: AnimationSpec<Float> = this.indicatorLeading,
        indicatorTrailing: AnimationSpec<Float> = this.indicatorTrailing,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): TableOfContentsStyle = TableOfContentsStyle(
        gap = gap,
        titleTextStyle = titleTextStyle,
        titleColor = titleColor,
        entryHeight = entryHeight,
        entryPadding = entryPadding,
        indent = indent,
        entryShape = entryShape,
        textStyle = textStyle,
        content = content,
        hoverColor = hoverColor,
        trackColor = trackColor,
        trackThickness = trackThickness,
        indicatorColor = indicatorColor,
        indicatorThickness = indicatorThickness,
        indicatorShape = indicatorShape,
        indicatorLeading = indicatorLeading,
        indicatorTrailing = indicatorTrailing,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is TableOfContentsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TableOfContentsStyle(" +
        "gap=$gap, " +
        "titleTextStyle=$titleTextStyle, " +
        "titleColor=$titleColor, " +
        "entryHeight=$entryHeight, " +
        "entryPadding=$entryPadding, " +
        "indent=$indent, " +
        "entryShape=$entryShape, " +
        "textStyle=$textStyle, " +
        "content=$content, " +
        "hoverColor=$hoverColor, " +
        "trackColor=$trackColor, " +
        "trackThickness=$trackThickness, " +
        "indicatorColor=$indicatorColor, " +
        "indicatorThickness=$indicatorThickness, " +
        "indicatorShape=$indicatorShape, " +
        "indicatorLeading=$indicatorLeading, " +
        "indicatorTrailing=$indicatorTrailing, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        gap,
        titleTextStyle,
        titleColor,
        entryHeight,
        entryPadding,
        indent,
        entryShape,
        textStyle,
        content,
        hoverColor,
        trackColor,
        trackThickness,
        indicatorColor,
        indicatorThickness,
        indicatorShape,
        indicatorLeading,
        indicatorTrailing,
        colorAnimation,
    )
}
