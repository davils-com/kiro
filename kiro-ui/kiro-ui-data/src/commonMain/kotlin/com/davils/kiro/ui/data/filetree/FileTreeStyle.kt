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

package com.davils.kiro.ui.data.filetree

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the motion and the texts of a [FileTree].
 *
 * @property rowHeight the minimum height of a row, which grows with the text.
 * @property indent how far a row is set in for each level of depth.
 * @property padding the space before and after the content of a row.
 * @property gap the space between the parts of a row.
 * @property shape the shape of the background of a row.
 * @property colors the colors of a row that is not chosen, by its state; only the container and the content are used.
 * @property selectedColors the colors of the chosen file, by its state; only the container and the content are used.
 * @property colorAnimation the animation of the colors of a row.
 * @property textStyle the text style of a name.
 * @property guide the line that shows the depth of the rows below an open folder; a width of zero shows none.
 * @property chevronIcon the icon before a folder that shows whether it is open.
 * @property chevronSize the size of the icon before a folder.
 * @property chevronColor the color of the icon before a folder.
 * @property chevronTurn the angle in degrees by which the icon before an open folder is turned.
 * @property chevronAnimation the animation of the turn of the icon before a folder.
 * @property folderIcon the icon of a closed folder.
 * @property openFolderIcon the icon of an open folder.
 * @property fileIcon the icon of a file.
 * @property iconSize the size of the icon of a folder or a file.
 * @property iconColor the color of the icon of a folder or a file.
 * @property markStyle the text style of the letter of a status.
 * @property marks the letter, the spoken label and the color of each status; a status without one shows none.
 * @property expandedText the spoken state of an open folder.
 * @property collapsedText the spoken state of a closed folder.
 * @property loadingText the text below an open folder whose children are not there yet.
 * @property loadingColor the color of the text below an open folder whose children are not there yet.
 * @since 1.0.0
 */
@Immutable
public class FileTreeStyle(
    public val rowHeight: Dp,
    public val indent: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val colors: StateColors,
    public val selectedColors: StateColors,
    public val colorAnimation: AnimationSpec<Color>,
    public val textStyle: TextStyle,
    public val guide: Border,
    public val chevronIcon: IconGraphic,
    public val chevronSize: Dp,
    public val chevronColor: Color,
    public val chevronTurn: Float,
    public val chevronAnimation: AnimationSpec<Float>,
    public val folderIcon: IconGraphic,
    public val openFolderIcon: IconGraphic,
    public val fileIcon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val markStyle: TextStyle,
    public val marks: Map<FileStatus, FileStatusMark>,
    public val expandedText: String,
    public val collapsedText: String,
    public val loadingText: String,
    public val loadingColor: Color,
) {
    /**
     * Returns a copy of this [FileTreeStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        rowHeight: Dp = this.rowHeight,
        indent: Dp = this.indent,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        selectedColors: StateColors = this.selectedColors,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        textStyle: TextStyle = this.textStyle,
        guide: Border = this.guide,
        chevronIcon: IconGraphic = this.chevronIcon,
        chevronSize: Dp = this.chevronSize,
        chevronColor: Color = this.chevronColor,
        chevronTurn: Float = this.chevronTurn,
        chevronAnimation: AnimationSpec<Float> = this.chevronAnimation,
        folderIcon: IconGraphic = this.folderIcon,
        openFolderIcon: IconGraphic = this.openFolderIcon,
        fileIcon: IconGraphic = this.fileIcon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        markStyle: TextStyle = this.markStyle,
        marks: Map<FileStatus, FileStatusMark> = this.marks,
        expandedText: String = this.expandedText,
        collapsedText: String = this.collapsedText,
        loadingText: String = this.loadingText,
        loadingColor: Color = this.loadingColor,
    ): FileTreeStyle = FileTreeStyle(
        rowHeight = rowHeight,
        indent = indent,
        padding = padding,
        gap = gap,
        shape = shape,
        colors = colors,
        selectedColors = selectedColors,
        colorAnimation = colorAnimation,
        textStyle = textStyle,
        guide = guide,
        chevronIcon = chevronIcon,
        chevronSize = chevronSize,
        chevronColor = chevronColor,
        chevronTurn = chevronTurn,
        chevronAnimation = chevronAnimation,
        folderIcon = folderIcon,
        openFolderIcon = openFolderIcon,
        fileIcon = fileIcon,
        iconSize = iconSize,
        iconColor = iconColor,
        markStyle = markStyle,
        marks = marks,
        expandedText = expandedText,
        collapsedText = collapsedText,
        loadingText = loadingText,
        loadingColor = loadingColor,
    )

    override fun equals(other: Any?): Boolean = other is FileTreeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FileTreeStyle(" +
        "rowHeight=$rowHeight, " +
        "indent=$indent, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "colors=$colors, " +
        "selectedColors=$selectedColors, " +
        "colorAnimation=$colorAnimation, " +
        "textStyle=$textStyle, " +
        "guide=$guide, " +
        "chevronIcon=$chevronIcon, " +
        "chevronSize=$chevronSize, " +
        "chevronColor=$chevronColor, " +
        "chevronTurn=$chevronTurn, " +
        "chevronAnimation=$chevronAnimation, " +
        "folderIcon=$folderIcon, " +
        "openFolderIcon=$openFolderIcon, " +
        "fileIcon=$fileIcon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "markStyle=$markStyle, " +
        "marks=$marks, " +
        "expandedText=$expandedText, " +
        "collapsedText=$collapsedText, " +
        "loadingText=$loadingText, " +
        "loadingColor=$loadingColor)"

    private fun values(): List<Any?> = listOf(
        rowHeight,
        indent,
        padding,
        gap,
        shape,
        colors,
        selectedColors,
        colorAnimation,
        textStyle,
        guide,
        chevronIcon,
        chevronSize,
        chevronColor,
        chevronTurn,
        chevronAnimation,
        folderIcon,
        openFolderIcon,
        fileIcon,
        iconSize,
        iconColor,
        markStyle,
        marks,
        expandedText,
        collapsedText,
        loadingText,
        loadingColor,
    )
}
