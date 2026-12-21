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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.RunStateLook
import com.davils.kiro.ui.ai.disclosure.StateMark
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyles
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Wrench

/**
 * Shows a call of a tool by an assistant in a card that folds: a header with the name of the tool and a badge of its
 * state and, while expanded, the input of the call and its output or error as code.
 *
 * Nothing is run: the tool shows the values it is given. The badge is said to a screen reader when the state changes.
 *
 * @param name the name of the tool.
 * @param state the state of the call.
 * @param expanded whether the input and the output are shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the input and the output.
 * @param modifier the modifier of the card, which fills the width of its parent.
 * @param call the input, the output and the error of the call; a part with an empty text is left out.
 * @param style the look and the texts of the call, by default those of its [state].
 * @since 1.0.0
 */
@Composable
public fun Tool(
    name: String,
    state: RunState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    call: ToolCall = ToolCall(),
    style: ToolStyle = toolStyle(state),
) {
    val icon = IconStyle(size = style.iconSize.scaledWithText())
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier.then(
            Modifier
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(horizontal = style.padding, vertical = style.padding / 2),
        ),
        header = {
            Icon(icon = style.icon, contentDescription = null, style = icon)
            Text(text = name, modifier = Modifier.weight(1f), style = style.nameStyle)
            Badge(modifier = Modifier.announcedOnChange(style.stateLabel), style = style.stateBadge) {
                val color = style.stateColor
                StateMark(icon = style.stateIcon, color = color, size = style.iconSize, spin = style.stateSpin)
                Text(text = style.stateLabel)
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = style.padding / 2),
            verticalArrangement = Arrangement.spacedBy(style.sectionGap),
        ) {
            CallPart(label = style.parametersLabel, code = call.input, look = style.code, style = style)
            CallPart(label = style.resultLabel, code = call.output, look = style.code, style = style)
            CallPart(label = style.errorLabel, code = call.error, look = style.errorCode, style = style)
        }
    }
}

@Composable
private fun CallPart(label: String, code: String, look: CodeBlockStyle, style: ToolStyle) {
    if (code.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(style.labelGap)) {
        Text(text = label, style = style.labelStyle, color = style.labelColor)
        CodeBlock(style = look, actions = { CodeBlockCopyButton(value = code, style = look) }) {
            CodeBlockContent(code = code, isWrapped = true)
        }
    }
}

internal fun defaultToolStyle(theme: Theme, state: RunState): ToolStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val look = RunStateLook.of(theme = theme, state = state)
    val texts = AiTexts.tool
    val codes = CodeBlockStyles.Default
    return ToolStyle(
        disclosure = defaultDisclosureStyle(theme),
        container = theme.colors.surface.raised,
        border = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
        shape = theme.radii.shape(theme.radii.md),
        padding = theme.spacing(steps = 3f),
        icon = Lucide.Wrench,
        iconSize = size.icon,
        nameStyle = TextStyle(
            fontFamily = sans,
            fontSize = scale.sm.fontSize,
            lineHeight = scale.sm.lineHeight,
            fontWeight = FontWeight.Medium,
        ),
        stateLabel = look.label,
        stateIcon = look.icon,
        stateColor = look.color,
        stateSpin = look.spin,
        stateBadge = BadgeStyles.Default.resolve(theme, BadgeVariant.Outline),
        labelStyle = TextStyle(
            fontFamily = sans,
            fontSize = scale.xs.fontSize,
            lineHeight = scale.xs.lineHeight,
            fontWeight = FontWeight.Medium,
        ),
        labelColor = theme.colors.content.subtle,
        parametersLabel = texts.parameters.text(theme.formats),
        resultLabel = texts.result.text(theme.formats),
        errorLabel = texts.error.text(theme.formats),
        code = codes.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Sm),
        errorCode = codes.resolve(theme, CodeBlockVariant.Destructive, CodeBlockSize.Sm),
        sectionGap = theme.spacing(steps = 3f),
        labelGap = size.gap,
    )
}
