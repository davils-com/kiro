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

package com.davils.kiro.ui.diagram.level.internal

import kotlin.math.abs

internal class LevelPositions(
    private val graph: LevelGraph,
    private val rows: List<IntArray>,
    private val gaps: LevelGaps,
) {
    private val places = FloatArray(graph.vertices.size)

    fun placed(): FloatArray {
        rows.forEach(::pack)
        repeat(ROUNDS) { round ->
            val isDown = round % 2 == 0
            val order = rows.takeIf { isDown } ?: rows.asReversed()
            order.forEach { row ->
                settle(row) { vertex -> meanOf(wishesOf(vertex = vertex, isAbove = isDown, isBelow = !isDown)) }
            }
        }
        repeat(LAST_ROUNDS) {
            rows.forEach { row ->
                settle(row) { vertex -> middleOf(wishesOf(vertex = vertex, isAbove = true, isBelow = true)) }
            }
        }
        val start = places.indices.minOfOrNull { vertex -> places[vertex] - widthOf(vertex) / 2 } ?: 0f
        return FloatArray(places.size) { vertex -> places[vertex] - start }
    }

    private fun pack(row: IntArray) {
        var place = 0f
        row.forEachIndexed { index, vertex ->
            if (index > 0) place += distance(left = row[index - 1], right = vertex)
            places[vertex] = place
        }
    }

    private fun widthOf(vertex: Int): Float = graph.vertices[vertex].across

    private fun distance(left: Int, right: Int): Float {
        val isBetweenLines = !graph.vertices[left].isItem && !graph.vertices[right].isItem
        val gap = gaps.lines.takeIf { isBetweenLines } ?: gaps.across
        return (widthOf(left) + widthOf(right)) / 2 + gap
    }

    private fun settle(row: IntArray, wishOf: (Int) -> Wish?) {
        val runs = ArrayDeque<Run>()
        var offset = 0f
        row.forEachIndexed { index, vertex ->
            if (index > 0) offset += distance(left = row[index - 1], right = vertex)
            val wish = wishOf(vertex) ?: Wish(place = places[vertex], weight = REST)
            runs.addLast(Run(sum = (wish.place - offset) * wish.weight, weight = wish.weight, count = 1))
            while (runs.size > 1 && runs[runs.size - 2].mean > runs.last().mean) {
                val last = runs.removeLast()
                runs.addLast(runs.removeLast() + last)
            }
        }
        apply(row = row, runs = runs)
    }

    private fun apply(row: IntArray, runs: List<Run>) {
        var index = 0
        var offset = 0f
        runs.forEach { run ->
            repeat(run.count) {
                if (index > 0) offset += distance(left = row[index - 1], right = row[index])
                places[row[index]] = run.mean + offset
                index++
            }
        }
    }

    private fun wishesOf(vertex: Int, isAbove: Boolean, isBelow: Boolean): List<Wish> {
        val above = graph.incoming(vertex).map { segment ->
            Wish(place = places[segment.from] + segment.tail - segment.head, weight = segment.weight)
        }
        val below = graph.outgoing(vertex).map { segment ->
            Wish(place = places[segment.to] + segment.head - segment.tail, weight = segment.weight)
        }
        return above.takeIf { isAbove }.orEmpty() + below.takeIf { isBelow }.orEmpty()
    }

    private fun meanOf(wishes: List<Wish>): Wish? {
        val weight = wishes.fold(0f) { sum, wish -> sum + wish.weight }
        val sum = wishes.fold(0f) { sum, wish -> sum + wish.place * wish.weight }
        return Wish(place = sum / weight, weight = weight).takeIf { wishes.isNotEmpty() }
    }

    private fun middleOf(wishes: List<Wish>): Wish? {
        val weight = wishes.fold(0f) { sum, wish -> sum + wish.weight }
        val best = wishes.withIndex().minByOrNull { [index, own] ->
            wishes.fold(index * REST) { cost, other -> cost + other.weight * abs(own.place - other.place) }
        }
        return best?.let { [_, wish] -> Wish(place = wish.place, weight = weight) }
    }

    private companion object {
        const val ROUNDS: Int = 16
        const val LAST_ROUNDS: Int = 6
        const val REST: Float = 0.01f
    }
}
