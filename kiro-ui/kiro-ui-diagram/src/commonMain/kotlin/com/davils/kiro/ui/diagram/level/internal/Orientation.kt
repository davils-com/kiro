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

internal object Orientation {
    private const val NEW: Int = 0
    private const val OPEN: Int = 1
    private const val DONE: Int = 2

    fun isTurned(count: Int, edges: List<LevelEdge>): List<Boolean> {
        val outgoing = List(count) { mutableListOf<Int>() }
        edges.forEachIndexed { index, edge -> outgoing[edge.from] += index }
        val turned = BooleanArray(edges.size)
        val states = IntArray(count)
        repeat(count) { start ->
            if (states[start] == NEW) {
                visit(start = start, outgoing = outgoing, edges = edges, states = states, turned = turned)
            }
        }
        return turned.toList()
    }

    private fun visit(
        start: Int,
        outgoing: List<List<Int>>,
        edges: List<LevelEdge>,
        states: IntArray,
        turned: BooleanArray,
    ) {
        val path = ArrayDeque(listOf(start))
        val next = IntArray(states.size)
        states[start] = OPEN
        while (path.isNotEmpty()) {
            val item = path.last()
            val edge = outgoing[item].getOrNull(next[item]++)
            val target = edge?.let { index -> edges[index].to }
            when {
                target == null -> {
                    states[path.removeLast()] = DONE
                }

                states[target] == OPEN -> {
                    turned[edge] = true
                }

                states[target] == NEW -> {
                    states[target] = OPEN
                    path.addLast(target)
                }
            }
        }
    }
}
