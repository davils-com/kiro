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

package com.davils.kiro.ui.code.console

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of the messages of a console, such as a `SandboxRun` or a `WebPreview` shows them.
 *
 * @property shape the shape of the console.
 * @property container the background color of the console.
 * @property border the border of the console.
 * @property padding the padding around the messages.
 * @property height the greatest height of the console, beyond which the messages scroll.
 * @property label the spoken name of the messages.
 * @property lineStyle the text style of a message.
 * @property logColor the color of a message of the level log.
 * @property warnColor the color of a warning.
 * @property errorColor the color of an error.
 * @property warnContainer the background color of a warning.
 * @property errorContainer the background color of an error.
 * @property warnIcon the icon in front of a warning.
 * @property errorIcon the icon in front of an error.
 * @property iconSize the size of the icons, which grows with the text.
 * @property warnLabel the spoken name of the icon of a warning.
 * @property errorLabel the spoken name of the icon of an error.
 * @property linePadding the padding around a message.
 * @property lineGap the space between the icon and the text of a message.
 * @property emptyLabel the text of a console without messages.
 * @property emptyColor the color of the text of a console without messages.
 * @property lineStep how far the arrow keys scroll the messages.
 * @property focusColor the color of the outline of the messages while they have the focus.
 * @property focusWidth the width of the outline of the messages while they have the focus.
 * @since 1.0.0
 */
@Immutable
public class ConsoleStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: PaddingValues,
    public val height: Dp,
    public val label: String,
    public val lineStyle: TextStyle,
    public val logColor: Color,
    public val warnColor: Color,
    public val errorColor: Color,
    public val warnContainer: Color,
    public val errorContainer: Color,
    public val warnIcon: IconGraphic,
    public val errorIcon: IconGraphic,
    public val iconSize: Dp,
    public val warnLabel: String,
    public val errorLabel: String,
    public val linePadding: PaddingValues,
    public val lineGap: Dp,
    public val emptyLabel: String,
    public val emptyColor: Color,
    public val lineStep: Dp,
    public val focusColor: Color,
    public val focusWidth: Dp,
) {
    /**
     * Returns a copy of this [ConsoleStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: PaddingValues = this.padding,
        height: Dp = this.height,
        label: String = this.label,
        lineStyle: TextStyle = this.lineStyle,
        logColor: Color = this.logColor,
        warnColor: Color = this.warnColor,
        errorColor: Color = this.errorColor,
        warnContainer: Color = this.warnContainer,
        errorContainer: Color = this.errorContainer,
        warnIcon: IconGraphic = this.warnIcon,
        errorIcon: IconGraphic = this.errorIcon,
        iconSize: Dp = this.iconSize,
        warnLabel: String = this.warnLabel,
        errorLabel: String = this.errorLabel,
        linePadding: PaddingValues = this.linePadding,
        lineGap: Dp = this.lineGap,
        emptyLabel: String = this.emptyLabel,
        emptyColor: Color = this.emptyColor,
        lineStep: Dp = this.lineStep,
        focusColor: Color = this.focusColor,
        focusWidth: Dp = this.focusWidth,
    ): ConsoleStyle = ConsoleStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        height = height,
        label = label,
        lineStyle = lineStyle,
        logColor = logColor,
        warnColor = warnColor,
        errorColor = errorColor,
        warnContainer = warnContainer,
        errorContainer = errorContainer,
        warnIcon = warnIcon,
        errorIcon = errorIcon,
        iconSize = iconSize,
        warnLabel = warnLabel,
        errorLabel = errorLabel,
        linePadding = linePadding,
        lineGap = lineGap,
        emptyLabel = emptyLabel,
        emptyColor = emptyColor,
        lineStep = lineStep,
        focusColor = focusColor,
        focusWidth = focusWidth,
    )

    override fun equals(other: Any?): Boolean = other is ConsoleStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ConsoleStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "height=$height, " +
        "label=$label, " +
        "lineStyle=$lineStyle, " +
        "logColor=$logColor, " +
        "warnColor=$warnColor, " +
        "errorColor=$errorColor, " +
        "warnContainer=$warnContainer, " +
        "errorContainer=$errorContainer, " +
        "warnIcon=$warnIcon, " +
        "errorIcon=$errorIcon, " +
        "iconSize=$iconSize, " +
        "warnLabel=$warnLabel, " +
        "errorLabel=$errorLabel, " +
        "linePadding=$linePadding, " +
        "lineGap=$lineGap, " +
        "emptyLabel=$emptyLabel, " +
        "emptyColor=$emptyColor, " +
        "lineStep=$lineStep, " +
        "focusColor=$focusColor, " +
        "focusWidth=$focusWidth)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        height,
        label,
        lineStyle,
        logColor,
        warnColor,
        errorColor,
        warnContainer,
        errorContainer,
        warnIcon,
        errorIcon,
        iconSize,
        warnLabel,
        errorLabel,
        linePadding,
        lineGap,
        emptyLabel,
        emptyColor,
        lineStep,
        focusColor,
        focusWidth,
    )
}
