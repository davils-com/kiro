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
import com.davils.kiro.ui.diagram.level.internal.LevelPin
import com.davils.kiro.ui.diagram.level.internal.Orientation
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowPoint

internal class FlowThreads(private val model: FlowModel, private val tree: FlowTree) {
    fun of(group: Int?, members: List<FlowPoint>, ports: List<Port>): List<Thread> {
        val places = members.withIndex().associate { [index, member] -> member to index }
        val inner = model.links.mapIndexedNotNull { index, link ->
            val from = places[tree.memberFor(point = link.from, group = group)]
            val to = places[tree.memberFor(point = link.to, group = group)]
            val isHere = from != null && to != null && from != to
            Thread(link = index, from = from ?: 0, to = to ?: 0).takeIf { isHere }
        }
        val edges = inner.map { thread -> LevelEdge(from = thread.from, to = thread.to) }
        val turned = Orientation.isTurned(count = members.size, edges = edges)
        val leaving = ports.mapIndexed { index, port ->
            val link = model.links[port.link]
            val point = link.from.takeIf { port.isLeaving } ?: link.to
            val member = places.getValue(checkNotNull(tree.memberFor(point = point, group = group)))
            val out = Thread(link = port.link, from = member, to = members.size + index, isBackward = !port.isLeaving)
            out.takeIf { port.side == LevelPin.Last } ?: out.turned()
        }
        return inner.zip(turned) { thread, isTurned -> thread.takeUnless { isTurned } ?: thread.turned() } + leaving
    }

    fun portsOf(index: Int, member: FlowPoint, threads: List<Thread>): List<Port> {
        val leaving = threads.filter { thread -> thread.from == index }.map { thread ->
            Port(link = thread.link, side = LevelPin.Last, isLeaving = !thread.isBackward)
        }
        val coming = threads.filter { thread -> thread.to == index }.map { thread ->
            Port(link = thread.link, side = LevelPin.First, isLeaving = thread.isBackward)
        }
        return (leaving + coming).filter { port ->
            val link = model.links[port.link]
            val end = link.from.takeIf { port.isLeaving } ?: link.to
            end != member
        }
    }
}
