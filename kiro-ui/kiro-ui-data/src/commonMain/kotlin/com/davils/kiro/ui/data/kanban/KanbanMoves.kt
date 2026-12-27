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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.primitive.interaction.isChord

private val opening: Set<Key> = setOf(Key.Enter, Key.NumPadEnter)

private val confirming: Set<Key> = opening + Key.Spacebar

internal class KanbanMoves(private val board: KanbanController, private val style: KanbanStyle) {
    private val columns: List<KanbanColumn> get() = board.columns

    private val grid: KanbanGrid get() = KanbanGrid(sizes = columns.map { column -> column.cards.size })

    fun handle(event: KeyEvent, id: String, isRtl: Boolean): Boolean {
        val isDown = event.type == KeyEventType.KeyDown && !event.isChord
        val isPicked = board.picked == id
        val key = kanbanKeyOf(key = event.key, isRtl = isRtl)?.takeIf { isDown }
        val isConfirm = isDown && event.key in confirming
        val isCancel = isDown && isPicked && event.key == Key.Escape
        when {
            isCancel -> cancel(isQuiet = false)
            isConfirm && isPicked -> drop()
            isConfirm -> pick(id = id, isDrag = false)
            key != null && isPicked -> step(key)
            key != null -> walk(id = id, key = key)
        }
        return isCancel || isConfirm || key != null
    }

    fun isOpening(event: KeyEvent, id: String): Boolean =
        event.type == KeyEventType.KeyDown && !event.isChord && event.key in opening && board.picked != id

    fun pick(id: String, isDrag: Boolean) {
        val at = positionOf(id) ?: return
        board.picked = id
        board.target = at
        board.isDragging = isDrag
        board.drag = Offset.Zero
        val card = cardAt(at)
        val column = columns[at.column]
        val said = card?.let { found -> style.pickedText(found.title, column.title, at.index + 1, column.cards.size) }
        if (!isDrag) board.message = said.orEmpty()
    }

    fun dragTo(id: String, position: Offset, amount: Offset) {
        board.drag += amount
        val point = board.pointOf(id = id, offset = position) + board.drag
        board.target = board.hits().targetAt(point = point) ?: board.target
    }

    fun drop() {
        if (board.isAimLost) {
            cancel(isQuiet = false)
            return
        }
        val start = board.picked?.let(::positionOf)
        val end = start?.let(::targetFrom)
        reset()
        val card = start?.let(::cardAt)
        if (card != null && end != null) land(card = card, start = start, end = end)
    }

    fun cancel(isQuiet: Boolean) {
        val start = board.picked?.let(::positionOf)
        val card = start?.let(::cardAt)
        reset()
        val said = card?.let { found -> style.cancelledText(found.title, columns[start.column].title) }
        if (!isQuiet && said != null) board.message = said
    }

    fun moveNow(id: String, key: KanbanKey): Boolean {
        val start = positionOf(id)
        val step = start?.let { at -> grid.moveStep(origin = at, from = at, key = key) }
        val end = step?.takeIf { at -> at != start }
        val card = start?.let(::cardAt)
        if (card != null && end != null) land(card = card, start = start, end = end)
        return end != null
    }

    fun canMove(id: String, key: KanbanKey): Boolean {
        val start = positionOf(id) ?: return false
        return grid.moveStep(origin = start, from = start, key = key) != start
    }

    private fun land(card: KanbanCard, start: KanbanTarget, end: KanbanTarget) {
        val target = columns[end.column]
        val count = target.cards.size + (1.takeIf { end.column != start.column } ?: 0)
        if (end != start) {
            val move = KanbanMove(
                cardId = card.id,
                fromColumn = columns[start.column].id,
                toColumn = target.id,
                toIndex = end.index,
            )
            board.onMove(move)
            board.refocus = card.id
        }
        board.message = style.droppedText(card.title, target.title, end.index + 1, count)
    }

    private fun step(key: KanbanKey) {
        val start = board.picked?.let(::positionOf) ?: return
        val from = targetFrom(start)
        val next = grid.moveStep(origin = start, from = from, key = key)
        val column = columns[next.column]
        val count = column.cards.size + (1.takeIf { next.column != start.column } ?: 0)
        board.target = next
        board.message = style.positionText(column.title, next.index + 1, count)
    }

    private fun targetFrom(start: KanbanTarget): KanbanTarget {
        val target = board.target?.let { at -> grid.settled(origin = start, target = at) }
        return target ?: start
    }

    private fun walk(id: String, key: KanbanKey) {
        val at = positionOf(id) ?: return
        val next = grid.focusStep(from = at, key = key)
        val card = next?.let(::cardAt)
        card?.let { found -> board.focus(found.id) }
    }

    private fun reset() {
        board.picked = null
        board.target = null
        board.isDragging = false
        board.drag = Offset.Zero
    }

    private fun positionOf(id: String): KanbanTarget? {
        val column = columns.indexOfFirst { candidate -> candidate.cards.any { card -> card.id == id } }
        val index = columns.getOrNull(column)?.run { cards.indexOfFirst { card -> card.id == id } }
        return index?.let { found -> KanbanTarget(column = column, index = found) }
    }

    private fun cardAt(at: KanbanTarget): KanbanCard? = columns.getOrNull(at.column)?.run { cards.getOrNull(at.index) }
}

private fun kanbanKeyOf(key: Key, isRtl: Boolean): KanbanKey? {
    val previous = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
    val next = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
    val keys = mapOf(
        Key.DirectionUp to KanbanKey.Up,
        Key.DirectionDown to KanbanKey.Down,
        previous to KanbanKey.Previous,
        next to KanbanKey.Next,
        Key.MoveHome to KanbanKey.First,
        Key.MoveEnd to KanbanKey.Last,
    )
    return keys[key]
}
