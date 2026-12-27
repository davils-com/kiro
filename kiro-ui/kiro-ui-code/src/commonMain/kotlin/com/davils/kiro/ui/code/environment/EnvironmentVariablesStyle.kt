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

package com.davils.kiro.ui.code.environment

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.components.switch.SwitchStyle
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The look and the texts of [EnvironmentVariables].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property showAllLabel the label of the switch that shows every value.
 * @property showAllStyle the text style of the label of the switch.
 * @property showAllColor the color of the label of the switch.
 * @property switch the look of the switch that shows every value.
 * @property separator the line between the title and the variables and between two variables.
 * @property rowGap the space between the parts of a variable.
 * @property rowPadding the space above and below a variable.
 * @property nameFraction the part of the width that the name of a variable takes, between 0 and 1.
 * @property nameStyle the text style of the name of a variable.
 * @property nameColor the color of the name of a variable.
 * @property valueStyle the text style of a value and of its mask.
 * @property valueColor the color of a shown value.
 * @property maskColor the color of the mask of a hidden value.
 * @property maskCharacter the character the mask of a hidden value is made of.
 * @property maskLength how many characters the mask has, whatever the length of the value.
 * @property hiddenLabel the spoken text of a hidden value.
 * @property unsetLabel the text in place of the value of a variable that has none.
 * @property unsetColor the color of the text in place of a missing value.
 * @property badge the look of the badge of a required variable, which takes its colors from its tone.
 * @property requiredTone the colors of the badge of a required variable.
 * @property requiredLabel the text of the badge of a required variable.
 * @property action the look of the button that shows and hides one value.
 * @property showIcon the icon of the button that shows a hidden value.
 * @property hideIcon the icon of the button that hides a shown value.
 * @property showLabel writes the spoken label of the button that shows the value of a variable from its name.
 * @property hideLabel writes the spoken label of the button that hides the value of a variable from its name.
 * @property copyLabel writes the spoken label of the button that copies the value of a variable from its name.
 * @property copyButton the icons, the copied label and the timing of the button that copies a value.
 * @property secretDuration how long the clipboard holds a copied value, unless something else replaces it before.
 * @since 1.0.0
 */
@Immutable
public class EnvironmentVariablesStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val showAllLabel: String,
    public val showAllStyle: TextStyle,
    public val showAllColor: Color,
    public val switch: SwitchStyle,
    public val separator: Border,
    public val rowGap: Dp,
    public val rowPadding: Dp,
    public val nameFraction: Float,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val maskColor: Color,
    public val maskCharacter: Char,
    public val maskLength: Int,
    public val hiddenLabel: String,
    public val unsetLabel: String,
    public val unsetColor: Color,
    public val badge: BadgeStyle,
    public val requiredTone: StatusColor,
    public val requiredLabel: String,
    public val action: ButtonStyle,
    public val showIcon: IconGraphic,
    public val hideIcon: IconGraphic,
    public val showLabel: (name: String) -> String,
    public val hideLabel: (name: String) -> String,
    public val copyLabel: (name: String) -> String,
    public val copyButton: CodeBlockStyle,
    public val secretDuration: Duration = 1.minutes,
) {
    /**
     * Returns a copy of this [EnvironmentVariablesStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        showAllLabel: String = this.showAllLabel,
        showAllStyle: TextStyle = this.showAllStyle,
        showAllColor: Color = this.showAllColor,
        switch: SwitchStyle = this.switch,
        separator: Border = this.separator,
        rowGap: Dp = this.rowGap,
        rowPadding: Dp = this.rowPadding,
        nameFraction: Float = this.nameFraction,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        maskColor: Color = this.maskColor,
        maskCharacter: Char = this.maskCharacter,
        maskLength: Int = this.maskLength,
        hiddenLabel: String = this.hiddenLabel,
        unsetLabel: String = this.unsetLabel,
        unsetColor: Color = this.unsetColor,
        badge: BadgeStyle = this.badge,
        requiredTone: StatusColor = this.requiredTone,
        requiredLabel: String = this.requiredLabel,
        action: ButtonStyle = this.action,
        showIcon: IconGraphic = this.showIcon,
        hideIcon: IconGraphic = this.hideIcon,
        showLabel: (name: String) -> String = this.showLabel,
        hideLabel: (name: String) -> String = this.hideLabel,
        copyLabel: (name: String) -> String = this.copyLabel,
        copyButton: CodeBlockStyle = this.copyButton,
        secretDuration: Duration = this.secretDuration,
    ): EnvironmentVariablesStyle = EnvironmentVariablesStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        titleStyle = titleStyle,
        titleColor = titleColor,
        showAllLabel = showAllLabel,
        showAllStyle = showAllStyle,
        showAllColor = showAllColor,
        switch = switch,
        separator = separator,
        rowGap = rowGap,
        rowPadding = rowPadding,
        nameFraction = nameFraction,
        nameStyle = nameStyle,
        nameColor = nameColor,
        valueStyle = valueStyle,
        valueColor = valueColor,
        maskColor = maskColor,
        maskCharacter = maskCharacter,
        maskLength = maskLength,
        hiddenLabel = hiddenLabel,
        unsetLabel = unsetLabel,
        unsetColor = unsetColor,
        badge = badge,
        requiredTone = requiredTone,
        requiredLabel = requiredLabel,
        action = action,
        showIcon = showIcon,
        hideIcon = hideIcon,
        showLabel = showLabel,
        hideLabel = hideLabel,
        copyLabel = copyLabel,
        copyButton = copyButton,
        secretDuration = secretDuration,
    )

    override fun equals(other: Any?): Boolean = other is EnvironmentVariablesStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "EnvironmentVariablesStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "showAllLabel=$showAllLabel, " +
        "showAllStyle=$showAllStyle, " +
        "showAllColor=$showAllColor, " +
        "switch=$switch, " +
        "separator=$separator, " +
        "rowGap=$rowGap, " +
        "rowPadding=$rowPadding, " +
        "nameFraction=$nameFraction, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "maskColor=$maskColor, " +
        "maskCharacter=$maskCharacter, " +
        "maskLength=$maskLength, " +
        "hiddenLabel=$hiddenLabel, " +
        "unsetLabel=$unsetLabel, " +
        "unsetColor=$unsetColor, " +
        "badge=$badge, " +
        "requiredTone=$requiredTone, " +
        "requiredLabel=$requiredLabel, " +
        "action=$action, " +
        "showIcon=$showIcon, " +
        "hideIcon=$hideIcon, " +
        "showLabel=$showLabel, " +
        "hideLabel=$hideLabel, " +
        "copyLabel=$copyLabel, " +
        "copyButton=$copyButton, " +
        "secretDuration=$secretDuration)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        titleStyle,
        titleColor,
        showAllLabel,
        showAllStyle,
        showAllColor,
        switch,
        separator,
        rowGap,
        rowPadding,
        nameFraction,
        nameStyle,
        nameColor,
        valueStyle,
        valueColor,
        maskColor,
        maskCharacter,
        maskLength,
        hiddenLabel,
        unsetLabel,
        unsetColor,
        badge,
        requiredTone,
        requiredLabel,
        action,
        showIcon,
        hideIcon,
        showLabel,
        hideLabel,
        copyLabel,
        copyButton,
        secretDuration,
    )
}
