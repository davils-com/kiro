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

package com.davils.kiro.ui.markdown.editor.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.codeeditor.CodeEditorViewport
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.withTask
import com.davils.kiro.ui.markdown.editor.MarkdownEditorState
import com.davils.kiro.ui.markdown.editor.MarkdownEditorStyle
import com.davils.kiro.ui.markdown.texts.MarkdownTexts
import com.davils.kiro.ui.markdown.view.ImageSource
import com.davils.kiro.ui.markdown.view.LazyMarkdown
import com.davils.kiro.ui.markdown.view.MarkdownActions
import com.davils.kiro.ui.markdown.view.rememberMarkdownState
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun EditorPreview(
    state: MarkdownEditorState,
    actions: MarkdownActions,
    images: ImageSource,
    isReadOnly: Boolean,
    style: MarkdownEditorStyle,
) {
    val text = state.text.text.toString()
    val preview = rememberMarkdownState(text = text, parser = state.parser)
    val list = rememberLazyListState()
    val onTask = actions.onTask ?: state::check.takeUnless { isReadOnly }
    val frame = Modifier.surface(
        shape = style.previewShape,
        color = style.previewBackground,
        border = style.previewBorder,
    )
    FollowText(viewport = state.viewport, document = preview.document, list = list)
    Box(modifier = Modifier.fillMaxSize().then(frame)) {
        LazyMarkdown(
            state = preview,
            modifier = Modifier.fillMaxSize(),
            actions = MarkdownActions(links = actions.links, onLink = actions.onLink, onTask = onTask),
            images = images,
            listState = list,
            contentPadding = style.previewPadding,
            style = style.preview,
        )
        if (text.isBlank()) {
            Text(
                text = MarkdownTexts.editor.empty.text(),
                modifier = Modifier.padding(style.previewPadding),
                color = style.emptyColor,
                style = style.emptyStyle,
            )
        }
    }
}

@Composable
private fun FollowText(viewport: CodeEditorViewport, document: MarkdownDocument, list: LazyListState) {
    LaunchedEffect(viewport, document, list) {
        snapshotFlow { viewport.firstVisible.takeIf { viewport.isScrollable } }.collectLatest { first ->
            first?.let { offset -> list.showPlace(offset = offset, document = document, isEnd = viewport.isAtEnd) }
        }
    }
}

private suspend fun LazyListState.showPlace(offset: Int, document: MarkdownDocument, isEnd: Boolean) {
    val index = document.blocks.indexOfLast { block -> block.range.start <= offset }.coerceAtLeast(0)
    val range = document.blocks.getOrNull(index)?.range ?: return
    if (isEnd) return scrollToItem(index = document.blocks.lastIndex + 1, scrollOffset = 0)
    val shown = layoutInfo.visibleItemsInfo.firstOrNull { item -> item.index == index }
    val length = range.end - range.start
    val part = minOf(a = offset - range.start, b = length) / length.coerceAtLeast(1).toFloat()
    val size = shown?.size ?: 0
    scrollToItem(index = index, scrollOffset = (part * size).toInt())
}

private fun MarkdownEditorState.check(item: ListItem, isChecked: Boolean) {
    val before = text.text.toString()
    val after = before.withTask(item = item, isChecked = isChecked)
    val changed = before.indices.firstOrNull { index -> before[index] != after.getOrNull(index) } ?: return
    change(TextEdit(start = changed, end = changed + 1, text = after[changed].toString(), selection = text.selection))
}
