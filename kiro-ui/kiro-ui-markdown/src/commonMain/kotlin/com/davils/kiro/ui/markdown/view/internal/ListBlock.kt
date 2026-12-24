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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.primitive.layout.lineBox
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.plainText

@Composable
internal fun ListBlock(rendering: Rendering, block: MarkdownBlock.Listing, modifier: Modifier) {
    val prose = rendering.style.prose
    val gap = prose.listGap.takeIf { block.isTight } ?: prose.blockGap
    val list = Modifier.semantics { collectionInfo = CollectionInfo(rowCount = block.items.size, columnCount = 1) }
    Column(modifier = modifier.then(list), verticalArrangement = Arrangement.spacedBy(gap)) {
        block.items.forEachIndexed { index, item ->
            val place = CollectionItemInfo(rowIndex = index, rowSpan = 1, columnIndex = 0, columnSpan = 1)
            Row(modifier = Modifier.semantics { collectionItemInfo = place }) {
                Box(
                    modifier = Modifier
                        .widthIn(min = prose.listIndent.scaledWithText())
                        .padding(end = prose.markerGap)
                        .lineBox(LocalTextStyle.current),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Marker(rendering = rendering, item = item, number = block.start?.plus(index))
                }
                BlockColumn(rendering = rendering, blocks = item.blocks, gap = gap, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Marker(rendering: Rendering, item: ListItem, number: Int?) {
    val prose = rendering.style.prose
    val isChecked = item.isChecked
    if (isChecked != null) return TaskMarker(rendering = rendering, item = item, isChecked = isChecked)
    if (number != null) {
        return Text(text = prose.number(number), color = prose.markerColor, maxLines = 1)
    }
    Box(
        modifier = Modifier
            .size(prose.bulletSize.scaledWithText())
            .surface(shape = prose.bulletShape, color = prose.markerColor),
    )
}

@Composable
private fun TaskMarker(rendering: Rendering, item: ListItem, isChecked: Boolean) {
    val change = rendering.onTask
    val first = item.blocks.firstOrNull() as? MarkdownBlock.Paragraph
    val label = first?.content.orEmpty().plainText()
    Checkbox(
        checked = isChecked,
        onCheckedChange = { next -> change?.invoke(item, next) },
        modifier = Modifier.semantics { contentDescription = label },
        enabled = change != null,
        style = rendering.style.checkbox,
    )
}
