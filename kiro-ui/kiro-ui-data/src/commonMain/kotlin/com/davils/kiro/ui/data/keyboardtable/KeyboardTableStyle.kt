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

package com.davils.kiro.ui.data.keyboardtable

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.kbd.KbdStyle
import com.davils.kiro.ui.core.style.Border

/**
 * The look and the headings of a [KeyboardTable].
 *
 * @property textStyle the text style of what a shortcut does.
 * @property textColor the color of what a shortcut does.
 * @property headStyle the text style of the headings of the two columns.
 * @property headColor the color of the headings of the two columns.
 * @property keysHeader the heading of the column with the keys.
 * @property descriptionHeader the heading of the column that says what a shortcut does.
 * @property kbd the look of a key cap.
 * @property keyGap the space between two key caps of a shortcut.
 * @property keysWidth the least width of the column with the keys.
 * @property keysFraction the largest share of the width that the column with the keys takes.
 * @property columnGap the space between the two columns.
 * @property rowPadding the space above and below the content of a row.
 * @property alignment how the keys and the text of a row are aligned.
 * @property divider the line between two rows; a width of zero shows none.
 * @since 1.0.0
 */
@Immutable
public class KeyboardTableStyle(
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val headStyle: TextStyle,
    public val headColor: Color,
    public val keysHeader: String,
    public val descriptionHeader: String,
    public val kbd: KbdStyle,
    public val keyGap: Dp,
    public val keysWidth: Dp,
    public val keysFraction: Float,
    public val columnGap: Dp,
    public val rowPadding: Dp,
    public val alignment: Alignment.Vertical,
    public val divider: Border,
) {
    /**
     * Returns a copy of this [KeyboardTableStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        headStyle: TextStyle = this.headStyle,
        headColor: Color = this.headColor,
        keysHeader: String = this.keysHeader,
        descriptionHeader: String = this.descriptionHeader,
        kbd: KbdStyle = this.kbd,
        keyGap: Dp = this.keyGap,
        keysWidth: Dp = this.keysWidth,
        keysFraction: Float = this.keysFraction,
        columnGap: Dp = this.columnGap,
        rowPadding: Dp = this.rowPadding,
        alignment: Alignment.Vertical = this.alignment,
        divider: Border = this.divider,
    ): KeyboardTableStyle = KeyboardTableStyle(
        textStyle = textStyle,
        textColor = textColor,
        headStyle = headStyle,
        headColor = headColor,
        keysHeader = keysHeader,
        descriptionHeader = descriptionHeader,
        kbd = kbd,
        keyGap = keyGap,
        keysWidth = keysWidth,
        keysFraction = keysFraction,
        columnGap = columnGap,
        rowPadding = rowPadding,
        alignment = alignment,
        divider = divider,
    )

    override fun equals(other: Any?): Boolean = other is KeyboardTableStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "KeyboardTableStyle(" +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "headStyle=$headStyle, " +
        "headColor=$headColor, " +
        "keysHeader=$keysHeader, " +
        "descriptionHeader=$descriptionHeader, " +
        "kbd=$kbd, " +
        "keyGap=$keyGap, " +
        "keysWidth=$keysWidth, " +
        "keysFraction=$keysFraction, " +
        "columnGap=$columnGap, " +
        "rowPadding=$rowPadding, " +
        "alignment=$alignment, " +
        "divider=$divider)"

    private fun values(): List<Any?> = listOf(
        textStyle,
        textColor,
        headStyle,
        headColor,
        keysHeader,
        descriptionHeader,
        kbd,
        keyGap,
        keysWidth,
        keysFraction,
        columnGap,
        rowPadding,
        alignment,
        divider,
    )
}
