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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [SegmentGroup].
 *
 * @property padding the space between the edge of the track and the segments.
 * @property gap the space between two segments.
 * @property isStackedWhenNarrow whether a row becomes a column where its segments do not fit next to each other, such
 * as with a large font; a group with a fixed width stays a row.
 * @property shape the shape of the track.
 * @property trackColor the color of the track behind the segments.
 * @property trackBorder the border of the track.
 * @property segmentHeight the minimum height of a segment, which grows with the text.
 * @property segmentPadding the space before and after the content of a segment.
 * @property segmentShape the shape of the hover color and of the focus outline of a segment.
 * @property contentGap the space between the icon and the text of a segment.
 * @property iconSize the size of an icon in a segment.
 * @property textStyle the text style of a segment.
 * @property content the color of the content of a segment by its state; `selected` is the chosen segment.
 * @property hoverColor the color behind a segment that is not chosen while the pointer is over it.
 * @property indicatorColor the color of the indicator that marks the chosen segment.
 * @property indicatorBorder the border of the indicator.
 * @property indicatorShape the shape of the indicator.
 * @property indicatorThickness the thickness of the indicator, a line along the bottom edge of a row and the end edge
 * of a column; [Dp.Unspecified] fills the segment.
 * @property indicatorLeading the animation of the edge of the indicator that moves ahead.
 * @property indicatorTrailing the animation of the edge of the indicator that follows, which makes it stretch on its
 * way.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of a segment that cannot be chosen.
 * @since 1.0.0
 */
@Immutable
public class SegmentGroupStyle(
    public val padding: Dp,
    public val gap: Dp,
    public val isStackedWhenNarrow: Boolean,
    public val shape: Shape,
    public val trackColor: Color,
    public val trackBorder: Border,
    public val segmentHeight: Dp,
    public val segmentPadding: Dp,
    public val segmentShape: Shape,
    public val contentGap: Dp,
    public val iconSize: Dp,
    public val textStyle: TextStyle,
    public val content: StateValue<Color>,
    public val hoverColor: Color,
    public val indicatorColor: Color,
    public val indicatorBorder: Border,
    public val indicatorShape: Shape,
    public val indicatorThickness: Dp,
    public val indicatorLeading: AnimationSpec<Float>,
    public val indicatorTrailing: AnimationSpec<Float>,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
) {
    /**
     * Returns a copy of this [SegmentGroupStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        isStackedWhenNarrow: Boolean = this.isStackedWhenNarrow,
        shape: Shape = this.shape,
        trackColor: Color = this.trackColor,
        trackBorder: Border = this.trackBorder,
        segmentHeight: Dp = this.segmentHeight,
        segmentPadding: Dp = this.segmentPadding,
        segmentShape: Shape = this.segmentShape,
        contentGap: Dp = this.contentGap,
        iconSize: Dp = this.iconSize,
        textStyle: TextStyle = this.textStyle,
        content: StateValue<Color> = this.content,
        hoverColor: Color = this.hoverColor,
        indicatorColor: Color = this.indicatorColor,
        indicatorBorder: Border = this.indicatorBorder,
        indicatorShape: Shape = this.indicatorShape,
        indicatorThickness: Dp = this.indicatorThickness,
        indicatorLeading: AnimationSpec<Float> = this.indicatorLeading,
        indicatorTrailing: AnimationSpec<Float> = this.indicatorTrailing,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
    ): SegmentGroupStyle = SegmentGroupStyle(
        padding = padding,
        gap = gap,
        isStackedWhenNarrow = isStackedWhenNarrow,
        shape = shape,
        trackColor = trackColor,
        trackBorder = trackBorder,
        segmentHeight = segmentHeight,
        segmentPadding = segmentPadding,
        segmentShape = segmentShape,
        contentGap = contentGap,
        iconSize = iconSize,
        textStyle = textStyle,
        content = content,
        hoverColor = hoverColor,
        indicatorColor = indicatorColor,
        indicatorBorder = indicatorBorder,
        indicatorShape = indicatorShape,
        indicatorThickness = indicatorThickness,
        indicatorLeading = indicatorLeading,
        indicatorTrailing = indicatorTrailing,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
    )

    override fun equals(other: Any?): Boolean = other is SegmentGroupStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SegmentGroupStyle(" +
        "padding=$padding, " +
        "gap=$gap, " +
        "isStackedWhenNarrow=$isStackedWhenNarrow, " +
        "shape=$shape, " +
        "trackColor=$trackColor, " +
        "trackBorder=$trackBorder, " +
        "segmentHeight=$segmentHeight, " +
        "segmentPadding=$segmentPadding, " +
        "segmentShape=$segmentShape, " +
        "contentGap=$contentGap, " +
        "iconSize=$iconSize, " +
        "textStyle=$textStyle, " +
        "content=$content, " +
        "hoverColor=$hoverColor, " +
        "indicatorColor=$indicatorColor, " +
        "indicatorBorder=$indicatorBorder, " +
        "indicatorShape=$indicatorShape, " +
        "indicatorThickness=$indicatorThickness, " +
        "indicatorLeading=$indicatorLeading, " +
        "indicatorTrailing=$indicatorTrailing, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha)"

    private fun values(): List<Any?> = listOf(
        padding,
        gap,
        isStackedWhenNarrow,
        shape,
        trackColor,
        trackBorder,
        segmentHeight,
        segmentPadding,
        segmentShape,
        contentGap,
        iconSize,
        textStyle,
        content,
        hoverColor,
        indicatorColor,
        indicatorBorder,
        indicatorShape,
        indicatorThickness,
        indicatorLeading,
        indicatorTrailing,
        colorAnimation,
        disabledAlpha,
    )
}
