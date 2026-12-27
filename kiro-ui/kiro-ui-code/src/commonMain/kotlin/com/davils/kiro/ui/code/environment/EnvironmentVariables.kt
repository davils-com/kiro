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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.copy.CodeCopyButton
import com.davils.kiro.ui.code.primitive.ToneBadge
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.switch.SwitchSize
import com.davils.kiro.ui.components.switch.SwitchStyleKey
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Eye
import com.davils.kiro.ui.icons.lucide.EyeOff
import com.davils.kiro.ui.icons.lucide.Lucide

private const val NAME_FRACTION: Float = 0.4f
private const val MASK_POINT: Int = 0x2022
private const val MASK_LENGTH: Int = 12

/**
 * A card that lists the variables of an environment by name, with their values hidden behind a mask.
 *
 * A switch shows every value at once; each value has a button that shows or hides it and one that copies it. A double
 * click on the first one hides a value that was shown, and does not show it again. The mask has the same length for
 * every value, so it tells nothing about it. A value appears on the screen only while it is shown and goes to the
 * clipboard only when its copy button is pressed: no label, announcement or `toString` of this component carries a
 * value. The clipboard gets a value as a secret, which its history and its synchronization with other devices are
 * asked to leave out, and lets go of it after [EnvironmentVariablesStyle.secretDuration].
 *
 * @param variables the variables, in the order in which they are listed.
 * @param modifier the modifier of the card.
 * @param title the title of the card.
 * @param visibility which values are shown, remembered and none by default.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun EnvironmentVariables(
    variables: List<EnvironmentVariable>,
    modifier: Modifier = Modifier,
    title: String = CodeTexts.environment.title.text(),
    visibility: EnvironmentVisibility = rememberEnvironmentVisibility(),
    style: EnvironmentVariablesStyle = environmentVariablesStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(modifier = modifier.then(card.padding(style.padding))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = style.gap),
            horizontalArrangement = Arrangement.spacedBy(style.rowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, modifier = Modifier.weight(1f), style = style.titleStyle, color = style.titleColor)
            Text(
                text = style.showAllLabel,
                modifier = Modifier.clearAndSetSemantics {},
                style = style.showAllStyle,
                color = style.showAllColor,
            )
            Switch(
                checked = visibility.isAllShown,
                onCheckedChange = { isShown -> visibility.isAllShown = isShown },
                modifier = Modifier.semantics { contentDescription = style.showAllLabel },
                style = style.switch,
            )
        }
        variables.forEach { variable -> Variable(variable = variable, visibility = visibility, style = style) }
    }
}

@Composable
private fun Variable(
    variable: EnvironmentVariable,
    visibility: EnvironmentVisibility,
    style: EnvironmentVariablesStyle,
) {
    val line = Modifier.drawBehind {
        drawLine(
            color = style.separator.color,
            start = Offset.Zero,
            end = Offset(x = size.width, y = 0f),
            strokeWidth = style.separator.width.toPx(),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth().then(line).padding(vertical = style.rowPadding),
        horizontalArrangement = Arrangement.spacedBy(style.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(style.nameFraction),
            horizontalArrangement = Arrangement.spacedBy(style.rowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = variable.name,
                modifier = Modifier.weight(weight = 1f, fill = false),
                style = style.nameStyle,
                color = style.nameColor,
            )
            if (variable.isRequired) {
                ToneBadge(text = style.requiredLabel, tone = style.requiredTone, style = style.badge)
            }
        }
        Box(modifier = Modifier.weight(1f - style.nameFraction)) {
            Value(value = variable.value, isShown = visibility.isShown(variable.name), style = style)
        }
        variable.value?.let { secret ->
            Actions(name = variable.name, secret = secret, visibility = visibility, style = style)
        }
    }
}

@Composable
private fun Value(value: String?, isShown: Boolean, style: EnvironmentVariablesStyle) {
    if (value == null) {
        Text(text = style.unsetLabel, style = style.valueStyle, color = style.unsetColor)
        return
    }
    if (isShown) {
        Text(text = value, style = style.valueStyle, color = style.valueColor)
        return
    }
    Text(
        text = style.maskCharacter.toString().repeat(style.maskLength),
        modifier = Modifier.clearAndSetSemantics { contentDescription = style.hiddenLabel },
        style = style.valueStyle,
        color = style.maskColor,
    )
}

@Composable
private fun Actions(name: String, secret: String, visibility: EnvironmentVisibility, style: EnvironmentVariablesStyle) {
    val isShown = visibility.isShown(name)
    val label = style.hideLabel(name).takeIf { isShown } ?: style.showLabel(name)
    val copy = remember(style, name) { style.copyButton.copy(copyLabel = style.copyLabel(name)) }
    val guard = rememberPressGuard(name to isShown)
    Button(
        onClick = { guard.act { visibility.toggle(name) } },
        modifier = Modifier.guardedBy(guard).semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
        enabled = !visibility.isAllShown,
        style = style.action,
    ) {
        Icon(icon = style.hideIcon.takeIf { isShown } ?: style.showIcon, placement = IconPlacement.Inline)
    }
    CodeCopyButton(style = copy, secretDuration = style.secretDuration) { secret }
}

internal fun defaultEnvironmentStyle(theme: Theme): EnvironmentVariablesStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.environment
    val formats = theme.formats
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.hairline)
    return EnvironmentVariablesStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        showAllLabel = texts.showAll.text(formats),
        showAllStyle = theme.textStyleOf(size = scale.xs),
        showAllColor = colors.content.subtle,
        switch = theme.components.resolve(SwitchStyleKey, theme).resolve(theme, SwitchSize.Sm),
        separator = hairline,
        rowGap = theme.spacing(steps = 2f),
        rowPadding = theme.spacing(steps = 2f),
        nameFraction = NAME_FRACTION,
        nameStyle = theme.codeStyleOf(size = scale.xs, weight = FontWeight.Medium),
        nameColor = colors.content.strong,
        valueStyle = theme.codeStyleOf(size = scale.xs),
        valueColor = colors.content.default,
        maskColor = colors.content.subtle,
        maskCharacter = Char(MASK_POINT),
        maskLength = MASK_LENGTH,
        hiddenLabel = texts.hidden.text(formats),
        unsetLabel = texts.unset.text(formats),
        unsetColor = colors.content.subtle,
        badge = theme.components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Outline),
        requiredTone = colors.status.warning,
        requiredLabel = texts.required.text(formats),
        action = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        showIcon = Lucide.Eye,
        hideIcon = Lucide.EyeOff,
        showLabel = { name -> texts.show(name = name).text(formats) },
        hideLabel = { name -> texts.hide(name = name).text(formats) },
        copyLabel = { name -> texts.copy(name = name).text(formats) },
        copyButton = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default),
    )
}
