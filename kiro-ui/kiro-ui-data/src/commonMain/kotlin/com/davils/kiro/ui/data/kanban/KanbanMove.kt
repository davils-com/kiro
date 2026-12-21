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

import androidx.compose.runtime.Immutable

/**
 * The move of a card of a [Kanban] board that the user asked for, by dragging the card or with the keys.
 *
 * @property cardId the identifier of the card that moves.
 * @property fromColumn the identifier of the column the card leaves.
 * @property toColumn the identifier of the column the card moves to, which may be the one it leaves.
 * @property toIndex the place of the card in the column it moves to, counted from zero once the card has left its
 * column.
 * @since 1.0.0
 */
@Immutable
public class KanbanMove(
    public val cardId: String,
    public val fromColumn: String,
    public val toColumn: String,
    public val toIndex: Int,
) {
    /**
     * Returns the columns with the card of this move taken out of its column and put into the column it moves to.
     *
     * @param columns the columns of the board.
     * @return the columns after the move, or [columns] when none of them holds the card.
     * @since 1.0.0
     */
    public fun applyTo(columns: List<KanbanColumn>): List<KanbanColumn> {
        val card = columns.flatMap(KanbanColumn::cards).firstOrNull { candidate -> candidate.id == cardId }
            ?: return columns
        val left = columns.map { column -> column.copy(cards = column.cards.filter { other -> other.id != cardId }) }
        return left.map { column -> inserted(column = column, card = card) }
    }

    private fun inserted(column: KanbanColumn, card: KanbanCard): KanbanColumn {
        if (column.id != toColumn) return column
        val cards = column.cards.toMutableList()
        cards.add(index = toIndex.coerceIn(minimumValue = 0, maximumValue = cards.size), element = card)
        return column.copy(cards = cards.toList())
    }

    /**
     * Returns a copy of this [KanbanMove] with the given values replaced and every other value kept.
     *
     * @param cardId the new value of [cardId].
     * @param fromColumn the new value of [fromColumn].
     * @param toColumn the new value of [toColumn].
     * @param toIndex the new value of [toIndex].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        cardId: String = this.cardId,
        fromColumn: String = this.fromColumn,
        toColumn: String = this.toColumn,
        toIndex: Int = this.toIndex,
    ): KanbanMove = KanbanMove(cardId = cardId, fromColumn = fromColumn, toColumn = toColumn, toIndex = toIndex)

    override fun equals(other: Any?): Boolean = other is KanbanMove && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "KanbanMove(cardId=$cardId, fromColumn=$fromColumn, toColumn=$toColumn, toIndex=$toIndex)"

    private fun values(): List<Any> = listOf(cardId, fromColumn, toColumn, toIndex)
}
