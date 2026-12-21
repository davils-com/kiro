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

package com.davils.kiro.ui.ai.tool

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of a [Tool] in one [com.davils.kiro.ui.ai.RunState].
 *
 * @property disclosure the look of the header that shows or hides the call and of the motion of its content.
 * @property container the color of the card.
 * @property border the width and color of the border of the card.
 * @property shape the shape of the card.
 * @property padding the space between the border of the card and its content.
 * @property icon the icon at the start of the header.
 * @property iconSize the size of the icons of the header, which grows with the text.
 * @property nameStyle the text style of the name of the tool.
 * @property stateLabel the text of the badge of the state.
 * @property stateIcon the icon of the badge of the state.
 * @property stateColor the color of the icon of the badge of the state.
 * @property stateSpin how long the icon of the state takes to turn once, or `null` for an icon that stands still.
 * @property stateBadge the look of the badge of the state.
 * @property labelStyle the text style of the headings above the input, the output and the error.
 * @property labelColor the color of the headings above the input, the output and the error.
 * @property parametersLabel the heading above the input.
 * @property resultLabel the heading above the output.
 * @property errorLabel the heading above the error.
 * @property code the look of the code of the input and the output.
 * @property errorCode the look of the code of the error.
 * @property sectionGap the space between the input, the output and the error.
 * @property labelGap the space between a heading and its code.
 * @since 1.0.0
 */
@Immutable
public class ToolStyle(
    public val disclosure: DisclosureStyle,
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val nameStyle: TextStyle,
    public val stateLabel: String,
    public val stateIcon: IconGraphic,
    public val stateColor: Color,
    public val stateSpin: Duration?,
    public val stateBadge: BadgeStyle,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val parametersLabel: String,
    public val resultLabel: String,
    public val errorLabel: String,
    public val code: CodeBlockStyle,
    public val errorCode: CodeBlockStyle,
    public val sectionGap: Dp,
    public val labelGap: Dp,
) {
    /**
     * Returns a copy of this [ToolStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        nameStyle: TextStyle = this.nameStyle,
        stateLabel: String = this.stateLabel,
        stateIcon: IconGraphic = this.stateIcon,
        stateColor: Color = this.stateColor,
        stateSpin: Duration? = this.stateSpin,
        stateBadge: BadgeStyle = this.stateBadge,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        parametersLabel: String = this.parametersLabel,
        resultLabel: String = this.resultLabel,
        errorLabel: String = this.errorLabel,
        code: CodeBlockStyle = this.code,
        errorCode: CodeBlockStyle = this.errorCode,
        sectionGap: Dp = this.sectionGap,
        labelGap: Dp = this.labelGap,
    ): ToolStyle = ToolStyle(
        disclosure = disclosure,
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        icon = icon,
        iconSize = iconSize,
        nameStyle = nameStyle,
        stateLabel = stateLabel,
        stateIcon = stateIcon,
        stateColor = stateColor,
        stateSpin = stateSpin,
        stateBadge = stateBadge,
        labelStyle = labelStyle,
        labelColor = labelColor,
        parametersLabel = parametersLabel,
        resultLabel = resultLabel,
        errorLabel = errorLabel,
        code = code,
        errorCode = errorCode,
        sectionGap = sectionGap,
        labelGap = labelGap,
    )

    override fun equals(other: Any?): Boolean = other is ToolStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ToolStyle(" +
        "disclosure=$disclosure, " +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "nameStyle=$nameStyle, " +
        "stateLabel=$stateLabel, " +
        "stateIcon=$stateIcon, " +
        "stateColor=$stateColor, " +
        "stateSpin=${stateSpin ?: "none"}, " +
        "stateBadge=$stateBadge, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "parametersLabel=$parametersLabel, " +
        "resultLabel=$resultLabel, " +
        "errorLabel=$errorLabel, " +
        "code=$code, " +
        "errorCode=$errorCode, " +
        "sectionGap=$sectionGap, " +
        "labelGap=$labelGap)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        container,
        border,
        shape,
        padding,
        icon,
        iconSize,
        nameStyle,
        stateLabel,
        stateIcon,
        stateColor,
        stateSpin,
        stateBadge,
        labelStyle,
        labelColor,
        parametersLabel,
        resultLabel,
        errorLabel,
        code,
        errorCode,
        sectionGap,
        labelGap,
    )
}
