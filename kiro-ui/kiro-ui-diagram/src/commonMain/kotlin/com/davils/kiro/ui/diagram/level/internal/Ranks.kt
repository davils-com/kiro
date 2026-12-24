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

internal object Ranks {
    private val LevelEdge.length: Int get() = span * 2

    fun of(items: List<LevelItem>, edges: List<LevelEdge>): IntArray {
        val outgoing = List(items.size) { mutableListOf<LevelEdge>() }
        val incoming = List(items.size) { mutableListOf<LevelEdge>() }
        edges.forEach { edge ->
            outgoing[edge.from] += edge
            incoming[edge.to] += edge
        }
        val order = sorted(outgoing = outgoing, incoming = incoming)
        val ranks = IntArray(items.size)
        order.forEach { item ->
            ranks[item] = incoming[item].maxOfOrNull { edge -> ranks[edge.from] + edge.length } ?: 0
        }
        order.reversed().forEach { item ->
            val latest = outgoing[item].minOfOrNull { edge -> ranks[edge.to] - edge.length }
            val isDrawnOn = outgoing[item].size > incoming[item].size
            if (latest != null && isDrawnOn) ranks[item] = latest
        }
        return pinned(items = items, ranks = ranks)
    }

    private fun sorted(outgoing: List<List<LevelEdge>>, incoming: List<List<LevelEdge>>): List<Int> {
        val open = IntArray(incoming.size) { item -> incoming[item].size }
        val order = open.indices.filter { item -> open[item] == 0 }.toMutableList()
        var index = 0
        while (index < order.size) {
            outgoing[order[index]].forEach { edge ->
                open[edge.to]--
                if (open[edge.to] == 0) order += edge.to
            }
            index++
        }
        return order
    }

    private fun pinned(items: List<LevelItem>, ranks: IntArray): IntArray {
        val first = ranks.minOrNull() ?: 0
        val last = ranks.maxOrNull() ?: 0
        items.forEachIndexed { index, item ->
            when (item.pin) {
                LevelPin.First -> ranks[index] = first
                LevelPin.Last -> ranks[index] = last
                null -> Unit
            }
        }
        return IntArray(ranks.size) { index -> ranks[index] - first }
    }
}
