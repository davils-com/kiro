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

package com.davils.kiro.ui.ai.task

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a [Task].
 *
 * @property disclosure the look of the header that shows or hides the items and of the motion of the list.
 * @property icon the icon of the default icon slot at the start of the header.
 * @property iconSize the size of the icon of the header, which grows with the text.
 * @property titleStyle the text style of the title.
 * @property itemStyle the text style of an item.
 * @property itemColor the color of the text of an item.
 * @property itemGap the space between two items.
 * @property fileIcon the icon in the badge of a file.
 * @property fileBadge the look of the badge of a file.
 * @property fileGap the space between the text of an item and the badges of its files.
 * @property indent the space in front of the line along the items, which lines it up with the icon of the header.
 * @property line the width and color of the line along the start of the items.
 * @property linePadding the space between the line and the items.
 * @since 1.0.0
 */
@Immutable
public class TaskStyle(
    public val disclosure: DisclosureStyle,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val titleStyle: TextStyle,
    public val itemStyle: TextStyle,
    public val itemColor: Color,
    public val itemGap: Dp,
    public val fileIcon: IconGraphic,
    public val fileBadge: BadgeStyle,
    public val fileGap: Dp,
    public val indent: Dp,
    public val line: Border,
    public val linePadding: Dp,
) {
    /**
     * Returns a copy of this [TaskStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        titleStyle: TextStyle = this.titleStyle,
        itemStyle: TextStyle = this.itemStyle,
        itemColor: Color = this.itemColor,
        itemGap: Dp = this.itemGap,
        fileIcon: IconGraphic = this.fileIcon,
        fileBadge: BadgeStyle = this.fileBadge,
        fileGap: Dp = this.fileGap,
        indent: Dp = this.indent,
        line: Border = this.line,
        linePadding: Dp = this.linePadding,
    ): TaskStyle = TaskStyle(
        disclosure = disclosure,
        icon = icon,
        iconSize = iconSize,
        titleStyle = titleStyle,
        itemStyle = itemStyle,
        itemColor = itemColor,
        itemGap = itemGap,
        fileIcon = fileIcon,
        fileBadge = fileBadge,
        fileGap = fileGap,
        indent = indent,
        line = line,
        linePadding = linePadding,
    )

    override fun equals(other: Any?): Boolean = other is TaskStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TaskStyle(" +
        "disclosure=$disclosure, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "titleStyle=$titleStyle, " +
        "itemStyle=$itemStyle, " +
        "itemColor=$itemColor, " +
        "itemGap=$itemGap, " +
        "fileIcon=$fileIcon, " +
        "fileBadge=$fileBadge, " +
        "fileGap=$fileGap, " +
        "indent=$indent, " +
        "line=$line, " +
        "linePadding=$linePadding)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        icon,
        iconSize,
        titleStyle,
        itemStyle,
        itemColor,
        itemGap,
        fileIcon,
        fileBadge,
        fileGap,
        indent,
        line,
        linePadding,
    )
}
