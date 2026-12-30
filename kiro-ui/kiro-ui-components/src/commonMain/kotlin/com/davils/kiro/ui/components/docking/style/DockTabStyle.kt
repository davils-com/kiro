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

package com.davils.kiro.ui.components.docking.style

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of the tabs of a group in a dock area.
 *
 * @property height the least height of the row of tabs, which grows with the text.
 * @property container the color behind the tabs.
 * @property line the line between the tabs and the content of the group.
 * @property horizontalPadding the space beside the content of a tab.
 * @property gap the space between the parts of a tab.
 * @property maxWidth the greatest width of a title before it is cut.
 * @property textStyle the text style of a title.
 * @property iconSize the size of an icon.
 * @property colors the colors of a tab by its state.
 * @property ringWidth the width of the ring around a tab with the focus of the keyboard.
 * @property indicator the line below the tab that is shown, in the group that was used last.
 * @property restingIndicator the line below the tab that is shown, in every other group.
 * @property close the look of the button that closes a tab and of the one that lists all tabs.
 * @property closeIcon the icon of the button that closes a tab.
 * @property listIcon the icon of the button that lists all tabs.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class DockTabStyle(
    public val height: Dp,
    public val container: Color,
    public val line: Border,
    public val horizontalPadding: Dp,
    public val gap: Dp,
    public val maxWidth: Dp,
    public val textStyle: TextStyle,
    public val iconSize: Dp,
    public val colors: StateColors,
    public val ringWidth: Dp,
    public val indicator: Border,
    public val restingIndicator: Border,
    public val close: ButtonStyle,
    public val closeIcon: IconGraphic,
    public val listIcon: IconGraphic,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param height the least height of the row of tabs, which grows with the text.
     * @param container the color behind the tabs.
     * @param line the line between the tabs and the content of the group.
     * @param horizontalPadding the space beside the content of a tab.
     * @param gap the space between the parts of a tab.
     * @param maxWidth the greatest width of a title before it is cut.
     * @param textStyle the text style of a title.
     * @param iconSize the size of an icon.
     * @param colors the colors of a tab by its state.
     * @param ringWidth the width of the ring around a tab with the focus of the keyboard.
     * @param indicator the line below the tab that is shown, in the group that was used last.
     * @param restingIndicator the line below the tab that is shown, in every other group.
     * @param close the look of the button that closes a tab and of the one that lists all tabs.
     * @param closeIcon the icon of the button that closes a tab.
     * @param listIcon the icon of the button that lists all tabs.
     * @param colorAnimation the animation of the colors between two states.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        container: Color = this.container,
        line: Border = this.line,
        horizontalPadding: Dp = this.horizontalPadding,
        gap: Dp = this.gap,
        maxWidth: Dp = this.maxWidth,
        textStyle: TextStyle = this.textStyle,
        iconSize: Dp = this.iconSize,
        colors: StateColors = this.colors,
        ringWidth: Dp = this.ringWidth,
        indicator: Border = this.indicator,
        restingIndicator: Border = this.restingIndicator,
        close: ButtonStyle = this.close,
        closeIcon: IconGraphic = this.closeIcon,
        listIcon: IconGraphic = this.listIcon,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): DockTabStyle = DockTabStyle(
        height = height,
        container = container,
        line = line,
        horizontalPadding = horizontalPadding,
        gap = gap,
        maxWidth = maxWidth,
        textStyle = textStyle,
        iconSize = iconSize,
        colors = colors,
        ringWidth = ringWidth,
        indicator = indicator,
        restingIndicator = restingIndicator,
        close = close,
        closeIcon = closeIcon,
        listIcon = listIcon,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is DockTabStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockTabStyle(" +
        "height=$height, " +
        "container=$container, " +
        "line=$line, " +
        "horizontalPadding=$horizontalPadding, " +
        "gap=$gap, " +
        "maxWidth=$maxWidth, " +
        "textStyle=$textStyle, " +
        "iconSize=$iconSize, " +
        "colors=$colors, " +
        "ringWidth=$ringWidth, " +
        "indicator=$indicator, " +
        "restingIndicator=$restingIndicator, " +
        "close=$close, " +
        "closeIcon=$closeIcon, " +
        "listIcon=$listIcon, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        container,
        line,
        horizontalPadding,
        gap,
        maxWidth,
        textStyle,
        iconSize,
        colors,
        ringWidth,
        indicator,
        restingIndicator,
        close,
        closeIcon,
        listIcon,
        colorAnimation,
    )
}
