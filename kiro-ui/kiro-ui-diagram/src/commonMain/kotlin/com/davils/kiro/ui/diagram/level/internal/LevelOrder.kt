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

internal class LevelOrder(private val graph: LevelGraph) {
    private val places = IntArray(graph.vertices.size)
    private val rows = graph.layers.map { layer -> layer.toIntArray() }

    fun arranged(): List<IntArray> {
        rows.forEach(::place)
        var best = rows.map { row -> row.copyOf() }
        var fewest = crossings()
        val rounds = FEW_ROUNDS.takeIf { graph.vertices.size > MANY } ?: ROUNDS
        var round = 0
        while (round < rounds && fewest > 0) {
            sweep(isDown = round % 2 == 0, isTurning = round % TURNS >= 2)
            if (graph.vertices.size <= MANY) swap()
            val count = crossings()
            if (count < fewest) {
                fewest = count
                best = rows.map { row -> row.copyOf() }
            }
            round++
        }
        return best
    }

    private fun place(row: IntArray) {
        row.forEachIndexed { index, vertex -> places[vertex] = index }
    }

    private fun sweep(isDown: Boolean, isTurning: Boolean) {
        val order = rows.indices.toList().takeIf { isDown } ?: rows.indices.reversed()
        order.forEach { index ->
            val row = rows[index]
            val keys = row.associateWith { vertex -> keyOf(vertex = vertex, isDown = isDown) }
            val start = row.toList().takeUnless { isTurning } ?: row.reversed()
            val sorted = start.sortedBy(keys::getValue)
            sorted.forEachIndexed { place, vertex -> row[place] = vertex }
            place(row)
        }
    }

    private fun keyOf(vertex: Int, isDown: Boolean): Float {
        val keys = neighbors(vertex = vertex, isAbove = isDown)
        return (keys.sum() / keys.size).takeIf { keys.isNotEmpty() } ?: places[vertex].toFloat()
    }

    private fun neighbors(vertex: Int, isAbove: Boolean): List<Float> {
        val above = graph.incoming(vertex).takeIf { isAbove }
        return above?.map { segment -> keyOf(vertex = segment.from, shift = segment.tail) }
            ?: graph.outgoing(vertex).map { segment -> keyOf(vertex = segment.to, shift = segment.head) }
    }

    private fun keyOf(vertex: Int, shift: Float): Float = places[vertex] + shift / (graph.vertices[vertex].across + 1)

    private fun swap() {
        rows.forEach { row ->
            row.indices.drop(1).forEach { index ->
                val left = row[index - 1]
                val right = row[index]
                if (gain(left = left, right = right) > 0) {
                    row[index - 1] = right
                    row[index] = left
                    places[right] = index - 1
                    places[left] = index
                }
            }
        }
    }

    private fun gain(left: Int, right: Int): Int = listOf(true, false).sumOf { isAbove ->
        val first = neighbors(vertex = left, isAbove = isAbove)
        val second = neighbors(vertex = right, isAbove = isAbove)
        first.sumOf { one -> second.sumOf { other -> one.compareTo(other) } }
    }

    private fun crossings(): Int = graph.layers.sumOf(::crossingsBelow)

    private fun crossingsBelow(layer: List<Int>): Int {
        val segments = layer.flatMap(graph::outgoing)
        val ends = segments.map { segment ->
            keyOf(vertex = segment.from, shift = segment.tail) to keyOf(vertex = segment.to, shift = segment.head)
        }
        val sorted = ends.sortedWith(compareBy({ end -> end.first }, { end -> end.second }))
        val seen = mutableListOf<Float>()
        return sorted.sumOf { [_, end] ->
            val found = seen.binarySearch { other -> 1.takeIf { other > end } ?: -1 }
            val place = -found - 1
            seen.add(index = place, element = end)
            seen.lastIndex - place
        }
    }

    private companion object {
        const val ROUNDS: Int = 12
        const val FEW_ROUNDS: Int = 2
        const val TURNS: Int = 4
        const val MANY: Int = 4_000
    }
}
