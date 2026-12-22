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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockHeader
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockTitle
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.CodeHighlighter
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.tabs.TabsStyleKey
import com.davils.kiro.ui.components.tabs.TabsVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.textStyleOf

/**
 * A collapsible container of one run of code: a header with the title and the state of the run, and tabs that show
 * the code and its output.
 *
 * The sandbox runs nothing: [code], [status] and the [output] come from the caller. The header shows and hides the
 * tabs; [state] holds whether they are shown and which tab is selected, so that a caller can switch to the output
 * when a run starts.
 *
 * @param title the title in the header.
 * @param status the state of the run, shown in a badge of its tone.
 * @param code the code, shown with line numbers and a button that copies it.
 * @param modifier the modifier of the sandbox.
 * @param highlighter colors the lines of the code.
 * @param state whether the tabs are shown and which tab is selected.
 * @param style the look and the texts of the sandbox.
 * @param output the content of the tab of the output; by default a text that there is no output yet.
 * @since 1.0.0
 */
@Composable
public fun Sandbox(
    title: String,
    status: SandboxStatus,
    code: String,
    modifier: Modifier = Modifier,
    highlighter: CodeHighlighter = CodeHighlighter.Plain,
    state: SandboxState = rememberSandboxState(),
    style: SandboxStyle = sandboxStyle(),
    output: @Composable () -> Unit = { SandboxEmptyOutput(style = style) },
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        DisclosureRow(
            isExpanded = state.isExpanded,
            onToggle = { state.isExpanded = !state.isExpanded },
            style = style.disclosure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = title, modifier = Modifier.weight(1f), style = style.titleStyle, color = style.titleColor)
            SandboxStatusBadge(
                status = status,
                badge = style.badge,
                tone = style.statusTone,
                label = style.statusLabel,
            )
        }
        DisclosureContent(isExpanded = state.isExpanded, style = style.disclosure) {
            Tabs(
                selected = state.tab,
                onSelectedChange = { tab -> state.tab = tab },
                modifier = Modifier.fillMaxWidth(),
                style = style.tabs,
            ) {
                val source: @Composable () -> Unit = {
                    SandboxCode(code = code, highlighter = highlighter, style = style)
                }
                tab(value = SandboxTab.Code, content = source) { Text(text = style.codeLabel) }
                tab(value = SandboxTab.Output, content = output) { Text(text = style.outputLabel) }
            }
        }
    }
}

@Composable
private fun SandboxCode(code: String, highlighter: CodeHighlighter, style: SandboxStyle) {
    CodeBlock(modifier = Modifier.fillMaxWidth(), style = style.code) {
        CodeBlockHeader {
            CodeBlockTitle(text = style.codeLabel, modifier = Modifier.weight(1f))
            CodeBlockCopyButton(value = code, style = style.code)
        }
        CodeBlockContent(code = code, isLineNumbered = true, highlighter = highlighter)
    }
}

@Composable
private fun SandboxEmptyOutput(style: SandboxStyle) {
    Text(text = style.emptyLabel, style = style.emptyStyle, color = style.emptyColor)
}

internal fun defaultSandboxStyle(theme: Theme): SandboxStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.sandbox
    val formats = theme.formats
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val block = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default)
    return SandboxStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 3f),
        gap = theme.spacing(steps = 2f),
        disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        badge = theme.components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Outline),
        statusTone = { status -> statusToneOf(status = status, theme = theme) },
        statusLabel = { status -> statusLabelOf(status = status, theme = theme) },
        tabs = theme.components.resolve(TabsStyleKey, theme).resolve(theme, TabsVariant.Default),
        codeLabel = texts.code.text(formats),
        outputLabel = texts.output.text(formats),
        code = block.copy(copyLabel = texts.copy.text(formats)),
        emptyLabel = texts.empty.text(formats),
        emptyStyle = theme.textStyleOf(size = scale.sm),
        emptyColor = colors.content.subtle,
    )
}
