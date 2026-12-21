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

package com.davils.kiro.ui.ai.queue

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.collapsible.CollapsibleStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Queue], its [QueueSection]s and their [QueueItem]s.
 *
 * @property container the fill of the queue.
 * @property border the line around the queue.
 * @property shape the shape of the queue.
 * @property padding the space between the edge of the queue and its sections.
 * @property sectionGap the space between two sections.
 * @property collapsible how the items of a section appear and disappear.
 * @property headerHeight the least height of the header of a section, which grows with the text.
 * @property headerGap the space between the parts of the header of a section.
 * @property headerStyle the text style of the title of a section.
 * @property headerColor the color of the title of a section.
 * @property expandedIcon the icon of the header of a section whose items are shown.
 * @property collapsedIcon the icon of the header of a section whose items are hidden, mirrored from right to left.
 * @property iconSize the size of the icons of the headers and of the state marks, which grow with the text.
 * @property iconColor the color of the icon of the header of a section.
 * @property count the look of the number of items beside the title of a section.
 * @property focusRing the ring around the header of a section that holds the focus of the keyboard.
 * @property itemShape the shape of an item and of the header of a section.
 * @property itemPadding the space between the edge of an item and its content.
 * @property itemGap the space between the mark, the texts and the actions of an item, and between two items.
 * @property itemHover the fill of an item under the pointer.
 * @property textStyle the text style of the text of an item.
 * @property textColor the color of the text of an item.
 * @property doneColor the color of the text of an item that is done.
 * @property doneDecoration the decoration of the text of an item that is done.
 * @property descriptionStyle the text style of the description of an item.
 * @property descriptionColor the color of the description of an item.
 * @property pendingIcon the mark of an item that has not started.
 * @property activeIcon the mark of an item that is being worked on.
 * @property doneIcon the mark of an item that is done.
 * @property pendingColor the color of the mark of an item that has not started.
 * @property activeColor the color of the mark of an item that is being worked on.
 * @property doneIconColor the color of the mark of an item that is done.
 * @property action the look of a [QueueItemAction].
 * @property pendingLabel the spoken state of an item that has not started.
 * @property activeLabel the spoken state of an item that is being worked on.
 * @property doneLabel the spoken state of an item that is done.
 * @since 1.0.0
 */
@Immutable
public class QueueStyle(
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val sectionGap: Dp,
    public val collapsible: CollapsibleStyle,
    public val headerHeight: Dp,
    public val headerGap: Dp,
    public val headerStyle: TextStyle,
    public val headerColor: Color,
    public val expandedIcon: IconGraphic,
    public val collapsedIcon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val count: BadgeStyle,
    public val focusRing: Border,
    public val itemShape: Shape,
    public val itemPadding: Dp,
    public val itemGap: Dp,
    public val itemHover: Color,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val doneColor: Color,
    public val doneDecoration: TextDecoration,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val pendingIcon: IconGraphic,
    public val activeIcon: IconGraphic,
    public val doneIcon: IconGraphic,
    public val pendingColor: Color,
    public val activeColor: Color,
    public val doneIconColor: Color,
    public val action: ButtonStyle,
    public val pendingLabel: String,
    public val activeLabel: String,
    public val doneLabel: String,
) {
    /**
     * Returns a copy of this [QueueStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        sectionGap: Dp = this.sectionGap,
        collapsible: CollapsibleStyle = this.collapsible,
        headerHeight: Dp = this.headerHeight,
        headerGap: Dp = this.headerGap,
        headerStyle: TextStyle = this.headerStyle,
        headerColor: Color = this.headerColor,
        expandedIcon: IconGraphic = this.expandedIcon,
        collapsedIcon: IconGraphic = this.collapsedIcon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        count: BadgeStyle = this.count,
        focusRing: Border = this.focusRing,
        itemShape: Shape = this.itemShape,
        itemPadding: Dp = this.itemPadding,
        itemGap: Dp = this.itemGap,
        itemHover: Color = this.itemHover,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        doneColor: Color = this.doneColor,
        doneDecoration: TextDecoration = this.doneDecoration,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        pendingIcon: IconGraphic = this.pendingIcon,
        activeIcon: IconGraphic = this.activeIcon,
        doneIcon: IconGraphic = this.doneIcon,
        pendingColor: Color = this.pendingColor,
        activeColor: Color = this.activeColor,
        doneIconColor: Color = this.doneIconColor,
        action: ButtonStyle = this.action,
        pendingLabel: String = this.pendingLabel,
        activeLabel: String = this.activeLabel,
        doneLabel: String = this.doneLabel,
    ): QueueStyle = QueueStyle(
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        sectionGap = sectionGap,
        collapsible = collapsible,
        headerHeight = headerHeight,
        headerGap = headerGap,
        headerStyle = headerStyle,
        headerColor = headerColor,
        expandedIcon = expandedIcon,
        collapsedIcon = collapsedIcon,
        iconSize = iconSize,
        iconColor = iconColor,
        count = count,
        focusRing = focusRing,
        itemShape = itemShape,
        itemPadding = itemPadding,
        itemGap = itemGap,
        itemHover = itemHover,
        textStyle = textStyle,
        textColor = textColor,
        doneColor = doneColor,
        doneDecoration = doneDecoration,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        pendingIcon = pendingIcon,
        activeIcon = activeIcon,
        doneIcon = doneIcon,
        pendingColor = pendingColor,
        activeColor = activeColor,
        doneIconColor = doneIconColor,
        action = action,
        pendingLabel = pendingLabel,
        activeLabel = activeLabel,
        doneLabel = doneLabel,
    )

    override fun equals(other: Any?): Boolean = other is QueueStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "QueueStyle(" +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "sectionGap=$sectionGap, " +
        "collapsible=$collapsible, " +
        "headerHeight=$headerHeight, " +
        "headerGap=$headerGap, " +
        "headerStyle=$headerStyle, " +
        "headerColor=$headerColor, " +
        "expandedIcon=$expandedIcon, " +
        "collapsedIcon=$collapsedIcon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "count=$count, " +
        "focusRing=$focusRing, " +
        "itemShape=$itemShape, " +
        "itemPadding=$itemPadding, " +
        "itemGap=$itemGap, " +
        "itemHover=$itemHover, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "doneColor=$doneColor, " +
        "doneDecoration=$doneDecoration, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "pendingIcon=$pendingIcon, " +
        "activeIcon=$activeIcon, " +
        "doneIcon=$doneIcon, " +
        "pendingColor=$pendingColor, " +
        "activeColor=$activeColor, " +
        "doneIconColor=$doneIconColor, " +
        "action=$action, " +
        "pendingLabel=$pendingLabel, " +
        "activeLabel=$activeLabel, " +
        "doneLabel=$doneLabel)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        shape,
        padding,
        sectionGap,
        collapsible,
        headerHeight,
        headerGap,
        headerStyle,
        headerColor,
        expandedIcon,
        collapsedIcon,
        iconSize,
        iconColor,
        count,
        focusRing,
        itemShape,
        itemPadding,
        itemGap,
        itemHover,
        textStyle,
        textColor,
        doneColor,
        doneDecoration,
        descriptionStyle,
        descriptionColor,
        pendingIcon,
        activeIcon,
        doneIcon,
        pendingColor,
        activeColor,
        doneIconColor,
        action,
        pendingLabel,
        activeLabel,
        doneLabel,
    )
}
