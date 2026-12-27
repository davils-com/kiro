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

package com.davils.kiro.ui.diagram.flow.internal

import com.davils.kiro.ui.diagram.level.internal.LevelEdge
import com.davils.kiro.ui.diagram.level.internal.LevelGraph
import com.davils.kiro.ui.diagram.level.internal.LevelItem
import com.davils.kiro.ui.diagram.model.internal.FlowModel

internal class FlowPoints(private val model: FlowModel) {
    private val tree = FlowTree(model)
    private val paths = FlowThreads(model = model, tree = tree)

    fun count(): Long = countIn(group = null, ports = emptyList())

    private fun countIn(group: Int?, ports: List<Port>): Long {
        val members = tree.membersOf(group)
        val threads = paths.of(group = group, members = members, ports = ports)
        val groups = members.withIndex().filter { [_, member] -> member.isGroup }
        val inner = groups.sumOf { [index, member] ->
            val own = paths.portsOf(index = index, member = member, threads = threads)
            countIn(group = member.index, ports = own)
        }
        val items = members.map { LevelItem(across = 0f, along = 0f) } +
            ports.map { port -> LevelItem(across = 0f, along = 0f, pin = port.side) }
        val edges = threads.map { thread ->
            LevelEdge(from = thread.from, to = thread.to, span = model.links[thread.link].stroke.span)
        }
        return inner + LevelGraph.pointsOf(items = items, edges = edges)
    }
}
