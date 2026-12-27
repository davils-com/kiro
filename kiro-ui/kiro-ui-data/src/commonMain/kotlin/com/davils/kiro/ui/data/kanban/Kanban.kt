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

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.announced

/**
 * Shows a kanban board: a row of columns, such as the stages of a work flow, each with its cards from top to bottom.
 *
 * A card moves by dragging it with the pointer or with the keys. With the keys, the arrow keys go from card to card,
 * the space bar picks up the focused card, the arrow keys then move the place where it will land, shown by a line,
 * the space bar drops it there and Escape cancels; Home and End go to the top and the bottom of a column. Enter
 * opens the card. Each move is announced, and a screen reader also offers the moves as actions of the card. The
 * board holds no cards of its own: it reports each move to [onMove], and the caller passes the changed [columns],
 * for example with [KanbanMove.applyTo].
 *
 * The whole board is a single stop of the Tab key: it lands on the card that had the focus last.
 *
 * @param columns the columns of the board, from the start to the end.
 * @param onMove called when the user moves a card to a new place.
 * @param modifier the [Modifier] for the board.
 * @param onOpen called when the user clicks a card or presses Enter on it.
 * @param style the look and the texts of the board.
 * @param card the content of a card; by default its title and its description.
 * @since 1.0.0
 */
@Composable
public fun Kanban(
    columns: List<KanbanColumn>,
    onMove: (KanbanMove) -> Unit,
    modifier: Modifier = Modifier,
    onOpen: (KanbanCard) -> Unit = {},
    style: KanbanStyle = kanbanStyle(),
    card: @Composable (KanbanCard) -> Unit = { shown -> KanbanCardText(card = shown, style = style) },
) {
    val board = remember { KanbanController() }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val moves = remember(board, style) { KanbanMoves(board = board, style = style) }
    val shown = columns.toList()
    board.columns = shown
    board.onMove = onMove
    val all = shown.flatMap(KanbanColumn::cards)
    val stop = board.focused?.takeIf { id -> all.any { other -> other.id == id } } ?: all.firstOrNull()?.id
    SideEffect { board.settle() }
    val marking = Modifier.drawWithContent {
        drawContent()
        drawMarker(board = board, style = style)
    }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .horizontalScroll(state = rememberScrollState())
                .onGloballyPositioned { coordinates -> board.board = coordinates }
                .then(marking),
            horizontalArrangement = Arrangement.spacedBy(space = style.gap),
        ) {
            shown.forEach { column ->
                key(column.id) {
                    KanbanLane(column = column, style = style, board = board) { index, item ->
                        val actions = KanbanCardActions(
                            stop = stop,
                            index = index,
                            isRtl = isRtl,
                            moves = moves,
                            onOpen = { onOpen(item) },
                        )
                        KanbanCardBox(card = item, column = column, style = style, board = board, actions = actions) {
                            card(item)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.announced(board.message))
    }
}

/**
 * Shows the title of a kanban card and, below it, its description, as a [Kanban] board shows them by default.
 *
 * @param card the card.
 * @param modifier the [Modifier] for the content.
 * @param style the look of the board.
 * @since 1.0.0
 */
@Composable
public fun KanbanCardText(card: KanbanCard, modifier: Modifier = Modifier, style: KanbanStyle = kanbanStyle()) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(space = style.contentGap)) {
        Text(text = card.title, style = style.titleStyle, color = style.titleColor)
        if (card.description.isNotEmpty()) {
            Text(text = card.description, style = style.descriptionStyle, color = style.descriptionColor)
        }
    }
}

@Composable
internal fun KanbanEmpty(style: KanbanStyle, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(text = style.emptyText, style = style.emptyStyle, color = style.emptyColor)
    }
}

private fun DrawScope.drawMarker(board: KanbanController, style: KanbanStyle) {
    val target = board.target?.takeIf { board.picked != null } ?: return
    val line = board.hits().lineOf(target = target, inset = style.columnPadding.toPx(), gap = style.cardGap.toPx())
    line?.let { found ->
        drawLine(
            color = style.markerColor,
            start = Offset(x = found.left, y = found.y),
            end = Offset(x = found.right, y = found.y),
            strokeWidth = style.markerWidth.toPx(),
        )
    }
}
