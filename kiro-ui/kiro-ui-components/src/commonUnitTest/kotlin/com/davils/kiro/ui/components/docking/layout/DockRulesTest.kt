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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val A: String = "a"
private const val B: String = "b"
private const val C: String = "c"
private const val TOOL: String = "tool"
private const val LOG: String = "log"

private val tabs: DockLayout = DockLayout.of(root = DockGroup(listOf(A, B)))
private val layout: DockLayout = tabs.settle(view = TOOL, edge = DockEdge.End, isOpen = true)

private fun DockLayout.columns(): List<List<String>> = groups.map { group -> group.views }

private fun DockLayout.popped(view: String): DockLayout = move(view = view, target = DockTarget.Window())

private fun DockLayout.stripe(): List<String> = panels.map { panel -> panel.view }

private fun DockLayout.isOpen(view: String): Boolean {
    val panel = panelOf(view)
    return panel.shouldNotBeNull().isOpen
}

class DockRulesTest : FunSpec({
    context("a tool window") {
        test("never becomes a tab, wherever it is moved to") {
            val group = layout.groups.single()
            val targets = listOf(
                DockTarget.Tab(),
                DockTarget.Tab(group = group.id, index = 0),
                DockTarget.Beside(group = group.id, side = DockSide.End),
                DockTarget.Rim(DockSide.Bottom),
            )

            targets.forEach { target ->
                layout.allows(view = TOOL, target = target) shouldBe false
                layout.move(view = TOOL, target = target) shouldBe layout
                layout.allows(view = C, target = target) shouldBe true
            }
            val free = layout.ruled(FREE).move(view = TOOL, target = DockTarget.Tab())
            free.columns() shouldBe listOf(listOf(A, B, TOOL))
        }

        test("goes to another edge, to a window of its own and back") {
            val target = DockTarget.Stripe(DockEdge.Bottom)
            val away = layout.popped(TOOL)

            layout.allows(view = TOOL, target = target) shouldBe true
            layout.move(view = TOOL, target = target).homes[TOOL] shouldBe DockEdge.Bottom
            away.columns() shouldBe listOf(listOf(A, B), listOf(TOOL))
            away.attach(away.windows.single().id).isOpen(TOOL) shouldBe true
        }

        test("comes back to its place on the stripe, however many are away") {
            val views = listOf(TOOL, LOG, C, "d")
            val stripe = views.fold(tabs) { found, view -> found.settle(view = view, edge = DockEdge.End) }
            val away = listOf(LOG, TOOL).fold(stripe) { found, view -> found.popped(view) }
            val moved = away.move(view = "d", target = DockTarget.Stripe(edge = DockEdge.End, index = 0))

            away.close(LOG).stripe() shouldBe listOf(LOG, C, "d")
            away.move(view = LOG, target = DockTarget.Stripe(DockEdge.End)).stripe() shouldBe listOf(LOG, C, "d")
            away.windows.fold(away) { found, window -> found.attach(window.id) }.stripe() shouldBe views
            moved.close(TOOL).stripe() shouldBe listOf(TOOL, "d", C)
            moved.close(LOG).stripe() shouldBe listOf(LOG, "d", C)
        }

        test("opens at its home although it lies nowhere") {
            val known = DockLayout.of(root = DockGroup(listOf(A)), homes = mapOf(LOG to DockEdge.Bottom))

            known.open(LOG).isOpen(LOG) shouldBe true
            known.open(LOG).columns() shouldBe listOf(listOf(A))
        }

        test("leaves the tabs when it settles, or when the rules change") {
            val free = layout.ruled(FREE).move(view = TOOL, target = DockTarget.Tab())
            val ruled = free.ruled(DockRules())
            val settled = tabs.settle(view = B, edge = DockEdge.Bottom)

            ruled.columns() shouldBe listOf(listOf(A, B))
            ruled.panelOf(TOOL)?.edge shouldBe DockEdge.End
            settled.columns() shouldBe listOf(listOf(A))
            settled.isOpen(B) shouldBe false
        }

        test("stays alone in its window, also where windows are shared") {
            val shared = layout.ruled(DockRules(isWindowShared = true)).popped(TOOL)
            val window = shared.windows.single().id

            shared.allows(view = A, target = DockTarget.Rim(side = DockSide.End, window = window)) shouldBe false
            val more = shared.popped(A).open(C)
            more.columns() shouldBe listOf(listOf(B), listOf(TOOL), listOf(A, C))
        }
    }

    context("a window of its own") {
        test("takes no second view, and what opens next becomes a tab of the main area") {
            val away = tabs.popped(B)
            val group = checkNotNull(away.groupOf(B)).id
            val window = away.windows.single().id
            val targets = listOf(
                DockTarget.Tab(group),
                DockTarget.Beside(group = group, side = DockSide.End),
                DockTarget.Rim(side = DockSide.End, window = window),
            )

            targets.forEach { target -> away.move(view = C, target = target) shouldBe away }
            away.open(C).columns() shouldBe listOf(listOf(A, C), listOf(B))
            away.open(view = C, isBeside = true).columns() shouldBe listOf(listOf(A), listOf(C), listOf(B))
            val empty = away.popped(A).open(C)
            empty.columns() shouldBe listOf(listOf(C), listOf(B), listOf(A))
        }

        test("keeps the view in front when it held several, and the tabs stay as they were") {
            val opened = layout.ruled(FREE).open(C)
            val free = opened.popped(B)
            val group = checkNotNull(free.groupOf(B)).id
            val more = free
                .move(view = LOG, target = DockTarget.Tab(group))
                .move(view = TOOL, target = DockTarget.Beside(group = group, side = DockSide.End))
            val ruled = more.open(LOG).ruled(DockRules())

            ruled.windows.single().root shouldBe ruled.groupOf(LOG)
            ruled.columns() shouldBe listOf(listOf(A, C, B), listOf(LOG))
            ruled.groups.first().active shouldBe C
            ruled.current shouldBe ruled.groupOf(LOG)?.id
            ruled.isOpen(TOOL) shouldBe false
        }

        test("gives the tabs back to a main area that is empty") {
            val start = DockLayout.EMPTY.ruled(FREE).open(A)
            val free = start.popped(A).open(B)
            val ruled = free.open(A).ruled(DockRules())

            free.root.shouldBeNull()
            ruled.columns() shouldBe listOf(listOf(B), listOf(A))
            ruled.panels.shouldBeEmpty()
        }
    }
})
