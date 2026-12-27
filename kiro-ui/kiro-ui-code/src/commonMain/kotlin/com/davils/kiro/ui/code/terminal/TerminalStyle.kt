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

package com.davils.kiro.ui.code.terminal

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Terminal].
 *
 * @property shape the shape of the terminal.
 * @property container the background color of the terminal.
 * @property border the border of the terminal.
 * @property headerPadding the padding inside the header.
 * @property headerGap the space between the parts of the header.
 * @property icon the icon before the title.
 * @property iconSize the size of the icon before the title.
 * @property iconColor the color of the icon before the title.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property separator the line between the header and the output.
 * @property copyButton the icons, the labels and the timing of the button that copies the output, and the number of
 * characters after which a very long line of the output continues in the next row.
 * @property action the look of the buttons that clear the output and scroll to its end.
 * @property clearIcon the icon of the button that clears the output.
 * @property clearLabel the spoken label of the button that clears the output.
 * @property endIcon the icon of the button that scrolls to the end of the output.
 * @property endLabel the spoken label of the button that scrolls to the end of the output.
 * @property outputPadding the padding around the output.
 * @property outputHeight the greatest height of the output, beyond which it scrolls.
 * @property outputLabel the spoken name of the output.
 * @property lineStyle the text style of a line of the output and of the input.
 * @property lineColor the color of text without an ANSI color.
 * @property dimColor the color of dim text without an ANSI color.
 * @property palette the colors of the ANSI escape codes.
 * @property lineStep how far the arrow keys scroll the output.
 * @property focusColor the color of the outline while the output or the input shows the keyboard focus.
 * @property focusWidth the width of the outline while the output or the input shows the keyboard focus.
 * @property focusShape the shape of the outline while the output or the input shows the keyboard focus.
 * @property prompt the text before the input.
 * @property promptColor the color of the text before the input.
 * @property inputColor the color of the typed input.
 * @property inputLabel the spoken name of the input.
 * @property inputGap the space between the prompt and the input.
 * @property cursorColor the color of the cursor of the input and of the block that shows that output still streams.
 * @property cursorWidth the width of the block that shows that output still streams.
 * @property cursorHeight the height of the block that shows that output still streams, which grows with the text.
 * @since 1.0.0
 */
@Immutable
public class TerminalStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val headerPadding: PaddingValues,
    public val headerGap: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val separator: Border,
    public val copyButton: CodeBlockStyle,
    public val action: ButtonStyle,
    public val clearIcon: IconGraphic,
    public val clearLabel: String,
    public val endIcon: IconGraphic,
    public val endLabel: String,
    public val outputPadding: PaddingValues,
    public val outputHeight: Dp,
    public val outputLabel: String,
    public val lineStyle: TextStyle,
    public val lineColor: Color,
    public val dimColor: Color,
    public val palette: AnsiPalette,
    public val lineStep: Dp,
    public val focusColor: Color,
    public val focusWidth: Dp,
    public val focusShape: Shape,
    public val prompt: String,
    public val promptColor: Color,
    public val inputColor: Color,
    public val inputLabel: String,
    public val inputGap: Dp,
    public val cursorColor: Color,
    public val cursorWidth: Dp,
    public val cursorHeight: Dp,
) {
    /**
     * Returns a copy of this [TerminalStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        headerPadding: PaddingValues = this.headerPadding,
        headerGap: Dp = this.headerGap,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        separator: Border = this.separator,
        copyButton: CodeBlockStyle = this.copyButton,
        action: ButtonStyle = this.action,
        clearIcon: IconGraphic = this.clearIcon,
        clearLabel: String = this.clearLabel,
        endIcon: IconGraphic = this.endIcon,
        endLabel: String = this.endLabel,
        outputPadding: PaddingValues = this.outputPadding,
        outputHeight: Dp = this.outputHeight,
        outputLabel: String = this.outputLabel,
        lineStyle: TextStyle = this.lineStyle,
        lineColor: Color = this.lineColor,
        dimColor: Color = this.dimColor,
        palette: AnsiPalette = this.palette,
        lineStep: Dp = this.lineStep,
        focusColor: Color = this.focusColor,
        focusWidth: Dp = this.focusWidth,
        focusShape: Shape = this.focusShape,
        prompt: String = this.prompt,
        promptColor: Color = this.promptColor,
        inputColor: Color = this.inputColor,
        inputLabel: String = this.inputLabel,
        inputGap: Dp = this.inputGap,
        cursorColor: Color = this.cursorColor,
        cursorWidth: Dp = this.cursorWidth,
        cursorHeight: Dp = this.cursorHeight,
    ): TerminalStyle = TerminalStyle(
        shape = shape,
        container = container,
        border = border,
        headerPadding = headerPadding,
        headerGap = headerGap,
        icon = icon,
        iconSize = iconSize,
        iconColor = iconColor,
        titleStyle = titleStyle,
        titleColor = titleColor,
        separator = separator,
        copyButton = copyButton,
        action = action,
        clearIcon = clearIcon,
        clearLabel = clearLabel,
        endIcon = endIcon,
        endLabel = endLabel,
        outputPadding = outputPadding,
        outputHeight = outputHeight,
        outputLabel = outputLabel,
        lineStyle = lineStyle,
        lineColor = lineColor,
        dimColor = dimColor,
        palette = palette,
        lineStep = lineStep,
        focusColor = focusColor,
        focusWidth = focusWidth,
        focusShape = focusShape,
        prompt = prompt,
        promptColor = promptColor,
        inputColor = inputColor,
        inputLabel = inputLabel,
        inputGap = inputGap,
        cursorColor = cursorColor,
        cursorWidth = cursorWidth,
        cursorHeight = cursorHeight,
    )

    override fun equals(other: Any?): Boolean = other is TerminalStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TerminalStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "headerPadding=$headerPadding, " +
        "headerGap=$headerGap, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "separator=$separator, " +
        "copyButton=$copyButton, " +
        "action=$action, " +
        "clearIcon=$clearIcon, " +
        "clearLabel=$clearLabel, " +
        "endIcon=$endIcon, " +
        "endLabel=$endLabel, " +
        "outputPadding=$outputPadding, " +
        "outputHeight=$outputHeight, " +
        "outputLabel=$outputLabel, " +
        "lineStyle=$lineStyle, " +
        "lineColor=$lineColor, " +
        "dimColor=$dimColor, " +
        "palette=$palette, " +
        "lineStep=$lineStep, " +
        "focusColor=$focusColor, " +
        "focusWidth=$focusWidth, " +
        "focusShape=$focusShape, " +
        "prompt=$prompt, " +
        "promptColor=$promptColor, " +
        "inputColor=$inputColor, " +
        "inputLabel=$inputLabel, " +
        "inputGap=$inputGap, " +
        "cursorColor=$cursorColor, " +
        "cursorWidth=$cursorWidth, " +
        "cursorHeight=$cursorHeight)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        headerPadding,
        headerGap,
        icon,
        iconSize,
        iconColor,
        titleStyle,
        titleColor,
        separator,
        copyButton,
        action,
        clearIcon,
        clearLabel,
        endIcon,
        endLabel,
        outputPadding,
        outputHeight,
        outputLabel,
        lineStyle,
        lineColor,
        dimColor,
        palette,
        lineStep,
        focusColor,
        focusWidth,
        focusShape,
        prompt,
        promptColor,
        inputColor,
        inputLabel,
        inputGap,
        cursorColor,
        cursorWidth,
        cursorHeight,
    )
}
