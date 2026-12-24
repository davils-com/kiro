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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.code.codeeditor.CodeEditorViewport
import com.davils.kiro.ui.markdown.editor.internal.Formatting
import com.davils.kiro.ui.markdown.editor.internal.ListContinuation
import com.davils.kiro.ui.markdown.editor.internal.TextEdit
import com.davils.kiro.ui.markdown.parser.MarkdownParser

/**
 * Holds the text of a [MarkdownEditor], its selection and what the editor shows.
 *
 * @property text the text and its selection. Read and change it here; every change can be undone.
 * @param parser reads the text for the preview, with the extensions the document uses.
 * @param view what the editor shows first.
 * @since 1.0.0
 */
@Stable
public class MarkdownEditorState(
    public val text: TextFieldState = TextFieldState(),
    parser: MarkdownParser = MarkdownParser(),
    view: MarkdownEditorView = MarkdownEditorView.Split,
) {
    /**
     * Reads the text for the preview. Another parser reads the text again and leaves it as it is.
     *
     * @since 1.0.0
     */
    public var parser: MarkdownParser by mutableStateOf(parser)

    /**
     * What the editor shows.
     *
     * @since 1.0.0
     */
    public var view: MarkdownEditorView by mutableStateOf(view)

    internal val viewport: CodeEditorViewport = CodeEditorViewport()

    /**
     * Formats the selected text, or the word or the line of the cursor. A text that has the format already loses it.
     *
     * @param format what to do with the text.
     * @since 1.0.0
     */
    public fun apply(format: MarkdownFormat) {
        change(Formatting.edited(text = text.text.toString(), selection = text.selection, format = format))
    }

    internal fun continueList(): Boolean {
        val edit = ListContinuation.edited(text = text.text.toString(), selection = text.selection)
        edit?.let(::change)
        return edit != null
    }

    internal fun change(edit: TextEdit) {
        text.edit {
            replace(start = edit.start, end = edit.end, text = edit.text)
            selection = edit.selection
        }
    }
}

/**
 * Remembers the state of a [MarkdownEditor].
 *
 * @param text the text the editor starts with; the editor keeps its own text when this one changes.
 * @param parser reads the text for the preview.
 * @param view what the editor shows first.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberMarkdownEditorState(
    text: String = "",
    parser: MarkdownParser = MarkdownParser(),
    view: MarkdownEditorView = MarkdownEditorView.Split,
): MarkdownEditorState {
    val field = rememberTextFieldState(text)
    val state = remember(field) { MarkdownEditorState(text = field, parser = parser, view = view) }
    SideEffect { state.parser = parser }
    return state
}
