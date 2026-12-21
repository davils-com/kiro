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

package com.davils.kiro.ui.components.sortablelist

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
 * The look and the texts of a [SortableList].
 *
 * @property gap the space between two rows.
 * @property groupGap the space above the label of a group that is not the first.
 * @property labelStyle the text style of the label of a group.
 * @property labelColor the color of the label of a group.
 * @property rowHeight the minimum height of a row, which grows with the text.
 * @property rowPadding the space between the edge of a row and its handle and content.
 * @property rowGap the space between the handle and the content of a row.
 * @property rowShape the shape of a row.
 * @property rowColor the color of a row.
 * @property rowBorder the border of a row.
 * @property grabbedColor the color of the row that is picked up.
 * @property grabbedBorder the border of the row that is picked up.
 * @property textStyle the text style of the content of a row.
 * @property contentColor the color of the content of a row.
 * @property handle the look of the handle of a row.
 * @property handleIcon the icon of the handle.
 * @property glide the animation in which a row moves to its new place; a snap moves it at once.
 * @property colorAnimation the animation of the colors of a row that is picked up or dropped.
 * @property handleLabel the spoken label of the handle of the row with a name.
 * @property grabbedText the text said when a row is picked up: its name, its place and the number of rows of its group.
 * @property movedText the text said when a row moved: its name, its new place and the number of rows of its group.
 * @property droppedText the text said when a row is dropped: its name, its place and the number of rows of its group.
 * @property cancelledText the text said when a row is put back: its name, its place and the number of rows of its
 * group.
 * @since 1.0.0
 */
@Immutable
public class SortableListStyle(
    public val gap: Dp,
    public val groupGap: Dp,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val rowHeight: Dp,
    public val rowPadding: Dp,
    public val rowGap: Dp,
    public val rowShape: Shape,
    public val rowColor: Color,
    public val rowBorder: Border,
    public val grabbedColor: Color,
    public val grabbedBorder: Border,
    public val textStyle: TextStyle,
    public val contentColor: Color,
    public val handle: ButtonStyle,
    public val handleIcon: IconGraphic,
    public val glide: AnimationSpec<Float>,
    public val colorAnimation: AnimationSpec<Color>,
    public val handleLabel: (name: String) -> String,
    public val grabbedText: (name: String, position: Int, count: Int) -> String,
    public val movedText: (name: String, position: Int, count: Int) -> String,
    public val droppedText: (name: String, position: Int, count: Int) -> String,
    public val cancelledText: (name: String, position: Int, count: Int) -> String,
) {
    /**
     * Returns a copy of this [SortableListStyle] with the given values replaced and every other value kept.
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
        rowGap: Dp = this.rowGap,
        rowShape: Shape = this.rowShape,
        rowColor: Color = this.rowColor,
        rowBorder: Border = this.rowBorder,
        grabbedColor: Color = this.grabbedColor,
        grabbedBorder: Border = this.grabbedBorder,
        textStyle: TextStyle = this.textStyle,
        contentColor: Color = this.contentColor,
        handle: ButtonStyle = this.handle,
        handleIcon: IconGraphic = this.handleIcon,
        glide: AnimationSpec<Float> = this.glide,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        handleLabel: (name: String) -> String = this.handleLabel,
        grabbedText: (name: String, position: Int, count: Int) -> String = this.grabbedText,
        movedText: (name: String, position: Int, count: Int) -> String = this.movedText,
        droppedText: (name: String, position: Int, count: Int) -> String = this.droppedText,
        cancelledText: (name: String, position: Int, count: Int) -> String = this.cancelledText,
    ): SortableListStyle = SortableListStyle(
        gap = gap,
        groupGap = groupGap,
        labelStyle = labelStyle,
        labelColor = labelColor,
        rowHeight = rowHeight,
        rowPadding = rowPadding,
        rowGap = rowGap,
        rowShape = rowShape,
        rowColor = rowColor,
        rowBorder = rowBorder,
        grabbedColor = grabbedColor,
        grabbedBorder = grabbedBorder,
        textStyle = textStyle,
        contentColor = contentColor,
        handle = handle,
        handleIcon = handleIcon,
        glide = glide,
        colorAnimation = colorAnimation,
        handleLabel = handleLabel,
        grabbedText = grabbedText,
        movedText = movedText,
        droppedText = droppedText,
        cancelledText = cancelledText,
    )

    override fun equals(other: Any?): Boolean = other is SortableListStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SortableListStyle(" +
        "gap=$gap, " +
        "groupGap=$groupGap, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "rowHeight=$rowHeight, " +
        "rowPadding=$rowPadding, " +
        "rowGap=$rowGap, " +
        "rowShape=$rowShape, " +
        "rowColor=$rowColor, " +
        "rowBorder=$rowBorder, " +
        "grabbedColor=$grabbedColor, " +
        "grabbedBorder=$grabbedBorder, " +
        "textStyle=$textStyle, " +
        "contentColor=$contentColor, " +
        "handle=$handle, " +
        "handleIcon=$handleIcon, " +
        "glide=$glide, " +
        "colorAnimation=$colorAnimation, " +
        "handleLabel=$handleLabel, " +
        "grabbedText=$grabbedText, " +
        "movedText=$movedText, " +
        "droppedText=$droppedText, " +
        "cancelledText=$cancelledText)"

    private fun values(): List<Any?> = listOf(
        gap,
        groupGap,
        labelStyle,
        labelColor,
        rowHeight,
        rowPadding,
        rowGap,
        rowShape,
        rowColor,
        rowBorder,
        grabbedColor,
        grabbedBorder,
        textStyle,
        contentColor,
        handle,
        handleIcon,
        glide,
        colorAnimation,
        handleLabel,
        grabbedText,
        movedText,
        droppedText,
        cancelledText,
    )
}
