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

package com.davils.kiro.ui.media.safari

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [Safari] browser frame.
 *
 * @property shape the shape of the window, which also clips its content.
 * @property container the color behind the content of the window.
 * @property border the border of the window, drawn over its content.
 * @property barContainer the color of the toolbar and of the tab strip.
 * @property barBorder the line between the toolbar or the tab strip and the content.
 * @property barHeight the minimum height of the toolbar, which grows with the text.
 * @property barPadding the space before and after the content of the toolbar and of the tab strip.
 * @property barGap the space between the window buttons and the address bar.
 * @property buttonSize the diameter of a window button.
 * @property buttonGap the space between two window buttons.
 * @property buttonColors the colors of the window buttons, one button per color, from the start.
 * @property addressShape the shape of the address bar.
 * @property addressContainer the color of the address bar.
 * @property addressBorder the border of the address bar.
 * @property addressHeight the minimum height of the address bar, which grows with the text.
 * @property addressPadding the space before and after the address.
 * @property addressWidth the widest the address bar becomes.
 * @property addressStyle the text style of the address.
 * @property addressColor the color of the address.
 * @property tabHeight the minimum height of a tab, which grows with the text.
 * @property tabPadding the space before and after the title of a tab.
 * @property tabGap the space between two tabs.
 * @property tabShape the shape of the selected tab.
 * @property tabStyle the text style of the title of a tab.
 * @property tabColor the color of the title of a tab that is not selected.
 * @property selectedTabColor the color of the title of the selected tab.
 * @property selectedTabContainer the color behind the selected tab.
 * @property selectedTabBorder the border of the selected tab.
 * @since 1.0.0
 */
@Immutable
public class SafariStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val barContainer: Color,
    public val barBorder: Border,
    public val barHeight: Dp,
    public val barPadding: Dp,
    public val barGap: Dp,
    public val buttonSize: Dp,
    public val buttonGap: Dp,
    public val buttonColors: List<Color>,
    public val addressShape: Shape,
    public val addressContainer: Color,
    public val addressBorder: Border,
    public val addressHeight: Dp,
    public val addressPadding: Dp,
    public val addressWidth: Dp,
    public val addressStyle: TextStyle,
    public val addressColor: Color,
    public val tabHeight: Dp,
    public val tabPadding: Dp,
    public val tabGap: Dp,
    public val tabShape: Shape,
    public val tabStyle: TextStyle,
    public val tabColor: Color,
    public val selectedTabColor: Color,
    public val selectedTabContainer: Color,
    public val selectedTabBorder: Border,
) {
    /**
     * Returns a copy of this [SafariStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        barContainer: Color = this.barContainer,
        barBorder: Border = this.barBorder,
        barHeight: Dp = this.barHeight,
        barPadding: Dp = this.barPadding,
        barGap: Dp = this.barGap,
        buttonSize: Dp = this.buttonSize,
        buttonGap: Dp = this.buttonGap,
        buttonColors: List<Color> = this.buttonColors,
        addressShape: Shape = this.addressShape,
        addressContainer: Color = this.addressContainer,
        addressBorder: Border = this.addressBorder,
        addressHeight: Dp = this.addressHeight,
        addressPadding: Dp = this.addressPadding,
        addressWidth: Dp = this.addressWidth,
        addressStyle: TextStyle = this.addressStyle,
        addressColor: Color = this.addressColor,
        tabHeight: Dp = this.tabHeight,
        tabPadding: Dp = this.tabPadding,
        tabGap: Dp = this.tabGap,
        tabShape: Shape = this.tabShape,
        tabStyle: TextStyle = this.tabStyle,
        tabColor: Color = this.tabColor,
        selectedTabColor: Color = this.selectedTabColor,
        selectedTabContainer: Color = this.selectedTabContainer,
        selectedTabBorder: Border = this.selectedTabBorder,
    ): SafariStyle = SafariStyle(
        shape = shape,
        container = container,
        border = border,
        barContainer = barContainer,
        barBorder = barBorder,
        barHeight = barHeight,
        barPadding = barPadding,
        barGap = barGap,
        buttonSize = buttonSize,
        buttonGap = buttonGap,
        buttonColors = buttonColors,
        addressShape = addressShape,
        addressContainer = addressContainer,
        addressBorder = addressBorder,
        addressHeight = addressHeight,
        addressPadding = addressPadding,
        addressWidth = addressWidth,
        addressStyle = addressStyle,
        addressColor = addressColor,
        tabHeight = tabHeight,
        tabPadding = tabPadding,
        tabGap = tabGap,
        tabShape = tabShape,
        tabStyle = tabStyle,
        tabColor = tabColor,
        selectedTabColor = selectedTabColor,
        selectedTabContainer = selectedTabContainer,
        selectedTabBorder = selectedTabBorder,
    )

    override fun equals(other: Any?): Boolean = other is SafariStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SafariStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "barContainer=$barContainer, " +
        "barBorder=$barBorder, " +
        "barHeight=$barHeight, " +
        "barPadding=$barPadding, " +
        "barGap=$barGap, " +
        "buttonSize=$buttonSize, " +
        "buttonGap=$buttonGap, " +
        "buttonColors=$buttonColors, " +
        "addressShape=$addressShape, " +
        "addressContainer=$addressContainer, " +
        "addressBorder=$addressBorder, " +
        "addressHeight=$addressHeight, " +
        "addressPadding=$addressPadding, " +
        "addressWidth=$addressWidth, " +
        "addressStyle=$addressStyle, " +
        "addressColor=$addressColor, " +
        "tabHeight=$tabHeight, " +
        "tabPadding=$tabPadding, " +
        "tabGap=$tabGap, " +
        "tabShape=$tabShape, " +
        "tabStyle=$tabStyle, " +
        "tabColor=$tabColor, " +
        "selectedTabColor=$selectedTabColor, " +
        "selectedTabContainer=$selectedTabContainer, " +
        "selectedTabBorder=$selectedTabBorder)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        barContainer,
        barBorder,
        barHeight,
        barPadding,
        barGap,
        buttonSize,
        buttonGap,
        buttonColors,
        addressShape,
        addressContainer,
        addressBorder,
        addressHeight,
        addressPadding,
        addressWidth,
        addressStyle,
        addressColor,
        tabHeight,
        tabPadding,
        tabGap,
        tabShape,
        tabStyle,
        tabColor,
        selectedTabColor,
        selectedTabContainer,
        selectedTabBorder,
    )
}
