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

import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowPoint

internal class FlowTree(private val model: FlowModel) {
    private val members: Map<Int?, List<FlowPoint>> = points().groupBy(::homeOf)

    fun membersOf(group: Int?): List<FlowPoint> = members[group].orEmpty()

    fun memberFor(point: FlowPoint, group: Int?): FlowPoint? =
        generateSequence(point) { inner -> homeOf(inner)?.let { home -> FlowPoint(index = home, isGroup = true) } }
            .firstOrNull { found -> homeOf(found) == group }

    private fun points(): List<FlowPoint> {
        val nodes = model.nodes.indices.map { index -> FlowPoint(index = index, isGroup = false) }
        return nodes + model.groups.indices.map { index -> FlowPoint(index = index, isGroup = true) }
    }

    private fun homeOf(point: FlowPoint): Int? {
        val group = model.groups.getOrNull(point.index)?.parent
        val node = model.nodes.getOrNull(point.index)?.group
        return group.takeIf { point.isGroup } ?: node.takeUnless { point.isGroup }
    }
}
