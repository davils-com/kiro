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

package com.davils.kiro.ui.data.kanban

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.text.Text

private const val RAISED: Float = 1f

@Composable
internal fun KanbanLane(
    column: KanbanColumn,
    style: KanbanStyle,
    board: KanbanController,
    item: @Composable (index: Int, card: KanbanCard) -> Unit,
) {
    val isHoldingPicked = column.cards.any { card -> card.id == board.picked }
    val layer = RAISED.takeIf { isHoldingPicked } ?: 0f
    val count = style.countText(column.cards.size)
    DisposableEffect(board, column.id) { onDispose { board.leaveBody(column.id) } }
    Column(
        modifier = Modifier
            .zIndex(zIndex = layer)
            .width(width = style.columnWidth)
            .background(color = style.columnContainer, shape = style.columnShape)
            .border(width = style.columnBorder.width, color = style.columnBorder.color, shape = style.columnShape)
            .padding(all = style.columnPadding),
        verticalArrangement = Arrangement.spacedBy(space = style.headerGap),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = style.contentGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = column.title,
                modifier = Modifier.semantics { heading() },
                style = style.headerStyle,
                color = style.headerColor,
            )
            Text(
                text = column.cards.size.toString(),
                modifier = Modifier.semantics { contentDescription = count },
                style = style.countStyle,
                color = style.countColor,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = style.columnMinHeight)
                .onGloballyPositioned { coordinates -> board.placeBody(id = column.id, coordinates = coordinates) },
            verticalArrangement = Arrangement.spacedBy(space = style.cardGap),
        ) {
            column.cards.forEachIndexed { index, card -> key(card.id) { item(index, card) } }
            if (column.cards.isEmpty()) KanbanEmpty(style = style, modifier = Modifier.fillMaxWidth())
        }
    }
}
