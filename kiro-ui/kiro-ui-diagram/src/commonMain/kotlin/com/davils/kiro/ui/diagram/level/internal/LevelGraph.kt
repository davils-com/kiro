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

internal class LevelGraph private constructor(
    val vertices: List<Vertex>,
    val segments: List<Segment>,
    val chains: List<Chain>,
) {
    val layers: List<List<Int>>

    private val above: List<List<Segment>>
    private val below: List<List<Segment>>

    init {
        val count = vertices.maxOfOrNull { vertex -> vertex.rank + 1 } ?: 0
        val rows = List(count) { mutableListOf<Int>() }
        val incoming = List(vertices.size) { mutableListOf<Segment>() }
        val outgoing = List(vertices.size) { mutableListOf<Segment>() }
        segments.forEach { segment ->
            outgoing[segment.from] += segment
            incoming[segment.to] += segment
        }
        val seen = BooleanArray(vertices.size)
        vertices.indices.sortedBy { index -> vertices[index].rank }.forEach { start ->
            val path = ArrayDeque(listOf(start))
            while (path.isNotEmpty()) {
                val vertex = path.removeLast()
                if (!seen[vertex]) {
                    seen[vertex] = true
                    rows[vertices[vertex].rank] += vertex
                    path += outgoing[vertex].asReversed().map { segment -> segment.to }
                }
            }
        }
        layers = rows
        above = incoming
        below = outgoing
    }

    fun incoming(vertex: Int): List<Segment> = above[vertex]

    fun outgoing(vertex: Int): List<Segment> = below[vertex]

    companion object {
        private const val STRAIGHT: Float = 8f
        private const val BENT: Float = 2f

        fun pointsOf(items: List<LevelItem>, edges: List<LevelEdge>): Long {
            val ranks = Ranks.of(items = items, edges = edges)
            return edges.sumOf { edge -> (ranks[edge.to] - ranks[edge.from] - 1).coerceAtLeast(0).toLong() }
        }

        fun of(items: List<LevelItem>, edges: List<LevelEdge>): LevelGraph {
            val ranks = Ranks.of(items = items, edges = edges)
            val vertices = mutableListOf<Vertex>()
            items.forEachIndexed { index, item ->
                vertices += Vertex(rank = ranks[index], across = item.across, along = item.along, isItem = true)
            }
            val segments = mutableListOf<Segment>()
            val chains = edges.map { edge ->
                val chain = chainOf(edge = edge, vertices = vertices)
                segments += segmentsOf(edge = edge, chain = chain.vertices)
                chain
            }
            return LevelGraph(vertices = vertices, segments = segments, chains = chains)
        }

        private fun chainOf(edge: LevelEdge, vertices: MutableList<Vertex>): Chain {
            val first = vertices[edge.from].rank
            val last = vertices[edge.to].rank
            val middle = (first + last) / 2
            val place = (middle - 1 + middle % 2).takeIf { edge.label != null }
            val start = vertices.size
            for (rank in first + 1..<last) {
                val label = edge.label.takeIf { rank == place }
                val across = label?.across ?: 0f
                vertices += Vertex(rank = rank, across = across, along = label?.along ?: 0f, isItem = false)
            }
            val chain = buildList {
                add(edge.from)
                addAll(start..<vertices.size)
                add(edge.to)
            }
            val label = place?.let { rank -> start + rank - first - 1 }
            return Chain(vertices = chain, label = label)
        }

        private fun segmentsOf(edge: LevelEdge, chain: List<Int>): List<Segment> =
            chain.zipWithNext().mapIndexed { index, [from, to] ->
                val isFirst = index == 0
                val isLast = index == chain.size - 2
                Segment(
                    from = from,
                    to = to,
                    tail = edge.tail.takeIf { isFirst } ?: 0f,
                    head = edge.head.takeIf { isLast } ?: 0f,
                    weight = BENT.takeIf { isFirst || isLast } ?: STRAIGHT,
                )
            }
    }
}
