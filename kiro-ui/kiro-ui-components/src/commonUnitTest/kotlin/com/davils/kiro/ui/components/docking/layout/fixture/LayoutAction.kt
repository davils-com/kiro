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
package com.davils.kiro.ui.components.docking.layout.fixture

import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget

private const val VIEWS: Int = 9
private const val IDS: Int = 30
private const val PLACES: Int = 7
private const val SHARES: Int = 4

internal val TOOLS: Set<String> = setOf("v0", "v1", "v2")

internal class LayoutAction(private var rest: Int) {
    fun applied(layout: DockLayout): DockLayout {
        val view = "v${next(VIEWS)}"
        val move = { layout.move(view = view, target = targetIn(layout)) }
        val actions = listOf(
            move,
            move,
            move,
            { layout.open(view = view, isBeside = isTaken()) },
            { layout.close(view) },
            { layout.toggle(view = view, isBeside = isTaken()) },
            { layout.attach(idOf(layout.windows.map { window -> window.id })) },
            { layout.resize(split = next(IDS), sizes = listOf(next(SHARES).toFloat(), 1f)) },
            { layout.settle(view = one(TOOLS.toList()), edge = one(DockEdge.entries), isOpen = isTaken()) },
            { limited(layout = layout, view = one(TOOLS.toList()), edge = one(DockEdge.entries)) },
            { layout.showIcon(view = view, isShown = isTaken()) },
        )
        return one(actions).invoke()
    }

    override fun toString(): String = "LayoutAction($rest)"

    private fun limited(layout: DockLayout, view: String, edge: DockEdge): DockLayout =
        layout.settle(view = view, edge = edge, isOpen = isTaken(), edges = setOf(edge, one(DockEdge.entries)))

    private fun targetIn(layout: DockLayout): DockTarget {
        val group = idOf(layout.groups.map { found -> found.id })
        val window = idOf(layout.windows.map { found -> found.id })
        val index = (next(PLACES) - 1).takeIf { found -> found >= 0 }
        val targets = listOf(
            DockTarget.Tab(group = group, index = index),
            DockTarget.Beside(group = group, side = one(DockSide.entries)),
            DockTarget.Rim(side = one(DockSide.entries), window = window.takeIf { isTaken() }),
            DockTarget.Stripe(edge = one(DockEdge.entries), index = index),
            DockTarget.Window(),
        )
        return one(targets)
    }

    private fun idOf(ids: List<Int>): Int = one(ids + -1)

    private fun isTaken(): Boolean = next(2) == 1

    private fun <T> one(choices: List<T>): T = choices[next(choices.size)]

    private fun next(choices: Int): Int {
        val found = rest % choices
        rest /= choices
        return found
    }
}
