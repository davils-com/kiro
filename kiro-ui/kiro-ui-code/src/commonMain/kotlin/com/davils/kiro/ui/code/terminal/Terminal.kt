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

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.copy.CodeCopyButton
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.edgeLine
import com.davils.kiro.ui.code.primitive.isSubmitted
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.SelectableContent
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.textInput
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ArrowDown
import com.davils.kiro.ui.icons.lucide.Eraser
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.SquareTerminal
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * A terminal that shows the lines of output it is given, with their ANSI colors and styles, and reports what is
 * typed into it.
 *
 * The terminal runs nothing: [lines] come from the caller and a command typed into the input goes to [onInput] when
 * Enter is pressed. The output follows new lines while its end is shown and stops once the user scrolls up, until the
 * user returns to the end; the arrow keys, Page Up, Page Down, Home and End scroll it while it has the focus. The
 * header holds the title, a button that copies the output without its escape codes and, with [onClear], one that
 * clears it. A very long line continues in the next rows, after as many characters as the copy button of the [style]
 * has for its rows.
 *
 * @param lines the lines of output, each of which may hold ANSI escape codes for colors and styles.
 * @param modifier the modifier of the terminal.
 * @param title the title in the header.
 * @param isStreaming whether more output is coming, which a block after the last line shows.
 * @param onInput called with a command when Enter is pressed in the input, or `null` to show no input.
 * @param onClear called when the button that clears the output is pressed, or `null` to show no such button.
 * @param state the scroll position of the output and whether it follows new lines.
 * @param style the look and the texts of the terminal.
 * @since 1.0.0
 */
@Composable
public fun Terminal(
    lines: List<String>,
    modifier: Modifier = Modifier,
    title: String = CodeTexts.terminal.title.text(),
    isStreaming: Boolean = false,
    onInput: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    state: TerminalState = rememberTerminalState(),
    style: TerminalStyle = terminalStyle(),
) {
    val shown = rememberUpdatedState(lines)
    val output = remember { { shown.value.joinToString(separator = "\n", transform = ::plainTextOf) } }
    val frame = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(modifier = modifier.then(frame)) {
        Header(title = title, output = output, onClear = onClear, state = state, style = style)
        Output(lines = lines, isStreaming = isStreaming, state = state, style = style)
        onInput?.let { submit -> Input(onInput = submit, style = style) }
    }
}

@Composable
private fun Header(
    title: String,
    output: () -> String,
    onClear: (() -> Unit)?,
    state: TerminalState,
    style: TerminalStyle,
) {
    val scope = rememberCoroutineScope()
    val line = Modifier.edgeLine(border = style.separator, isTop = false)
    Row(
        modifier = Modifier.fillMaxWidth().then(line).padding(style.headerPadding),
        horizontalArrangement = Arrangement.spacedBy(style.headerGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon = style.icon,
            contentDescription = null,
            style = IconStyle(size = style.iconSize.scaledWithText(), color = style.iconColor),
        )
        Text(text = title, modifier = Modifier.weight(1f), style = style.titleStyle, color = style.titleColor)
        if (!state.isFollowing) {
            Action(label = style.endLabel, onClick = { scope.launch { state.scrollToEnd() } }, style = style) {
                Icon(icon = style.endIcon, placement = IconPlacement.Inline)
            }
        }
        CodeCopyButton(style = style.copyButton, text = output)
        onClear?.let { clear ->
            Action(label = style.clearLabel, onClick = clear, style = style) {
                Icon(icon = style.clearIcon, placement = IconPlacement.Inline)
            }
        }
    }
}

@Composable
private fun Action(
    label: String,
    onClick: () -> Unit,
    style: TerminalStyle,
    content: @Composable InlineScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
        style = style.action,
        content = content,
    )
}

@Composable
private fun Output(lines: List<String>, isStreaming: Boolean, state: TerminalState, style: TerminalStyle) {
    val length = style.copyButton.rowLength
    val rows by remember(lines, length) {
        val known = TerminalRows(length)
        derivedStateOf { known.of(lines) }
    }
    val count = rows.size + (1.takeIf { isStreaming } ?: 0)
    LaunchedEffect(key1 = state, key2 = count) {
        if (state.isFollowing && count > 0) state.list.scrollToItem(index = count - 1)
    }
    LaunchedEffect(state) {
        val scrolling = snapshotFlow { state.list.isScrollInProgress }
        scrolling.drop(count = 1).collect { isScrolling -> if (!isScrolling) state.settle() }
    }
    val source = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { style.lineStep.toPx() }
    val keys = Modifier.onKeyEvent { event -> scrolledBy(event = event, state = state, scope = scope, step = step) }
    val outline = Modifier.focusOutline(
        source = source,
        shape = style.focusShape,
        color = style.focusColor,
        width = style.focusWidth,
    )
    SelectableContent {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = style.outputHeight)
                .then(outline)
                .semantics { contentDescription = style.outputLabel }
                .then(keys)
                .focusAnchor()
                .focusable(interactionSource = source),
            state = state.list,
            contentPadding = style.outputPadding,
        ) {
            items(count = rows.size) { index -> Line(row = rows[index], style = style) }
            if (isStreaming) item { Cursor(style = style) }
        }
    }
}

@Composable
private fun Line(row: TerminalRow, style: TerminalStyle) {
    val text = remember(row, style) { annotatedOf(spans = row.spans, style = style) }
    BasicText(text = text, modifier = Modifier.fillMaxWidth(), style = style.lineStyle.copy(color = style.lineColor))
}

@Composable
private fun Cursor(style: TerminalStyle) {
    Box(
        modifier = Modifier
            .size(width = style.cursorWidth, height = style.cursorHeight.scaledWithText())
            .background(style.cursorColor)
            .clearAndSetSemantics {},
    )
}

@Composable
private fun Input(onInput: (String) -> Unit, style: TerminalStyle) {
    val field = rememberTextFieldState()
    val source = remember { MutableInteractionSource() }
    val submit = {
        onInput(field.text.toString())
        field.clearText()
    }
    val outline = Modifier.focusOutline(
        source = source,
        shape = style.focusShape,
        color = style.focusColor,
        width = style.focusWidth,
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(style.outputPadding).then(outline),
        horizontalArrangement = Arrangement.spacedBy(style.inputGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = style.prompt,
            modifier = Modifier.clearAndSetSemantics {},
            style = style.lineStyle,
            color = style.promptColor,
        )
        BasicTextField(
            state = field,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = style.inputLabel }
                .onPreviewKeyEvent { event -> isSubmitted(event = event, submit = submit) }
                .textInput(field)
                .focusAnchor(),
            textStyle = style.lineStyle.copy(color = style.inputColor),
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = source,
            cursorBrush = SolidColor(style.cursorColor),
        )
    }
}

internal fun defaultTerminalStyle(theme: Theme): TerminalStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.terminal
    val formats = theme.formats
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val copy = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default)
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return TerminalStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.sunken,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        headerPadding = PaddingValues(horizontal = theme.spacing(steps = 3f), vertical = theme.spacing(steps = 2f)),
        headerGap = theme.spacing(steps = 2f),
        icon = Lucide.SquareTerminal,
        iconSize = theme.sizes.sm.icon,
        iconColor = colors.content.subtle,
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        separator = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        copyButton = copy.copy(copyLabel = texts.copy.text(formats)),
        action = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        clearIcon = Lucide.Eraser,
        clearLabel = texts.clear.text(formats),
        endIcon = Lucide.ArrowDown,
        endLabel = texts.end.text(formats),
        outputPadding = PaddingValues(horizontal = theme.spacing(steps = 3f), vertical = theme.spacing(steps = 2f)),
        outputHeight = theme.spacing(steps = 80f),
        outputLabel = texts.output.text(formats),
        lineStyle = theme.codeStyleOf(size = scale.xs),
        lineColor = colors.content.default,
        dimColor = colors.content.subtle,
        palette = defaultAnsiPalette(theme),
        lineStep = theme.spacing(steps = 5f),
        focusColor = colors.stroke.focus,
        focusWidth = theme.borders.thick,
        focusShape = RoundedCornerShape(theme.radii.md),
        prompt = texts.prompt.text(formats),
        promptColor = colors.accent.content,
        inputColor = colors.content.strong,
        inputLabel = texts.input.text(formats),
        inputGap = theme.spacing(steps = 2f),
        cursorColor = colors.content.default,
        cursorWidth = theme.spacing(steps = 2f),
        cursorHeight = theme.sizes.xs.icon,
    )
}
