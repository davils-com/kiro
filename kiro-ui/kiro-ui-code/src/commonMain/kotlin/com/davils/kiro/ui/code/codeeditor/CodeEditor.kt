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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.IntOffset
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockFocus
import com.davils.kiro.ui.components.codeblock.CodeBlockHeader
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockTitle
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.CodeHighlighter
import com.davils.kiro.ui.components.input.InputStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.textInput
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import kotlin.math.roundToInt

private const val NEWLINE: Char = '\n'
private const val INDENT: String = "    "

/**
 * An editor of code in the frame of a code block: the language and a button that copies the code above it, line
 * numbers beside it and the code colored as it is typed.
 *
 * The text lives in [state], so the caller reads it and changes it there. Tab indents the line of the cursor, or every
 * selected line, by the indent of the style, and Shift+Tab takes that indent away again. Because Tab stays in the
 * editor, Escape lets the next Tab or Shift+Tab move the focus on, until the editor gets the focus again; in read-only
 * code they always move it. The editor runs and checks nothing.
 *
 * @param state the text and the selection of the editor.
 * @param modifier the modifier of the editor.
 * @param language the language of the code, shown above it, or `null` to show [label] there.
 * @param highlighter colors each line of the code.
 * @param isReadOnly whether the code can only be read, selected and copied.
 * @param label the spoken name of the editor.
 * @param style the look of the editor.
 * @param viewport the part of the text that is shown, to follow and to move it.
 * @since 1.0.0
 */
@Composable
public fun CodeEditor(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    language: String? = null,
    highlighter: CodeHighlighter = CodeHighlighter.Plain,
    isReadOnly: Boolean = false,
    label: String = CodeTexts.codeEditor.label.text(),
    style: CodeEditorStyle = codeEditorStyle(),
    viewport: CodeEditorViewport = rememberCodeEditorViewport(),
) {
    val block = style.block
    val focus = LocalFocusManager.current
    val keys = remember(key1 = state, key2 = style.indent, key3 = focus) {
        val leave = { isBackward: Boolean ->
            val _ = focus.moveFocus(FocusDirection.Previous.takeIf { isBackward } ?: FocusDirection.Next)
        }
        EditorKeys(state = state, indentation = Indentation(unit = style.indent), onLeave = leave)
    }
    val output = remember(highlighter) { HighlightOutput(highlighter = highlighter) }
    val inset = with(LocalDensity.current) { block.padding.roundToPx() }
    SideEffect { viewport.inset = inset }
    val source = remember { MutableInteractionSource() }
    CodeBlock(modifier = modifier, style = block) {
        CodeBlockFocus(source)
        CodeBlockHeader {
            CodeBlockTitle(text = language ?: label, modifier = Modifier.weight(1f))
            CodeBlockCopyButton(value = state.text.toString(), style = block)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = style.minHeight, max = style.maxHeight)
                .verticalScroll(viewport.scroll),
            propagateMinConstraints = true,
        ) {
            CompositionLocalProvider(LocalTextSelectionColors provides style.selectionColors) {
                BasicTextField(
                    state = state,
                    modifier = Modifier
                        .focusRequester(viewport.focus)
                        .semantics { contentDescription = label }
                        .onFocusChanged { focus -> if (focus.isFocused) keys.isTabTrapped = true }
                        .onPreviewKeyEvent { event -> keys.handled(event = event, isReadOnly = isReadOnly) }
                        .textInput(state)
                        .focusAnchor(),
                    readOnly = isReadOnly,
                    textStyle = block.codeStyle.copy(color = block.content),
                    lineLimits = TextFieldLineLimits.MultiLine(),
                    onTextLayout = { result -> viewport.layout = result() },
                    interactionSource = source,
                    cursorBrush = SolidColor(style.cursorColor),
                    outputTransformation = output,
                    decorator = { field ->
                        Row(
                            modifier = Modifier.padding(all = block.padding),
                            horizontalArrangement = Arrangement.spacedBy(block.gutterGap),
                        ) {
                            Gutter(text = state.text, layout = viewport.layout, block = block)
                            Box(Modifier.weight(1f)) { field() }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun Gutter(text: CharSequence, layout: TextLayoutResult?, block: CodeBlockStyle) {
    val starts = remember(text) { lineStartsOf(text) }
    Box(modifier = Modifier.widthIn(min = block.gutterMinWidth).clearAndSetSemantics {}) {
        layout?.let { result ->
            starts.forEachIndexed { index, start ->
                val line = result.getLineForOffset(start.coerceAtMost(maximumValue = text.length))
                val top = result.getLineTop(line).roundToInt()
                BasicText(
                    text = (index + 1).toString(),
                    modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(x = 0, y = top) },
                    style = block.codeStyle.copy(color = block.muted),
                )
            }
        }
    }
}

private fun lineStartsOf(text: CharSequence): List<Int> {
    val breaks = text.indices.filter { index -> text[index] == NEWLINE }
    return listOf(0) + breaks.map { index -> index + 1 }
}

internal fun defaultCodeEditorStyle(theme: Theme): CodeEditorStyle {
    val colors = theme.colors
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val block = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default)
    val inputs = theme.components.resolve(InputStyleKey, theme).resolve(theme)
    return CodeEditorStyle(
        block = block.copy(copyLabel = CodeTexts.sandbox.copy.text(theme.formats)),
        cursorColor = colors.content.strong,
        selectionColors = inputs.text.selectionColors,
        indent = INDENT,
        minHeight = theme.spacing(steps = 24f),
        maxHeight = theme.spacing(steps = 96f),
    )
}
