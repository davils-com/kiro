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

package com.davils.kiro.ui.code.webpreview

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.console.ConsoleStyle
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [WebPreview].
 *
 * @property shape the shape of the frame.
 * @property container the background color of the toolbar and the console.
 * @property border the border of the frame.
 * @property toolbarPadding the padding inside the toolbar.
 * @property toolbarGap the space between the parts of the toolbar.
 * @property separator the line between the toolbar, the content and the console.
 * @property navigation the look of the buttons that go back, go forward and reload.
 * @property backIcon the icon of the button that goes back, which is mirrored where the text runs from right to left.
 * @property backLabel the spoken label of the button that goes back.
 * @property forwardIcon the icon of the button that goes forward, which is mirrored where the text runs from right to
 * left.
 * @property forwardLabel the spoken label of the button that goes forward.
 * @property reloadIcon the icon of the button that reloads.
 * @property reloadLabel the spoken label of the button that reloads.
 * @property address the look of the address field.
 * @property addressLabel the spoken name of the address field.
 * @property contentHeight the height of the content.
 * @property contentContainer the background color of the content.
 * @property blankLabel the text of the default content, which shows that no page is loaded.
 * @property blankStyle the text style of the default content.
 * @property blankColor the color of the default content.
 * @property disclosure the look of the row that shows and hides the console.
 * @property consoleTitleStyle the text style of the title of the console and of its count.
 * @property consoleTitleColor the color of the title of the console.
 * @property consoleCountColor the color of the number of messages of the console.
 * @property consolePadding the padding around the row and the messages of the console.
 * @property console the look and the title of the console.
 * @since 1.0.0
 */
@Immutable
public class WebPreviewStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val toolbarPadding: PaddingValues,
    public val toolbarGap: Dp,
    public val separator: Border,
    public val navigation: ButtonStyle,
    public val backIcon: IconGraphic,
    public val backLabel: String,
    public val forwardIcon: IconGraphic,
    public val forwardLabel: String,
    public val reloadIcon: IconGraphic,
    public val reloadLabel: String,
    public val address: InputStyle,
    public val addressLabel: String,
    public val contentHeight: Dp,
    public val contentContainer: Color,
    public val blankLabel: String,
    public val blankStyle: TextStyle,
    public val blankColor: Color,
    public val disclosure: DisclosureStyle,
    public val consoleTitleStyle: TextStyle,
    public val consoleTitleColor: Color,
    public val consoleCountColor: Color,
    public val consolePadding: PaddingValues,
    public val console: ConsoleStyle,
) {
    /**
     * Returns a copy of this [WebPreviewStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        toolbarPadding: PaddingValues = this.toolbarPadding,
        toolbarGap: Dp = this.toolbarGap,
        separator: Border = this.separator,
        navigation: ButtonStyle = this.navigation,
        backIcon: IconGraphic = this.backIcon,
        backLabel: String = this.backLabel,
        forwardIcon: IconGraphic = this.forwardIcon,
        forwardLabel: String = this.forwardLabel,
        reloadIcon: IconGraphic = this.reloadIcon,
        reloadLabel: String = this.reloadLabel,
        address: InputStyle = this.address,
        addressLabel: String = this.addressLabel,
        contentHeight: Dp = this.contentHeight,
        contentContainer: Color = this.contentContainer,
        blankLabel: String = this.blankLabel,
        blankStyle: TextStyle = this.blankStyle,
        blankColor: Color = this.blankColor,
        disclosure: DisclosureStyle = this.disclosure,
        consoleTitleStyle: TextStyle = this.consoleTitleStyle,
        consoleTitleColor: Color = this.consoleTitleColor,
        consoleCountColor: Color = this.consoleCountColor,
        consolePadding: PaddingValues = this.consolePadding,
        console: ConsoleStyle = this.console,
    ): WebPreviewStyle = WebPreviewStyle(
        shape = shape,
        container = container,
        border = border,
        toolbarPadding = toolbarPadding,
        toolbarGap = toolbarGap,
        separator = separator,
        navigation = navigation,
        backIcon = backIcon,
        backLabel = backLabel,
        forwardIcon = forwardIcon,
        forwardLabel = forwardLabel,
        reloadIcon = reloadIcon,
        reloadLabel = reloadLabel,
        address = address,
        addressLabel = addressLabel,
        contentHeight = contentHeight,
        contentContainer = contentContainer,
        blankLabel = blankLabel,
        blankStyle = blankStyle,
        blankColor = blankColor,
        disclosure = disclosure,
        consoleTitleStyle = consoleTitleStyle,
        consoleTitleColor = consoleTitleColor,
        consoleCountColor = consoleCountColor,
        consolePadding = consolePadding,
        console = console,
    )

    override fun equals(other: Any?): Boolean = other is WebPreviewStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WebPreviewStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "toolbarPadding=$toolbarPadding, " +
        "toolbarGap=$toolbarGap, " +
        "separator=$separator, " +
        "navigation=$navigation, " +
        "backIcon=$backIcon, " +
        "backLabel=$backLabel, " +
        "forwardIcon=$forwardIcon, " +
        "forwardLabel=$forwardLabel, " +
        "reloadIcon=$reloadIcon, " +
        "reloadLabel=$reloadLabel, " +
        "address=$address, " +
        "addressLabel=$addressLabel, " +
        "contentHeight=$contentHeight, " +
        "contentContainer=$contentContainer, " +
        "blankLabel=$blankLabel, " +
        "blankStyle=$blankStyle, " +
        "blankColor=$blankColor, " +
        "disclosure=$disclosure, " +
        "consoleTitleStyle=$consoleTitleStyle, " +
        "consoleTitleColor=$consoleTitleColor, " +
        "consoleCountColor=$consoleCountColor, " +
        "consolePadding=$consolePadding, " +
        "console=$console)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        toolbarPadding,
        toolbarGap,
        separator,
        navigation,
        backIcon,
        backLabel,
        forwardIcon,
        forwardLabel,
        reloadIcon,
        reloadLabel,
        address,
        addressLabel,
        contentHeight,
        contentContainer,
        blankLabel,
        blankStyle,
        blankColor,
        disclosure,
        consoleTitleStyle,
        consoleTitleColor,
        consoleCountColor,
        consolePadding,
        console,
    )
}
