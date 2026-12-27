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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.scrollarea.LazyScrollArea
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.SelectableContent
import com.davils.kiro.ui.markdown.document.Footnote
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.view.internal.Block
import com.davils.kiro.ui.markdown.view.internal.FailureNote
import com.davils.kiro.ui.markdown.view.internal.FootnoteRow
import com.davils.kiro.ui.markdown.view.internal.FootnoteTitle
import com.davils.kiro.ui.markdown.view.internal.LazyAnchors
import com.davils.kiro.ui.markdown.view.internal.ProseDefaults
import com.davils.kiro.ui.markdown.view.internal.Rendering
import com.davils.kiro.ui.markdown.view.internal.documentKeys
import com.davils.kiro.ui.markdown.view.internal.gapAbove
import com.davils.kiro.ui.markdown.view.internal.headingPlaces
import com.davils.kiro.ui.markdown.view.internal.rememberRendering

/**
 * Shows a document of any length in a list that scrolls and only lays out the blocks in view.
 *
 * It needs a bounded height. A selection ends where the blocks in view end. A document that is longer than its place
 * is a stop of the Tab key, and the arrows, Home and End scroll it; Page Up and Page Down turn its pages whatever in it
 * has the focus.
 *
 * @param state holds the document, and knows the heading in view for a [MarkdownContents].
 * @param modifier the modifier of the list.
 * @param actions what the reader can do.
 * @param images gives the images.
 * @param listState the scroll position.
 * @param contentPadding the padding around the document, inside the scrolled content.
 * @param style the look of the document.
 * @since 1.0.0
 */
@Composable
public fun LazyMarkdown(
    state: MarkdownState,
    modifier: Modifier = Modifier,
    actions: MarkdownActions = MarkdownActions.Default,
    images: ImageSource = ImageSource.None,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    style: MarkdownStyle = markdownStyle(),
) {
    val rendering = rememberRendering(state = state, actions = actions, images = images, style = style)
    val document = rendering.document
    val width = Modifier.widthIn(max = style.prose.maxWidth.scaledWithText())
    LazyAnchors(rendering = rendering, listState = listState)
    FollowHeading(state = state, document = document, listState = listState)
    ProseDefaults(style) {
        SelectableContent(modifier = modifier.documentKeys(listState)) {
            LazyScrollArea(state = listState, contentPadding = contentPadding, label = style.label) {
                itemsIndexed(items = document.blocks, contentType = { _, block -> block::class }) { index, block ->
                    val gap = gapAbove(rendering = rendering, block = block, gap = style.prose.blockGap)
                    val above: Dp = gap.takeIf { index > 0 } ?: 0.dp
                    Block(rendering = rendering, block = block, modifier = width.padding(top = above))
                }
                footnotes(rendering = rendering, width = width)
                state.failure?.let { failure ->
                    item { FailureNote(failure = failure, modifier = width.padding(top = style.prose.blockGap)) }
                }
            }
        }
    }
}

private fun LazyListScope.footnotes(rendering: Rendering, width: Modifier) {
    val notes = rendering.document.footnotes
    if (notes.isEmpty()) return
    val prose = rendering.style.prose
    item { FootnoteTitle(rendering = rendering, modifier = width.padding(top = prose.blockGap)) }
    itemsIndexed(items = notes, contentType = { _, _ -> Footnote::class }) { index, note ->
        val row = width.padding(top = prose.listGap)
        FootnoteRow(rendering = rendering, note = note, number = index + 1, modifier = row)
    }
}

@Composable
private fun FollowHeading(state: MarkdownState, document: MarkdownDocument, listState: LazyListState) {
    LaunchedEffect(state, document, listState) {
        val starts = headingPlaces(document)
        snapshotFlow { listState.firstVisibleItemIndex }.collect { first ->
            val reached = starts.lastOrNull { start -> start.second <= first } ?: starts.firstOrNull()
            reached?.let { start -> state.contents.activate(start.first) }
        }
    }
}
