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
package com.davils.kiro.ui.components.docking.layout

import com.davils.kiro.ui.components.docking.layout.fixture.FREE
import com.davils.kiro.ui.components.docking.layout.fixture.LayoutAction
import com.davils.kiro.ui.components.docking.layout.fixture.TOOLS
import com.davils.kiro.ui.components.docking.layout.internal.groups
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContainDuplicates
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll

private const val STEPS: Int = 60
private const val WHOLE: Float = 100f
private const val NEAR: Float = 0.01f

private val sequences: Arb<List<Int>> = Arb.list(gen = Arb.int(min = 0, max = Int.MAX_VALUE), range = 1..STEPS)

private val rules: Arb<DockRules> = Arb.bind(genA = Arb.boolean(), genB = Arb.boolean()) { isToolTabbed, isShared ->
    DockRules(isToolTabbed = isToolTabbed, isWindowShared = isShared)
}

private fun nodesOf(node: DockNode): List<DockNode> = when (node) {
    is DockGroup -> listOf(node)
    is DockSplit -> node.parts.flatMap(::nodesOf) + node
}

private fun DockLayout.checked() {
    val roots = listOfNotNull(root) + windows.map { window -> window.root }
    val nodes = roots.flatMap(::nodesOf)
    val ids = nodes.map { node -> node.id } + windows.map { window -> window.id }
    ids.shouldNotContainDuplicates()
    views.shouldNotContainDuplicates()
    groups.forEach { group -> (group.active in group.views) shouldBe true }
    nodes.filterIsInstance<DockSplit>().forEach { split -> split.checked() }
    (current in groups.map { group -> group.id }) shouldBe groups.isNotEmpty()
    if (homes.keys.containsAll(TOOLS)) views shouldContainAll TOOLS
    panels.filter { panel -> panel.isOpen && !panel.isIconShown }.shouldBeEmpty()
    panels.filter { panel -> panel.edge !in limits[panel.view].orEmpty() && panel.view in limits }.shouldBeEmpty()
    obeyed()
}

private fun DockLayout.obeyed() {
    val held = windows.map { window -> window.root.groups().flatMap { group -> group.views } }
    val main = root?.groups().orEmpty()
    val crowded = held.filter { views -> views.size > 1 }
    val tabbed = main.flatMap { group -> group.views } + crowded.flatten()
    if (!rules.isToolTabbed) tabbed.filter { view -> view in homes }.shouldBeEmpty()
    if (!rules.isWindowShared) crowded.shouldBeEmpty()
}

private fun DockSplit.checked() {
    val nested = parts.filterIsInstance<DockSplit>()
    (parts.size > 1) shouldBe true
    sizes.size shouldBe parts.size
    sizes.all { size -> size > 0f } shouldBe true
    sizes.sum() shouldBe (WHOLE plusOrMinus NEAR)
    nested.filter { part -> part.orientation == orientation }.shouldBeEmpty()
}

class DockLayoutRulesTest : FunSpec({
    context("the rules of a layout") {
        test("hold after any sequence of actions") {
            checkAll(sequences, rules) { sequence, rules ->
                sequence.fold(DockLayout.EMPTY.ruled(rules)) { layout, action ->
                    val next = LayoutAction(action).applied(layout)
                    next.checked()
                    next
                }
            }
        }

        test("hold for a layout that was made under others, which keeps every view") {
            checkAll(sequences, rules) { sequence, rules ->
                val start = DockLayout.EMPTY.ruled(FREE)
                val layout = sequence.fold(start) { found, action -> LayoutAction(action).applied(found) }
                val ruled = layout.ruled(rules)
                ruled.checked()
                ruled.views.toSet() shouldBe layout.views.toSet()
                ruled.ruled(rules) shouldBe ruled
            }
        }

        test("keep every view of a window that comes back in the main area") {
            checkAll(sequences, rules) { sequence, rules ->
                val start = DockLayout.EMPTY.ruled(rules)
                val layout = sequence.fold(start) { found, action -> LayoutAction(action).applied(found) }
                layout.windows.forEach { window ->
                    val back = layout.attach(window.id)
                    val moved = window.root.groups().flatMap { group -> group.views }
                    back.views.toSet() shouldBe layout.views.toSet()
                    moved.filter { view -> back.windowOf(view) != null }.shouldBeEmpty()
                }
            }
        }
    }
})
