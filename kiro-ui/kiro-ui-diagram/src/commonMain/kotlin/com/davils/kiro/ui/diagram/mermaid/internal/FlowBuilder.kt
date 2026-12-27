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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.ui.diagram.Limits
import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowGroup
import com.davils.kiro.ui.diagram.model.internal.FlowKind
import com.davils.kiro.ui.diagram.model.internal.FlowLink
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowNode
import com.davils.kiro.ui.diagram.model.internal.FlowPoint
import com.davils.kiro.ui.diagram.model.internal.FlowStroke
import com.davils.kiro.ui.diagram.model.internal.NodeShape

internal class FlowBuilder(private val kind: FlowKind, private val problem: Problem) {
    private val nodes = LinkedHashMap<String, NodeDraft>()
    private val links = mutableListOf<LinkDraft>()
    private val groups = mutableListOf<GroupDraft>()
    private var direction = FlowDirection.Down

    var current: Int? = null
        private set

    fun turn(direction: FlowDirection) {
        val group = current?.let { index -> groups[index] }
        group?.direction = direction
        if (group == null) this.direction = direction
    }

    fun node(id: String, position: Int, shape: NodeShape? = null, label: String? = null) {
        val standard = NodeShape.Rounded.takeIf { kind == FlowKind.States } ?: NodeShape.Rectangle
        val node = nodes.getOrPut(id) { NodeDraft(label = id, shape = standard, group = null) }
        node.label = label ?: node.label
        node.shape = shape ?: node.shape
        node.group = node.group ?: current
        if (nodes.size + groups.size > Limits.NODES) problem.tooComplex(position)
    }

    fun link(from: String, to: String, stroke: FlowStroke, position: Int) {
        links(from = listOf(from), to = listOf(to), stroke = stroke, position = position)
    }

    fun links(from: List<String>, to: List<String>, stroke: FlowStroke, position: Int) {
        if (links.size + from.size.toLong() * to.size > Limits.LINKS) problem.tooComplex(position)
        if (!problem.isNone) return
        from.forEach { start ->
            links += to.map { end -> LinkDraft(from = start, to = end, stroke = stroke, position = position) }
        }
    }

    fun open(id: String, title: String, position: Int) {
        groups += GroupDraft(id = id, title = title, parent = current)
        current = groups.lastIndex
        val isTooDeep = generateSequence(current) { index -> groups[index].parent }.count() > Limits.DEPTH
        if (isTooDeep || nodes.size + groups.size > Limits.NODES) problem.tooComplex(position)
    }

    fun close(position: Int) {
        val group = current?.let { index -> groups[index] }
        if (group == null) problem.unexpected(position)
        current = group?.parent
    }

    fun build(position: Int): FlowModel? {
        if (current != null) problem.incomplete(position)
        if (!problem.isNone) return null
        val places = groups.withIndex().associate { [index, group] -> group.id to index }
        val shown = nodes.filterKeys { id -> id !in places }
        val points = places.mapValues { place -> FlowPoint(index = place.value, isGroup = true) } +
            shown.keys.withIndex().associate { [index, id] -> id to FlowPoint(index = index, isGroup = false) }
        val model = FlowModel(
            kind = kind,
            direction = direction,
            nodes = shown.values.map { node -> FlowNode(label = node.label, shape = node.shape, group = node.group) },
            links = links.map { link -> linkOf(link = link, points = points) },
            groups = groups.map { group ->
                FlowGroup(title = group.title, parent = group.parent, direction = group.direction)
            },
        )
        val within = links.zip(model.links).firstOrNull { [_, link] -> model.isWithin(link) }
        within?.let { [draft, _] -> problem.unexpected(draft.position) }
        return model.takeIf { problem.isNone }
    }

    private fun linkOf(link: LinkDraft, points: Map<String, FlowPoint>): FlowLink = FlowLink(
        from = points.getValue(link.from),
        to = points.getValue(link.to),
        stroke = link.stroke,
    )

    private fun FlowModel.isWithin(link: FlowLink): Boolean {
        val isUnder = link.from.isGroup && link.from.index in groupsOf(link.to)
        val isOver = link.to.isGroup && link.to.index in groupsOf(link.from)
        return isUnder || isOver
    }

    private fun FlowModel.groupsOf(point: FlowPoint): Sequence<Int> {
        val home = groups.getOrNull(point.index)?.parent.takeIf { point.isGroup }
            ?: nodes.getOrNull(point.index)?.group.takeUnless { point.isGroup }
        return generateSequence(home) { index -> groups[index].parent }
    }
}
