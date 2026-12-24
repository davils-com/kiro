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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.level.internal.LevelEdge
import com.davils.kiro.ui.diagram.level.internal.LevelGaps
import com.davils.kiro.ui.diagram.level.internal.LevelItem
import com.davils.kiro.ui.diagram.level.internal.LevelLayout
import com.davils.kiro.ui.diagram.level.internal.LevelPin
import com.davils.kiro.ui.diagram.level.internal.LevelPlan
import com.davils.kiro.ui.diagram.level.internal.Orientation
import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowPoint
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.Words

internal class BlockLayout(private val model: FlowModel, private val measures: Measures) {
    private val tree = FlowTree(model)
    private val loops: Map<FlowPoint, List<Int>> =
        model.links.indices
            .filter { link -> model.links[link].isLoop }
            .groupBy { link -> model.links[link].from }

    fun whole(): Block = levelOf(group = null, direction = model.direction, ports = emptyList())

    private fun levelOf(group: Int?, direction: FlowDirection, ports: List<Port>): Block {
        val members = tree.membersOf(group)
        val threads = threadsOf(group = group, members = members, ports = ports)
        val blocks = members.mapIndexed { index, member ->
            val own = portsOf(index = index, member = member, threads = threads)
            blockOf(member = member, direction = direction, ports = own)
        }
        val axes = Axes(direction)
        val items = blocks.map { block -> axes.itemOf(block.size) } +
            ports.map { port -> LevelItem(across = 0f, along = 0f, pin = port.side) }
        val edges = threads.map { thread -> edgeOf(thread = thread, blocks = blocks, axes = axes) }
        val gaps = LevelGaps(across = measures.gap, along = measures.levelGap, lines = measures.gap / 2)
        val plan = LevelLayout.place(items = items, edges = edges, gaps = gaps)
        val placed = blocks.mapIndexed { index, block ->
            val center = axes.pointOf(point = plan.centers[index], plan = plan)
            block.moved(center - Offset(x = block.size.width / 2, y = block.size.height / 2))
        }
        val content = Content(axes = axes, plan = plan, blocks = placed, threads = threads)
        return framed(group = group, content = content, ports = ports)
    }

    private fun threadsOf(group: Int?, members: List<FlowPoint>, ports: List<Port>): List<Thread> {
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

    private fun portsOf(index: Int, member: FlowPoint, threads: List<Thread>): List<Port> {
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

    private fun blockOf(member: FlowPoint, direction: FlowDirection, ports: List<Port>): Block {
        val block = nodeOf(member = member, isSideways = direction.isSideways).takeUnless { member.isGroup }
            ?: levelOf(
                group = member.index,
                direction = model.groups[member.index].direction.takeIf { ports.isEmpty() } ?: direction,
                ports = ports,
            )
        return loops[member]?.let { links -> looped(block = block, member = member, links = links) } ?: block
    }

    private fun nodeOf(member: FlowPoint, isSideways: Boolean): Block {
        val node = model.nodes.getOrNull(member.index)
        val size = node?.let { found -> measures.sizeOf(node = found, isSideways = isSideways) } ?: Size.Zero
        return Block(size = size, places = mapOf(member to Rect(offset = Offset.Zero, size = size)))
    }

    private fun looped(block: Block, member: FlowPoint, links: List<Int>): Block {
        val sizes = links.map { link -> labelSizeOf(link) ?: Size.Zero }
        val reach = measures.gap / 2
        val side = links.size * reach + sizes.maxOf { size -> size.width } + measures.padding
        val moved = block.moved(Offset(x = side, y = 0f))
        val bounds = moved.places.getValue(member)
        val quarter = bounds.height / 4
        val strands = links.withIndex().associate { [index, link] ->
            val right = bounds.right + reach * (index + 1)
            link to listOf(
                bounds.center - Offset(x = 0f, y = quarter),
                Offset(x = right, y = bounds.center.y - quarter),
                Offset(x = right, y = bounds.center.y + quarter),
                bounds.center + Offset(x = 0f, y = quarter),
            )
        }
        val named = links.zip(sizes).filterNot { [_, size] -> size == Size.Zero }
        val labels = named.associate { [link, size] ->
            val index = links.indexOf(link)
            val left = bounds.right + reach * (index + 1)
            link to Rect(offset = Offset(x = left, y = bounds.center.y - size.height / 2), size = size)
        }
        return Block(
            size = Size(width = block.size.width + side * 2, height = block.size.height),
            places = moved.places,
            strands = moved.strands + strands,
            labels = moved.labels + labels,
            ports = moved.ports,
        )
    }

    private fun edgeOf(thread: Thread, blocks: List<Block>, axes: Axes): LevelEdge {
        val isInner = maxOf(a = thread.from, b = thread.to) < blocks.size
        val label = labelSizeOf(thread.link)?.takeIf { isInner }
        return LevelEdge(
            from = thread.from,
            to = thread.to,
            span = model.links[thread.link].stroke.span,
            label = label?.let { size -> axes.itemOf(size) },
            tail = blocks.getOrNull(thread.from)?.shiftOf(link = thread.link, axes = axes),
            head = blocks.getOrNull(thread.to)?.shiftOf(link = thread.link, axes = axes),
        )
    }

    private fun Block.shiftOf(link: Int, axes: Axes): Float? =
        ports[link]?.let { port -> axes.shiftOf(port = port, size = size) }

    private fun labelSizeOf(link: Int): Size? {
        val label = model.links[link].stroke.label
        val size = measures.ruler.sizeOf(Words(text = label, kind = WordKind.Link))
        val gap = measures.padding / 2
        return Size(width = size.width + gap, height = size.height).takeIf { label.isNotEmpty() }
    }

    private fun framed(group: Int?, content: Content, ports: List<Port>): Block {
        val title = group?.let { index -> titleSizeOf(index) } ?: Size.Zero
        val padding = measures.padding.takeIf { group != null } ?: 0f
        val size = Size(
            width = maxOf(a = content.size.width, b = title.width) + padding * 2,
            height = content.size.height + title.height + padding * 2,
        )
        val origin = Offset(x = (size.width - content.size.width) / 2, y = title.height + padding)
        val bounds = Rect(offset = Offset.Zero, size = size)
        val own = group?.let { index -> FlowPoint(index = index, isGroup = true) to bounds }
        val blocks = content.blocks.map { block -> block.moved(origin) }
        val borders = ports.withIndex().associate { [index, port] ->
            val center = content.pointOf(content.plan.centers[blocks.size + index])
            port.link to content.axes.borderOf(point = center + origin, size = size, side = port.side)
        }
        return Block(
            size = size,
            places = listOfNotNull(own).toMap() + merged(blocks.map { block -> block.places }),
            strands = merged(blocks.map { block -> block.strands }) +
                strandsOf(content = content, blocks = blocks, borders = borders, origin = origin),
            labels = merged(blocks.map { block -> block.labels }) + labelsOf(content = content, origin = origin),
            ports = borders,
        )
    }

    private fun titleSizeOf(group: Int): Size =
        measures.ruler.sizeOf(Words(text = model.groups[group].title, kind = WordKind.Title))

    private fun strandsOf(
        content: Content,
        blocks: List<Block>,
        borders: Map<Int, Offset>,
        origin: Offset,
    ): Map<Int, List<Offset>> = content.threads.withIndex().associate { [index, thread] ->
        val route = content.plan.routes[index].map { point -> content.pointOf(point) + origin }
        val ends = listOf(thread.from, thread.to).map { end ->
            val border = borders[thread.link].takeIf { end >= blocks.size }
            blocks.getOrNull(end)?.run { strands[thread.link] } ?: listOfNotNull(border)
        }
        val [start, end] = ends.takeUnless { thread.isBackward } ?: ends.reversed()
        thread.link to start + (route.takeUnless { thread.isBackward } ?: route.reversed()) + end
    }

    private fun labelsOf(content: Content, origin: Offset): Map<Int, Rect> = buildMap {
        content.threads.forEachIndexed { index, thread ->
            val center = content.plan.labels[index]
            val size = labelSizeOf(thread.link)
            if (center != null && size != null) {
                put(key = thread.link, value = centered(center = content.pointOf(center) + origin, size = size))
            }
        }
    }

    private fun centered(center: Offset, size: Size): Rect =
        Rect(offset = center - Offset(x = size.width / 2, y = size.height / 2), size = size)

    private fun <K, V> merged(maps: List<Map<K, V>>): Map<K, V> = buildMap { maps.forEach(::putAll) }

    private class Content(val axes: Axes, val plan: LevelPlan, val blocks: List<Block>, val threads: List<Thread>) {
        val size: Size = axes.sizeOf(plan)

        fun pointOf(point: Offset): Offset = axes.pointOf(point = point, plan = plan)
    }
}
