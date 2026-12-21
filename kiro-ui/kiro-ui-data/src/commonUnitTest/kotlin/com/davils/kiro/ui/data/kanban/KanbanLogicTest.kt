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
import androidx.compose.ui.geometry.Rect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val TODO: String = "todo"
private const val DOING: String = "doing"
private const val DONE: String = "done"
private const val WIDE: Float = 100f
private const val TALL: Float = 40f
private const val SPACE: Float = 10f

private fun card(id: String): KanbanCard = KanbanCard(id = id, title = id.uppercase())

private val board: List<KanbanColumn> = listOf(
    KanbanColumn(id = TODO, title = "To do", cards = listOf(card("a"), card("b"), card("c"))),
    KanbanColumn(id = DOING, title = "Doing", cards = listOf(card("d"))),
    KanbanColumn(id = DONE, title = "Done", cards = emptyList()),
)

private fun at(column: Int, index: Int): KanbanTarget = KanbanTarget(column = column, index = index)

private fun rect(column: Int, row: Int): Rect = Rect(
    left = column * (WIDE + SPACE),
    top = row * (TALL + SPACE),
    right = column * (WIDE + SPACE) + WIDE,
    bottom = row * (TALL + SPACE) + TALL,
)

class KanbanLogicTest : FunSpec({
    context("a move") {
        test("takes a card out of its column and puts it at its place in another column") {
            val moved = KanbanMove(cardId = "b", fromColumn = TODO, toColumn = DOING, toIndex = 1).applyTo(board)

            moved[0].cards.map(KanbanCard::id) shouldBe listOf("a", "c")
            moved[1].cards.map(KanbanCard::id) shouldBe listOf("d", "b")
        }

        test("moves a card within its column and keeps the place inside the column") {
            val moved = KanbanMove(cardId = "a", fromColumn = TODO, toColumn = TODO, toIndex = 9).applyTo(board)

            moved[0].cards.map(KanbanCard::id) shouldBe listOf("b", "c", "a")
        }

        test("leaves the columns alone when no column holds the card") {
            KanbanMove(cardId = "x", fromColumn = TODO, toColumn = DONE, toIndex = 0).applyTo(board) shouldBe board
        }
    }

    context("the grid of cards") {
        val grid = KanbanGrid(sizes = listOf(3, 1, 0))

        test("walks the focus up, down and to the ends of a column") {
            grid.focusStep(from = at(column = 0, index = 0), key = KanbanKey.Up).shouldBeNull()
            grid.focusStep(from = at(column = 0, index = 0), key = KanbanKey.Down) shouldBe at(column = 0, index = 1)
            grid.focusStep(from = at(column = 0, index = 2), key = KanbanKey.Down).shouldBeNull()
            grid.focusStep(from = at(column = 0, index = 1), key = KanbanKey.First) shouldBe at(column = 0, index = 0)
            grid.focusStep(from = at(column = 0, index = 0), key = KanbanKey.Last) shouldBe at(column = 0, index = 2)
            grid.focusStep(from = at(column = 2, index = 0), key = KanbanKey.Last).shouldBeNull()
            grid.focusStep(from = at(column = 2, index = 0), key = KanbanKey.First).shouldBeNull()
        }

        test("walks the focus to the nearest column with cards and keeps the row where it can") {
            grid.focusStep(from = at(column = 0, index = 2), key = KanbanKey.Next) shouldBe at(column = 1, index = 0)
            grid.focusStep(from = at(column = 1, index = 0), key = KanbanKey.Next).shouldBeNull()
            grid.focusStep(from = at(column = 1, index = 0), key = KanbanKey.Previous) shouldBe
                at(column = 0, index = 0)
        }

        test("moves a picked card within its column, where it leaves a gap, and into the columns beside it") {
            val origin = at(column = 0, index = 1)

            grid.moveStep(origin = origin, from = origin, key = KanbanKey.Down) shouldBe at(column = 0, index = 2)
            grid.moveStep(origin = origin, from = at(column = 0, index = 2), key = KanbanKey.Down) shouldBe
                at(column = 0, index = 2)
            grid.moveStep(origin = origin, from = origin, key = KanbanKey.Up) shouldBe at(column = 0, index = 0)
            grid.moveStep(origin = origin, from = origin, key = KanbanKey.Next) shouldBe at(column = 1, index = 1)
            grid.moveStep(origin = origin, from = at(column = 1, index = 1), key = KanbanKey.Next) shouldBe
                at(column = 2, index = 0)
            grid.moveStep(origin = origin, from = at(column = 2, index = 0), key = KanbanKey.Next) shouldBe
                at(column = 2, index = 0)
            grid.moveStep(origin = origin, from = origin, key = KanbanKey.Previous) shouldBe at(column = 0, index = 1)
            grid.moveStep(origin = origin, from = at(column = 1, index = 0), key = KanbanKey.Last) shouldBe
                at(column = 1, index = 1)
            grid.moveStep(origin = origin, from = at(column = 1, index = 1), key = KanbanKey.First) shouldBe
                at(column = 1, index = 0)
        }
    }

    context("the hits of the pointer") {
        val columns = listOf(0, 1, 2).map { column -> rect(column = column, row = 0).copy(bottom = TALL * 9) }
        val first = listOf(rect(column = 0, row = 0), rect(column = 0, row = 1))
        val cards = listOf(first, listOf(rect(column = 1, row = 0)))
        val hits = KanbanHits(columns = columns, cards = cards + listOf(emptyList()))

        test("find the column under the pointer, or the nearest one, and the place between its cards") {
            hits.targetAt(point = Offset(x = 50f, y = 0f)) shouldBe at(column = 0, index = 0)
            hits.targetAt(point = Offset(x = 50f, y = 80f)) shouldBe at(column = 0, index = 2)
            hits.targetAt(point = Offset(x = 105f, y = 80f)) shouldBe at(column = 0, index = 2)
            hits.targetAt(point = Offset(x = 160f, y = 30f)) shouldBe at(column = 1, index = 1)
            hits.targetAt(point = Offset(x = 900f, y = 0f)) shouldBe at(column = 2, index = 0)
            val none = KanbanHits(columns = emptyList(), cards = emptyList())
            none.targetAt(point = Offset.Zero).shouldBeNull()
        }

        test("place the line between two cards, below the last card or at the top of an empty column") {
            hits.lineOf(target = at(column = 0, index = 1), inset = 4f, gap = SPACE) shouldBe
                KanbanLine(left = 4f, right = 96f, y = 45f)
            hits.lineOf(target = at(column = 0, index = 0), inset = 4f, gap = SPACE) shouldBe
                KanbanLine(left = 4f, right = 96f, y = -5f)
            hits.lineOf(target = at(column = 2, index = 0), inset = 4f, gap = SPACE) shouldBe
                KanbanLine(left = 224f, right = 316f, y = 4f)
            hits.lineOf(target = at(column = 5, index = 0), inset = 4f, gap = SPACE).shouldBeNull()
        }
    }
})
