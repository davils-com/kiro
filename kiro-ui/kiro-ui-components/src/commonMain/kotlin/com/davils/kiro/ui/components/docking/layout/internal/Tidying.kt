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

import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.layout.DockWindow

private const val WHOLE: Float = 100f
private const val LEAST: Float = 5f
private const val USUAL: Float = 25f

internal class Tidying(private val root: DockNode?, private val windows: List<DockWindow>) {
    private val seen: MutableSet<String> = mutableSetOf()
    private val taken: MutableSet<Int> = mutableSetOf()
    private var next: Int = highest() + 1

    fun tidied(
        panels: List<DockPanel>,
        homes: Map<String, DockEdge>,
        limits: Map<String, Set<DockEdge>>,
        edgeSizes: Map<DockEdge, Float>,
        current: Int?,
        rules: DockRules,
    ): DockLayout {
        val main = root?.let(::tidied)
        val others = windows.mapNotNull { window ->
            val id = numbered(window.id)
            tidied(window.root)?.let { node -> DockWindow(id = id, root = node, place = window.place) }
        }
        val kept = panels.filter { panel -> seen.add(panel.view) }
        val nodes = listOfNotNull(main) + others.map { window -> window.root }
        val groups = nodes.flatMap { node -> node.groups() }.map { group -> group.id }
        return DockLayout(
            root = main,
            panels = kept.map { panel -> panel.shown(isOpen = panel.isOpen) },
            windows = others,
            homes = homes,
            limits = limits,
            edgeSizes = edgeSizes.mapValues { [_, size] -> shareOf(size) },
            current = current.takeIf { id -> id in groups } ?: groups.firstOrNull(),
            rules = rules,
        )
    }

    private fun tidied(node: DockNode): DockNode? = when (node) {
        is DockGroup -> tidied(node)
        is DockSplit -> tidied(node)
    }

    private fun tidied(group: DockGroup): DockNode? {
        val views = group.views.filter { view -> seen.add(view) }
        if (views.isEmpty()) return null
        return DockGroup(id = numbered(group.id), views = views, active = group.active)
    }

    private fun tidied(split: DockSplit): DockNode? {
        val sizes = sharesOf(split)
        val kept = split.parts.zip(sizes).mapNotNull { [part, size] -> tidied(part)?.let { node -> node to size } }
        val flat = kept.flatMap { [part, size] -> flattened(part = part, size = size, split = split) }
        if (flat.size < 2) return flat.firstOrNull()?.first
        val total = flat.map { [_, size] -> size }.sum()
        return DockSplit(
            id = numbered(split.id),
            orientation = split.orientation,
            parts = flat.map { [part, _] -> part },
            sizes = flat.map { [_, size] -> size / total * WHOLE },
        )
    }

    private fun flattened(part: DockNode, size: Float, split: DockSplit): List<Pair<DockNode, Float>> {
        val inner = (part as? DockSplit)?.takeIf { found -> found.orientation == split.orientation }
            ?: return listOf(part to size)
        return inner.parts.zip(inner.sizes) { nested, share -> nested to share / WHOLE * size }
    }

    private fun sharesOf(split: DockSplit): List<Float> {
        val isUsable = split.sizes.size == split.parts.size && split.sizes.all { size -> size.isFinite() && size > 0f }
        if (isUsable) return split.sizes
        return split.parts.map { _ -> WHOLE / split.parts.size }
    }

    private fun shareOf(size: Float): Float {
        if (!size.isFinite()) return USUAL
        return size.coerceIn(minimumValue = LEAST, maximumValue = WHOLE - LEAST)
    }

    private fun numbered(id: Int): Int {
        val isFree = id > 0 && taken.add(id)
        if (isFree) return id
        next += 1
        return next.also { found -> taken += found }
    }

    private fun highest(): Int {
        val nodes = listOfNotNull(root) + windows.map { window -> window.root }
        val ids = nodes.flatMap(::idsOf) + windows.map { window -> window.id }
        return ids.maxOrNull() ?: 0
    }

    private fun idsOf(node: DockNode): List<Int> = when (node) {
        is DockGroup -> listOf(node.id)
        is DockSplit -> node.parts.flatMap(::idsOf) + node.id
    }
}
