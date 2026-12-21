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

package com.davils.kiro.ui.ai.agent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.accordion.Accordion
import com.davils.kiro.ui.components.accordion.AccordionStyles
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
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
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows how an assistant is set up in a card: its name and model, its instructions behind a heading that folds, the
 * tools it may call in an accordion with the schema of each, and the schema of the answer it has to give.
 *
 * A part without a value, such as an empty list of tools, is left out; a tool without a schema opens to nothing.
 *
 * @param profile the name, the model, the instructions, the tools and the schema of the answer of the assistant.
 * @param instructionsExpanded whether the instructions are shown.
 * @param onInstructionsExpandedChange called with the new value when the heading asks to show or hide the instructions.
 * @param expandedTools the names of the tools whose schema is shown.
 * @param onExpandedToolsChange called with the new names when a tool asks to show or hide its schema.
 * @param modifier the modifier of the card, which fills the width of its parent.
 * @param style the look and the texts of the agent.
 * @since 1.0.0
 */
@Composable
public fun Agent(
    profile: AgentProfile,
    instructionsExpanded: Boolean,
    onInstructionsExpandedChange: (Boolean) -> Unit,
    expandedTools: Set<String>,
    onExpandedToolsChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    style: AgentStyle = agentStyle(),
) {
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(style.padding),
        ),
        verticalArrangement = Arrangement.spacedBy(style.sectionGap),
    ) {
        AgentHeader(profile = profile, style = style)
        if (profile.instructions.isNotEmpty()) {
            Disclosure(
                expanded = instructionsExpanded,
                onExpandedChange = onInstructionsExpandedChange,
                style = style.disclosure,
                header = { Text(text = style.instructionsLabel, style = style.labelStyle) },
            ) {
                Text(text = profile.instructions, style = style.instructionsStyle, color = style.instructionsColor)
            }
        }
        if (profile.tools.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(style.labelGap)) {
                Label(text = style.toolsLabel, style = style)
                val onChange = onExpandedToolsChange
                Tools(tools = profile.tools, expanded = expandedTools, onExpandedChange = onChange, style = style)
            }
        }
        if (profile.outputSchema.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(style.labelGap)) {
                Label(text = style.outputLabel, style = style)
                Schema(schema = profile.outputSchema, style = style)
            }
        }
    }
}

@Composable
private fun AgentHeader(profile: AgentProfile, style: AgentStyle) {
    Row(horizontalArrangement = Arrangement.spacedBy(style.headerGap), verticalAlignment = Alignment.CenterVertically) {
        val icon = IconStyle(size = style.iconSize.scaledWithText())
        Icon(icon = style.icon, contentDescription = null, style = icon)
        Text(text = profile.name, modifier = Modifier.weight(1f).semantics { heading() }, style = style.nameStyle)
        if (profile.model.isNotEmpty()) Badge(style = style.modelBadge) { Text(text = profile.model) }
    }
}

@Composable
private fun Label(text: String, style: AgentStyle) {
    Text(text = text, modifier = Modifier.semantics { heading() }, style = style.labelStyle, color = style.labelColor)
}

@Composable
private fun Tools(
    tools: List<AgentTool>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    style: AgentStyle,
) {
    Accordion(expanded = expanded, onExpandedChange = onExpandedChange, isMultiple = true, style = style.accordion) {
        tools.forEach { tool ->
            item(
                value = tool.name,
                trigger = {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = tool.name, style = style.toolNameStyle)
                        val color = style.toolDescriptionColor
                        if (tool.description.isNotEmpty()) {
                            Text(text = tool.description, style = style.toolDescriptionStyle, color = color)
                        }
                    }
                },
            ) {
                if (tool.schema.isNotEmpty()) Schema(schema = tool.schema, style = style)
            }
        }
    }
}

@Composable
private fun Schema(schema: String, style: AgentStyle) {
    CodeBlock(style = style.code, actions = { CodeBlockCopyButton(value = schema, style = style.code) }) {
        CodeBlockContent(code = schema, isWrapped = true)
    }
}

internal fun defaultAgentStyle(theme: Theme): AgentStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val families = theme.typography.families
    val texts = AiTexts.agent
    val body = TextStyle(fontFamily = families.sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    val small = TextStyle(fontFamily = families.sans, fontSize = scale.xs.fontSize, lineHeight = scale.xs.lineHeight)
    return AgentStyle(
        container = theme.colors.surface.raised,
        border = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
        shape = theme.radii.shape(theme.radii.md),
        padding = theme.spacing(steps = 4f),
        sectionGap = theme.spacing(steps = 3f),
        icon = Lucide.Bot,
        iconSize = size.icon,
        headerGap = size.gap,
        nameStyle = body.copy(fontWeight = FontWeight.SemiBold),
        modelBadge = BadgeStyles.Default.resolve(theme, BadgeVariant.Secondary),
        disclosure = defaultDisclosureStyle(theme),
        instructionsLabel = texts.instructions.text(theme.formats),
        instructionsStyle = body,
        instructionsColor = theme.colors.content.default,
        labelStyle = small.copy(fontWeight = FontWeight.Medium),
        labelColor = theme.colors.content.subtle,
        labelGap = size.gap,
        toolsLabel = texts.tools.text(theme.formats),
        outputLabel = texts.output.text(theme.formats),
        accordion = AccordionStyles.Default.resolve(theme),
        toolNameStyle = body.copy(fontFamily = families.mono),
        toolDescriptionStyle = small,
        toolDescriptionColor = theme.colors.content.subtle,
        code = CodeBlockStyles.Default.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Sm),
    )
}
