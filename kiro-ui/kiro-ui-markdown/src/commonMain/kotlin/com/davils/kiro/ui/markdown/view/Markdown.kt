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

package com.davils.kiro.ui.markdown.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.SelectableContent
import com.davils.kiro.ui.markdown.view.internal.FailureNote
import com.davils.kiro.ui.markdown.view.internal.Footnotes
import com.davils.kiro.ui.markdown.view.internal.ProseDefaults
import com.davils.kiro.ui.markdown.view.internal.rememberRendering

/**
 * Shows a text written in Markdown.
 *
 * The text can be selected, its links are reached with the Tab key and its headings are headings for a screen reader.
 * HTML in the text is shown as it is written and never run.
 *
 * @param text the text.
 * @param modifier the modifier of the document.
 * @param actions what the reader can do.
 * @param images gives the images.
 * @param style the look of the document.
 * @since 1.0.0
 */
@Composable
public fun Markdown(
    text: String,
    modifier: Modifier = Modifier,
    actions: MarkdownActions = MarkdownActions.Default,
    images: ImageSource = ImageSource.None,
    style: MarkdownStyle = markdownStyle(),
) {
    Markdown(
        state = rememberMarkdownState(text),
        modifier = modifier,
        actions = actions,
        images = images,
        style = style,
    )
}

/**
 * Shows a document that may still grow, with the extensions of its parser.
 *
 * It lays out the whole document and does not scroll by itself. Take [LazyMarkdown] for a text of many pages.
 *
 * @param state holds the document.
 * @param modifier the modifier of the document.
 * @param actions what the reader can do.
 * @param images gives the images.
 * @param style the look of the document.
 * @since 1.0.0
 */
@Composable
public fun Markdown(
    state: MarkdownState,
    modifier: Modifier = Modifier,
    actions: MarkdownActions = MarkdownActions.Default,
    images: ImageSource = ImageSource.None,
    style: MarkdownStyle = markdownStyle(),
) {
    val rendering = rememberRendering(state = state, actions = actions, images = images, style = style)
    val width = Modifier.widthIn(max = style.prose.maxWidth.scaledWithText())
    ProseDefaults(style) {
        SelectableContent(modifier = modifier.then(width)) {
            Column(verticalArrangement = Arrangement.spacedBy(style.prose.blockGap)) {
                rendering.Blocks(blocks = rendering.document.blocks)
                if (rendering.document.footnotes.isNotEmpty()) Footnotes(rendering)
                state.failure?.let { failure -> FailureNote(failure) }
            }
        }
    }
}
