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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val TOLERANCE: Float = 4f

private fun actions(id: Int): HandleActions = HandleActions(
    begin = { check(id >= 0) },
    dragTo = {},
    end = {},
    nudge = {},
    moveBy = {},
    reachOf = { pixels -> pixels },
    step = { 1f },
    isResting = { true },
)

private val column = HandleSpot(
    isVerticalLine = true,
    bounds = Rect(left = 99f, top = 0f, right = 101f, bottom = 200f),
    actions = actions(1),
)
private val leftRow = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 0f, top = 79f, right = 99f, bottom = 81f),
    actions = actions(2),
)
private val rightRow = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 101f, top = 79f, right = 300f, bottom = 81f),
    actions = actions(3),
)
private val lowerRightRow = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 101f, top = 85f, right = 300f, bottom = 87f),
    actions = actions(6),
)
private val lowerLeftRow = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 0f, top = 85f, right = 99f, bottom = 87f),
    actions = actions(7),
)
private val upperColumn = HandleSpot(
    isVerticalLine = true,
    bounds = Rect(left = 119f, top = 0f, right = 121f, bottom = 149f),
    actions = actions(8),
)
private val lowerColumn = HandleSpot(
    isVerticalLine = true,
    bounds = Rect(left = 119f, top = 151f, right = 121f, bottom = 300f),
    actions = actions(9),
)
private val crossing = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 0f, top = 149f, right = 300f, bottom = 151f),
    actions = actions(4),
)
private val apart = HandleSpot(
    isVerticalLine = false,
    bounds = Rect(left = 150f, top = 39f, right = 300f, bottom = 41f),
    actions = actions(5),
)

private fun crossingsOf(vararg spots: HandleSpot): List<Crossing> =
    crossingsOf(spots = spots.toList(), tolerance = TOLERANCE)

class JunctionsTest : FunSpec({
    context("crossings") {
        test("finds rows that end on both sides of a column") {
            val crossings = crossingsOf(column, leftRow, rightRow)

            crossings.map { crossing -> crossing.point } shouldBe List(2) { Offset(x = 100f, y = 80f) }
            crossings.map { crossing -> crossing.lines } shouldBe listOf(
                setOf(column.actions, leftRow.actions),
                setOf(column.actions, rightRow.actions),
            )
        }

        test("finds lines that cross") {
            crossingsOf(column, crossing).single().point shouldBe Offset(x = 100f, y = 150f)
        }

        test("ignores rows that do not reach the column") {
            crossingsOf(column, apart).shouldBeEmpty()
        }
    }

    context("bonds") {
        test("tie rows on both sides of a column with their distance") {
            bondsOf(crossingsOf(column, leftRow, lowerRightRow)) shouldBe
                listOf(Bond(line = leftRow.actions, other = lowerRightRow.actions, distance = 6f))
        }

        test("tie columns on both sides of a row") {
            bondsOf(crossingsOf(crossing, upperColumn, lowerColumn)) shouldBe
                listOf(Bond(line = upperColumn.actions, other = lowerColumn.actions, distance = 0f))
        }

        test("never tie rows that lie above each other") {
            bondsOf(crossingsOf(column, leftRow, lowerLeftRow)).shouldBeEmpty()
            bondsOf(crossingsOf(column, leftRow, crossing)).shouldBeEmpty()
        }
    }

    context("junctions") {
        val crossings = crossingsOf(column, leftRow, rightRow)
        val pair = setOf(leftRow.actions, rightRow.actions)

        test("move two handles each while their rows are not joined") {
            val junctions = junctionsOf(crossings = crossings)

            junctions.map { junction -> junction.lines } shouldBe listOf(
                listOf(column.actions, leftRow.actions),
                listOf(column.actions, rightRow.actions),
            )
            junctions.any { junction -> junction.isJoined } shouldBe false
        }

        test("become one that moves three handles once their rows are joined") {
            val junction = junctionsOf(crossings = crossings, joined = setOf(pair)).single()

            junction.columns shouldBe listOf(column.actions)
            junction.rows shouldBe listOf(leftRow.actions, rightRow.actions)
            junction.isJoined shouldBe true
            junction.key shouldBe setOf(column.actions, leftRow.actions)
        }

        test("keep the key of the one that was moved last") {
            val lead = setOf(column.actions, rightRow.actions)

            junctionsOf(crossings = crossings, joined = setOf(pair), lead = lead).single().key shouldBe lead
        }
    }
})
