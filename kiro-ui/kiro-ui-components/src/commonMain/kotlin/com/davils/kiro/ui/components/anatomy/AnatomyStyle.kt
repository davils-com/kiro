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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * The look of an [Anatomy].
 *
 * @property gap the space between the content and the labels, through which the lines run.
 * @property labelGap the space between two labels.
 * @property labelWidth the widest a label may be, which grows with the text.
 * @property labelStyle the text style of a label.
 * @property labelColor the color of a label.
 * @property markerSize the smallest width and height of a numbered marker, which grow with the text.
 * @property markerShape the shape of a numbered marker.
 * @property markerColor the color of a numbered marker.
 * @property markerContentColor the color of the number in a marker.
 * @property markerStyle the text style of the number in a marker.
 * @property markerGap the space between a marker and its label.
 * @property number writes the number of a part, counted from one.
 * @property anchorSize the diameter of the dot that marks a part.
 * @property anchorColor the color of the dot that marks a part.
 * @property lineColor the color of the lines.
 * @property lineWidth the width of the lines.
 * @property isElbowed whether a line runs in right angles; `false` draws it straight.
 * @since 1.0.0
 */
@Immutable
public class AnatomyStyle(
    public val gap: Dp,
    public val labelGap: Dp,
    public val labelWidth: Dp,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val markerSize: Dp,
    public val markerShape: Shape,
    public val markerColor: Color,
    public val markerContentColor: Color,
    public val markerStyle: TextStyle,
    public val markerGap: Dp,
    public val number: (index: Int) -> String,
    public val anchorSize: Dp,
    public val anchorColor: Color,
    public val lineColor: Color,
    public val lineWidth: Dp,
    public val isElbowed: Boolean,
) {
    /**
     * Returns a copy of this [AnatomyStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        labelGap: Dp = this.labelGap,
        labelWidth: Dp = this.labelWidth,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        markerSize: Dp = this.markerSize,
        markerShape: Shape = this.markerShape,
        markerColor: Color = this.markerColor,
        markerContentColor: Color = this.markerContentColor,
        markerStyle: TextStyle = this.markerStyle,
        markerGap: Dp = this.markerGap,
        number: (index: Int) -> String = this.number,
        anchorSize: Dp = this.anchorSize,
        anchorColor: Color = this.anchorColor,
        lineColor: Color = this.lineColor,
        lineWidth: Dp = this.lineWidth,
        isElbowed: Boolean = this.isElbowed,
    ): AnatomyStyle = AnatomyStyle(
        gap = gap,
        labelGap = labelGap,
        labelWidth = labelWidth,
        labelStyle = labelStyle,
        labelColor = labelColor,
        markerSize = markerSize,
        markerShape = markerShape,
        markerColor = markerColor,
        markerContentColor = markerContentColor,
        markerStyle = markerStyle,
        markerGap = markerGap,
        number = number,
        anchorSize = anchorSize,
        anchorColor = anchorColor,
        lineColor = lineColor,
        lineWidth = lineWidth,
        isElbowed = isElbowed,
    )

    override fun equals(other: Any?): Boolean = other is AnatomyStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnatomyStyle(" +
        "gap=$gap, " +
        "labelGap=$labelGap, " +
        "labelWidth=$labelWidth, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "markerSize=$markerSize, " +
        "markerShape=$markerShape, " +
        "markerColor=$markerColor, " +
        "markerContentColor=$markerContentColor, " +
        "markerStyle=$markerStyle, " +
        "markerGap=$markerGap, " +
        "number=$number, " +
        "anchorSize=$anchorSize, " +
        "anchorColor=$anchorColor, " +
        "lineColor=$lineColor, " +
        "lineWidth=$lineWidth, " +
        "isElbowed=$isElbowed)"

    private fun values(): List<Any?> = listOf(
        gap,
        labelGap,
        labelWidth,
        labelStyle,
        labelColor,
        markerSize,
        markerShape,
        markerColor,
        markerContentColor,
        markerStyle,
        markerGap,
        number,
        anchorSize,
        anchorColor,
        lineColor,
        lineWidth,
        isElbowed,
    )
}
