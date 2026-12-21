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

package com.davils.kiro.ui.data.datalist

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [DataList].
 *
 * @property labelStyle the text style of a label.
 * @property labelColor the color of a label.
 * @property valueStyle the text style of a value.
 * @property valueColor the color of a value.
 * @property labelWidth the least width of the column of the labels in a horizontal list.
 * @property labelFraction the largest share of the width that the column of the labels takes in a horizontal list.
 * @property columnGap the space between a label and its value in a horizontal list.
 * @property labelGap the space between a label and its value in a vertical list.
 * @property rowGap the space between two pairs.
 * @property alignment how a label and its value are aligned in a row of a horizontal list.
 * @property divider the line between two pairs; a width of zero shows none.
 * @since 1.0.0
 */
@Immutable
public class DataListStyle(
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val labelWidth: Dp,
    public val labelFraction: Float,
    public val columnGap: Dp,
    public val labelGap: Dp,
    public val rowGap: Dp,
    public val alignment: Alignment.Vertical,
    public val divider: Border,
) {
    /**
     * Returns a copy of this [DataListStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        labelWidth: Dp = this.labelWidth,
        labelFraction: Float = this.labelFraction,
        columnGap: Dp = this.columnGap,
        labelGap: Dp = this.labelGap,
        rowGap: Dp = this.rowGap,
        alignment: Alignment.Vertical = this.alignment,
        divider: Border = this.divider,
    ): DataListStyle = DataListStyle(
        labelStyle = labelStyle,
        labelColor = labelColor,
        valueStyle = valueStyle,
        valueColor = valueColor,
        labelWidth = labelWidth,
        labelFraction = labelFraction,
        columnGap = columnGap,
        labelGap = labelGap,
        rowGap = rowGap,
        alignment = alignment,
        divider = divider,
    )

    override fun equals(other: Any?): Boolean = other is DataListStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DataListStyle(" +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "labelWidth=$labelWidth, " +
        "labelFraction=$labelFraction, " +
        "columnGap=$columnGap, " +
        "labelGap=$labelGap, " +
        "rowGap=$rowGap, " +
        "alignment=$alignment, " +
        "divider=$divider)"

    private fun values(): List<Any?> = listOf(
        labelStyle,
        labelColor,
        valueStyle,
        valueColor,
        labelWidth,
        labelFraction,
        columnGap,
        labelGap,
        rowGap,
        alignment,
        divider,
    )
}
