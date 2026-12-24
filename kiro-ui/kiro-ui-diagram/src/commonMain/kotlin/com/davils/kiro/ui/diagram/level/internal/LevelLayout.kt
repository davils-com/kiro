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

import androidx.compose.ui.geometry.Offset

internal object LevelLayout {
    private const val LABEL_PULL: Int = 3

    fun place(items: List<LevelItem>, edges: List<LevelEdge>, gaps: LevelGaps): LevelPlan {
        val graph = LevelGraph.of(items = items, edges = edges)
        val rows = LevelOrder(graph).arranged()
        val across = LevelPositions(graph = graph, rows = rows, gaps = gaps).placed()
        val heights = graph.layers.map { layer -> layer.maxOfOrNull { vertex -> graph.vertices[vertex].along } ?: 0f }
        val starts = heights.runningFold(0f) { start, height -> start + height + gaps.along / 2 }
        val points = graph.vertices.mapIndexed { index, vertex ->
            Offset(x = across[index], y = starts[vertex.rank] + heights[vertex.rank] / 2)
        }
        val routes = edges.zip(graph.chains) { edge, chain ->
            routeOf(edge = edge, chain = chain, points = points, items = items)
        }
        return LevelPlan(
            across = points.indices.maxOfOrNull { index -> points[index].x + graph.vertices[index].across / 2 } ?: 0f,
            along = starts.last() - (gaps.along / 2).takeIf { heights.isNotEmpty() }.orZero(),
            centers = points.take(items.size),
            routes = routes,
            labels = graph.chains.map { chain -> chain.label?.let(points::get) },
        )
    }

    private fun Float?.orZero(): Float = this ?: 0f

    private fun routeOf(edge: LevelEdge, chain: Chain, points: List<Offset>, items: List<LevelItem>): List<Offset> {
        val between = chain.vertices.subList(fromIndex = 1, toIndex = chain.vertices.lastIndex)
        val inner = between.flatMap { vertex ->
            List(LABEL_PULL.takeIf { vertex == chain.label } ?: 1) { points[vertex] }
        }
        val start = points[edge.from]
        val end = points[edge.to]
        val tail = edge.tail?.let { shift -> start + Offset(x = shift, y = items[edge.from].along / 2) } ?: start
        val head = edge.head?.let { shift -> end + Offset(x = shift, y = -items[edge.to].along / 2) } ?: end
        return buildList {
            add(tail)
            addAll(inner)
            add(head)
        }
    }
}
