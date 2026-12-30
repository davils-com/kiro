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

package com.davils.kiro.ui.components.docking.layout.internal

import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockSplit

private const val HALF: Float = 50f

internal fun DockNode.groups(): List<DockGroup> = when (this) {
    is DockGroup -> {
        listOf(this)
    }

    is DockSplit -> {
        parts.flatMap { part -> part.groups() }
    }
}

internal fun DockNode.updated(id: Int, change: (DockNode) -> DockNode): DockNode {
    if (this.id == id) return change(this)
    return when (this) {
        is DockGroup -> {
            this
        }

        is DockSplit -> {
            DockSplit(
                id = this.id,
                orientation = orientation,
                parts = parts.map { part -> part.updated(id = id, change = change) },
                sizes = sizes,
            )
        }
    }
}

internal fun DockNode.without(view: String): DockNode? = when (this) {
    is DockGroup -> without(view)
    is DockSplit -> without(view)
}

internal fun DockNode.withoutAll(views: List<String>): DockNode? =
    views.fold<String, DockNode?>(this) { node, view -> node?.without(view) }

internal fun DockGroup.added(view: String, index: Int?): DockGroup {
    val place = (index ?: views.size).coerceIn(range = 0..views.size)
    return DockGroup(id = id, views = views.take(place) + view + views.drop(place), active = view)
}

internal fun DockNode.beside(part: DockNode, side: DockSide): DockNode = DockSplit(
    orientation = side.orientation,
    parts = listOf(this, part).ordered(side),
    sizes = listOf(HALF, HALF),
)

internal fun DockNode.rimmed(part: DockNode, side: DockSide): DockNode {
    val split = (this as? DockSplit)?.takeIf { found -> found.orientation == side.orientation }
        ?: return beside(part = part, side = side)
    val share = split.sizes.sum() / split.parts.size
    val [before, after] = listOf(part to share).partition { side.isBefore }
    val all = before + split.parts.zip(split.sizes) + after
    return DockSplit(
        id = split.id,
        orientation = split.orientation,
        parts = all.map { [node, _] -> node },
        sizes = all.map { [_, size] -> size },
    )
}

private fun DockGroup.without(view: String): DockGroup? {
    val index = views.indexOf(view)
    if (index < 0) return this
    val rest = views - view
    val next = rest.getOrNull(index) ?: rest.lastOrNull()
    return DockGroup(id = id, views = rest, active = active.takeIf { shown -> shown != view } ?: next)
        .takeIf { rest.isNotEmpty() }
}

private fun DockSplit.without(view: String): DockNode? {
    val kept = parts.zip(sizes).mapNotNull { [part, size] -> part.without(view)?.let { rest -> rest to size } }
    return DockSplit(
        id = id,
        orientation = orientation,
        parts = kept.map { [part, _] -> part },
        sizes = kept.map { [_, size] -> size },
    ).takeIf { kept.isNotEmpty() }
}

private fun <T> List<T>.ordered(side: DockSide): List<T> {
    if (side.isBefore) return asReversed()
    return this
}
