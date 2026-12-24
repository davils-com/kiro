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

package com.davils.kiro.ui.diagram.level

import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.diagram.fixture.Dice
import com.davils.kiro.ui.diagram.level.internal.LevelEdge
import com.davils.kiro.ui.diagram.level.internal.LevelGaps
import com.davils.kiro.ui.diagram.level.internal.LevelItem
import com.davils.kiro.ui.diagram.level.internal.LevelLayout
import com.davils.kiro.ui.diagram.level.internal.LevelPin
import com.davils.kiro.ui.diagram.level.internal.LevelPlan
import com.davils.kiro.ui.diagram.level.internal.Orientation
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.math.abs

private const val EXACT: Float = 0.01f
private const val WIDTH: Float = 80f
private const val HEIGHT: Float = 30f
private const val LONG: Int = 3
private const val LAST: Int = 5
private const val GRAPHS: Int = 60
private const val MOST_NODES: Int = 24

private val gaps = LevelGaps(across = 40f, along = 48f, lines = 20f)

private fun items(count: Int): List<LevelItem> = List(count) { LevelItem(across = WIDTH, along = HEIGHT) }

private fun edges(vararg pairs: Pair<Int, Int>): List<LevelEdge> =
    pairs.map { [from, to] -> LevelEdge(from = from, to = to) }

private fun planOf(count: Int, vararg pairs: Pair<Int, Int>): LevelPlan =
    LevelLayout.place(items = items(count), edges = edges(*pairs), gaps = gaps)

private fun overlaps(centers: List<Offset>): List<Pair<Int, Int>> = centers.indices.flatMap { first ->
    val others = (first + 1..centers.lastIndex).filter { second ->
        val way = centers[first] - centers[second]
        abs(way.x) < WIDTH + gaps.across - EXACT && abs(way.y) < HEIGHT
    }
    others.map { second -> first to second }
}

private fun oriented(dice: Dice, count: Int): List<LevelEdge> {
    val edges = List(count * 2) { LevelEdge(from = dice.next(count), to = dice.next(count)) }
    val open = edges.filter { edge -> edge.from != edge.to }
    val turned = Orientation.isTurned(count = count, edges = open)
    return open.zip(turned) { edge, isTurned -> edge.takeUnless { isTurned } ?: edge.turned() }
}

class LevelLayoutTest : FunSpec({
    test("a chain is a straight line") {
        val plan = planOf(count = 3, 0 to 1, 1 to 2)

        plan.centers.map { center -> center.x }.distinct() shouldContainExactly listOf(WIDTH / 2)
        plan.centers.zipWithNext { first, second -> second.y - first.y }.forEach { step ->
            step shouldBe (HEIGHT + gaps.along).plusOrMinus(EXACT)
        }
        plan.across shouldBe WIDTH
        plan.along shouldBe (HEIGHT * LONG + gaps.along * 2).plusOrMinus(EXACT)
    }

    test("a parent stands over the middle of its children") {
        val [parent, first, second] = planOf(count = 3, 0 to 1, 0 to 2).centers

        parent.x shouldBeGreaterThan first.x - EXACT
        second.x shouldBeGreaterThan parent.x - EXACT
    }

    test("links that need not cross do not") {
        val plan = planOf(count = 6, 0 to 5, 1 to 4, 2 to 3)
        val above = (0..2).sortedBy { index -> plan.centers[index].x }
        val below = (LONG..LAST).sortedBy { index -> plan.centers[index].x }
        below shouldContainExactly above.map { index -> LAST - index }
    }

    test("a circle turns one link, and a link to itself none") {
        val circle = edges(0 to 1, 1 to 2, 2 to 0)
        Orientation.isTurned(count = 3, edges = circle) shouldContainExactly listOf(false, false, true)
    }

    test("a long link keeps its distance, and a label its place") {
        val label = LevelItem(across = WIDTH, along = HEIGHT)
        val long = listOf(LevelEdge(from = 0, to = 1, span = LONG, label = label))
        val plan = LevelLayout.place(items = items(2), edges = long, gaps = gaps)

        plan.along shouldBe ((HEIGHT + gaps.along) * LONG).plusOrMinus(EXACT)
        plan.labels.single()?.x shouldBe WIDTH / 2
    }

    test("pins stand at the start and at the end") {
        val sides = listOf(LevelPin.Last, LevelPin.First)
        val pins = sides.map { pin -> LevelItem(across = 0f, along = 0f, pin = pin) }
        val edges = edges(1 to 3, 2 to 3, 3 to 4, 2 to 0)
        val heights = LevelLayout.place(items = pins + items(LONG), edges = edges, gaps = gaps).centers.map(Offset::y)

        heights[0] shouldBe heights.max()
        heights[1] shouldBe heights.min()
    }

    test("nothing takes no place") {
        val plan = planOf(count = 0)
        plan.centers.shouldBeEmpty()
        plan.across shouldBe 0f
        plan.along shouldBe 0f
    }

    test("in any graph nodes keep their distance and every link goes down") {
        repeat(GRAPHS) { seed ->
            val dice = Dice(seed)
            val count = dice.next(MOST_NODES) + 2
            val edges = oriented(dice = dice, count = count)
            val plan = LevelLayout.place(items = items(count), edges = edges, gaps = gaps)

            overlaps(plan.centers).shouldBeEmpty()
            edges.zip(plan.routes).forEach { [edge, route] ->
                route.first() shouldBe plan.centers[edge.from]
                route.last() shouldBe plan.centers[edge.to]
                route.zipWithNext { first, second -> second.y - first.y }.all { step -> step >= 0f } shouldBe true
            }
        }
    }
})
