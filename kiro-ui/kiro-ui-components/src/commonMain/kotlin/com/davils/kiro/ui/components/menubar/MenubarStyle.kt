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

package com.davils.kiro.ui.components.menubar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.menu.MenuStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a [Menubar], its triggers and its menus.
 *
 * @property height the height of the menubar.
 * @property padding the padding inside the border of the menubar.
 * @property gap the space between the triggers.
 * @property shape the shape of the menubar.
 * @property border the border of the menubar.
 * @property triggerShape the shape of the background of a trigger.
 * @property triggerHorizontalPadding the padding at the start and the end of a trigger.
 * @property triggerVerticalPadding the padding at the top and the bottom of a trigger.
 * @property triggerTextStyle the text style of the label of a trigger.
 * @property triggerActive the background color of a trigger whose menu is open, that is under the pointer or that
 * shows focus.
 * @property letterStyle the look of the letter of a label that opens its menu, while the letters are shown.
 * @property collapsedIcon the icon of the button that stands for the menus of a collapsed menubar.
 * @property collapsedIconSize the size of that icon.
 * @property menuMinWidth the minimum width of a menu.
 * @property sideOffset the distance between a trigger and its menu.
 * @property alignOffset the offset of a menu from the start of its trigger, along the menubar.
 * @property menu the look of the menus, whose disabled alpha also dims a disabled trigger.
 * @since 1.0.0
 */
@Immutable
public class MenubarStyle(
    public val height: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val shape: Shape,
    public val border: Border,
    public val triggerShape: Shape,
    public val triggerHorizontalPadding: Dp,
    public val triggerVerticalPadding: Dp,
    public val triggerTextStyle: TextStyle,
    public val triggerActive: Color,
    public val letterStyle: SpanStyle,
    public val collapsedIcon: IconGraphic,
    public val collapsedIconSize: Dp,
    public val menuMinWidth: Dp,
    public val sideOffset: Dp,
    public val alignOffset: Dp,
    public val menu: MenuStyle,
) {
    /**
     * Returns a copy of this [MenubarStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        shape: Shape = this.shape,
        border: Border = this.border,
        triggerShape: Shape = this.triggerShape,
        triggerHorizontalPadding: Dp = this.triggerHorizontalPadding,
        triggerVerticalPadding: Dp = this.triggerVerticalPadding,
        triggerTextStyle: TextStyle = this.triggerTextStyle,
        triggerActive: Color = this.triggerActive,
        letterStyle: SpanStyle = this.letterStyle,
        collapsedIcon: IconGraphic = this.collapsedIcon,
        collapsedIconSize: Dp = this.collapsedIconSize,
        menuMinWidth: Dp = this.menuMinWidth,
        sideOffset: Dp = this.sideOffset,
        alignOffset: Dp = this.alignOffset,
        menu: MenuStyle = this.menu,
    ): MenubarStyle = MenubarStyle(
        height = height,
        padding = padding,
        gap = gap,
        shape = shape,
        border = border,
        triggerShape = triggerShape,
        triggerHorizontalPadding = triggerHorizontalPadding,
        triggerVerticalPadding = triggerVerticalPadding,
        triggerTextStyle = triggerTextStyle,
        triggerActive = triggerActive,
        letterStyle = letterStyle,
        collapsedIcon = collapsedIcon,
        collapsedIconSize = collapsedIconSize,
        menuMinWidth = menuMinWidth,
        sideOffset = sideOffset,
        alignOffset = alignOffset,
        menu = menu,
    )

    override fun equals(other: Any?): Boolean = other is MenubarStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MenubarStyle(" +
        "height=$height, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "shape=$shape, " +
        "border=$border, " +
        "triggerShape=$triggerShape, " +
        "triggerHorizontalPadding=$triggerHorizontalPadding, " +
        "triggerVerticalPadding=$triggerVerticalPadding, " +
        "triggerTextStyle=$triggerTextStyle, " +
        "triggerActive=$triggerActive, " +
        "letterStyle=$letterStyle, " +
        "collapsedIcon=$collapsedIcon, " +
        "collapsedIconSize=$collapsedIconSize, " +
        "menuMinWidth=$menuMinWidth, " +
        "sideOffset=$sideOffset, " +
        "alignOffset=$alignOffset, " +
        "menu=$menu)"

    private fun values(): List<Any?> = listOf(
        height,
        padding,
        gap,
        shape,
        border,
        triggerShape,
        triggerHorizontalPadding,
        triggerVerticalPadding,
        triggerTextStyle,
        triggerActive,
        letterStyle,
        collapsedIcon,
        collapsedIconSize,
        menuMinWidth,
        sideOffset,
        alignOffset,
        menu,
    )
}
