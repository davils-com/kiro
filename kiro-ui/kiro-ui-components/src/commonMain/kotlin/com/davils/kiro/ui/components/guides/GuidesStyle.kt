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

package com.davils.kiro.ui.components.guides

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * The look of the [Guides] over a layout.
 *
 * @property columns the number of columns; `0` draws no column lines.
 * @property rows the number of rows; `0` draws no row lines.
 * @property columnGap the width of the gutter between two columns.
 * @property rowGap the height of the gutter between two rows.
 * @property margin the space between the edge of the content and the outer lines.
 * @property lineColor the color of the lines.
 * @property lineWidth the width of the lines.
 * @property gutter how the gutters are filled.
 * @property gutterColor the color of the hatching or the dots of a gutter.
 * @property gutterSpacing the distance between two hatch lines or two dots of a gutter.
 * @property gutterStroke the width of a hatch line or the diameter of a dot of a gutter.
 * @property mark the mark at the four corners of the lines.
 * @property markSize the size of a corner mark.
 * @property markColor the color of a corner mark.
 * @property markStroke the width of the lines of a corner mark.
 * @since 1.0.0
 */
@Immutable
public class GuidesStyle(
    public val columns: Int,
    public val rows: Int,
    public val columnGap: Dp,
    public val rowGap: Dp,
    public val margin: Dp,
    public val lineColor: Color,
    public val lineWidth: Dp,
    public val gutter: GuideGutter,
    public val gutterColor: Color,
    public val gutterSpacing: Dp,
    public val gutterStroke: Dp,
    public val mark: GuideMark,
    public val markSize: Dp,
    public val markColor: Color,
    public val markStroke: Dp,
) {
    /**
     * Returns a copy of this [GuidesStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        columns: Int = this.columns,
        rows: Int = this.rows,
        columnGap: Dp = this.columnGap,
        rowGap: Dp = this.rowGap,
        margin: Dp = this.margin,
        lineColor: Color = this.lineColor,
        lineWidth: Dp = this.lineWidth,
        gutter: GuideGutter = this.gutter,
        gutterColor: Color = this.gutterColor,
        gutterSpacing: Dp = this.gutterSpacing,
        gutterStroke: Dp = this.gutterStroke,
        mark: GuideMark = this.mark,
        markSize: Dp = this.markSize,
        markColor: Color = this.markColor,
        markStroke: Dp = this.markStroke,
    ): GuidesStyle = GuidesStyle(
        columns = columns,
        rows = rows,
        columnGap = columnGap,
        rowGap = rowGap,
        margin = margin,
        lineColor = lineColor,
        lineWidth = lineWidth,
        gutter = gutter,
        gutterColor = gutterColor,
        gutterSpacing = gutterSpacing,
        gutterStroke = gutterStroke,
        mark = mark,
        markSize = markSize,
        markColor = markColor,
        markStroke = markStroke,
    )

    override fun equals(other: Any?): Boolean = other is GuidesStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "GuidesStyle(" +
        "columns=$columns, " +
        "rows=$rows, " +
        "columnGap=$columnGap, " +
        "rowGap=$rowGap, " +
        "margin=$margin, " +
        "lineColor=$lineColor, " +
        "lineWidth=$lineWidth, " +
        "gutter=$gutter, " +
        "gutterColor=$gutterColor, " +
        "gutterSpacing=$gutterSpacing, " +
        "gutterStroke=$gutterStroke, " +
        "mark=$mark, " +
        "markSize=$markSize, " +
        "markColor=$markColor, " +
        "markStroke=$markStroke)"

    private fun values(): List<Any?> = listOf(
        columns,
        rows,
        columnGap,
        rowGap,
        margin,
        lineColor,
        lineWidth,
        gutter,
        gutterColor,
        gutterSpacing,
        gutterStroke,
        mark,
        markSize,
        markColor,
        markStroke,
    )
}
