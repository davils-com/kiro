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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.ui.code.codeeditor.CodeEditor
import com.davils.kiro.ui.code.highlight.rememberCodeHighlighter
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.rememberResizableState
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.markdown.editor.internal.EditorPreview
import com.davils.kiro.ui.markdown.editor.internal.handled
import com.davils.kiro.ui.markdown.texts.MarkdownTexts
import com.davils.kiro.ui.markdown.view.ImageSource
import com.davils.kiro.ui.markdown.view.MarkdownActions

private const val LANGUAGE: String = "markdown"
private const val HALF: Float = 50f
private const val LEAST: Float = 20f

/**
 * An editor of Markdown: the text with its marks in color, buttons and keys that format it, and beside it the document,
 * which follows every change and scrolls along with the text.
 *
 * With Ctrl or Command, B makes the text strong, I emphasizes it, E shows it as code and K makes it a link. With Shift
 * as well, H makes a heading, X strikes through, E makes a block of code, 7, 8 and 9 make a numbered list, a list and
 * tasks, and the period quotes. Enter continues a list or a quote and ends it on an empty point. Tab and Escape work as
 * in a [CodeEditor]. A task that is checked in the document is checked in the text.
 *
 * @param state the text, its selection and what the editor shows.
 * @param modifier the modifier of the editor.
 * @param actions what happens on a link of the document, and on a task in place of changing the text.
 * @param images the pictures of the document.
 * @param isReadOnly whether the text can only be read, selected and copied.
 * @param label the spoken name of the text field.
 * @param style the look of the editor.
 * @param toolbar the row above the text.
 * @since 1.0.0
 */
@Composable
public fun MarkdownEditor(
    state: MarkdownEditorState,
    modifier: Modifier = Modifier,
    actions: MarkdownActions = MarkdownActions.Default,
    images: ImageSource = ImageSource.None,
    isReadOnly: Boolean = false,
    label: String = MarkdownTexts.editor.label.text(),
    style: MarkdownEditorStyle = markdownEditorStyle(),
    toolbar: @Composable () -> Unit = {
        val formats = MarkdownFormat.entries.takeUnless { isReadOnly }.orEmpty()
        MarkdownToolbar(state = state, formats = formats, style = style)
    },
) {
    val write: @Composable () -> Unit = {
        CodeEditor(
            state = state.text,
            modifier = Modifier.onPreviewKeyEvent { event -> !isReadOnly && state.handled(event) },
            language = MarkdownTexts.editor.language.text(),
            highlighter = rememberCodeHighlighter(LANGUAGE),
            isReadOnly = isReadOnly,
            label = label,
            style = style.editor,
            viewport = state.viewport,
        )
    }
    val preview: @Composable () -> Unit = {
        EditorPreview(state = state, actions = actions, images = images, isReadOnly = isReadOnly, style = style)
    }
    BoxWithConstraints(modifier = modifier, propagateMinConstraints = true) {
        val isWide = maxWidth >= style.splitWidth
        val isLimited = constraints.hasBoundedHeight
        Column(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            toolbar()
            val rest = Modifier.weight(weight = 1f, fill = false).takeIf { isLimited } ?: Modifier
            Box(modifier = rest.fillMaxWidth().height(style.height)) {
                val ring = style.editor.block.ring
                when (state.view) {
                    MarkdownEditorView.Preview -> preview()
                    MarkdownEditorView.Split if isWide -> SplitPane(ring = ring, write = write, preview = preview)
                    MarkdownEditorView.Write, MarkdownEditorView.Split -> write()
                }
            }
        }
    }
}

@Composable
private fun SplitPane(ring: Border, write: @Composable () -> Unit, preview: @Composable () -> Unit) {
    val room = Modifier.padding(ring.width)
    ResizablePanelGroup(state = rememberResizableState(HALF, HALF), isGripShown = true) {
        panel(minSize = LEAST) { Box(room) { write() } }
        panel(minSize = LEAST) { Box(room) { preview() } }
    }
}
