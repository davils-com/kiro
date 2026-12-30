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

import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.layout.fixture.FREE
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val A: String = "a"
private const val B: String = "b"
private const val C: String = "c"
private const val LOG: String = "log"
private const val TOOL: String = "tool"
private const val HALF: Float = 50f
private const val WHOLE: Float = 100f
private const val MOST: Float = 95f
private const val GONE: Int = 99

private fun tabs(vararg views: String): DockLayout = DockLayout.of(root = DockGroup(views.toList()))

private fun DockLayout.viewsOf(edge: DockEdge): List<String> {
    val found = panels.filter { panel -> panel.edge == edge }
    return found.map { panel -> panel.view }
}

private fun DockLayout.tabs(): List<List<String>> = groups.map { group -> group.views }

private fun DockLayout.actives(): List<String?> = groups.map { group -> group.active }

private fun DockLayout.closed(vararg views: String): DockLayout =
    views.fold(this) { layout, view -> layout.close(view) }

private fun DockLayout.activeWithout(shown: String, closed: String): String? {
    val rest = open(shown).close(closed)
    return rest.actives().single()
}

private fun DockLayout.beside(vararg views: String): DockLayout =
    views.fold(this) { layout, view -> layout.open(view = view, isBeside = true) }

private fun DockLayout.split(): DockSplit = root.shouldBeInstanceOf<DockSplit>()

private fun DockLayout.isOpen(view: String): Boolean {
    val panel = panelOf(view)
    return panel.shouldNotBeNull().isOpen
}

private fun DockLayout.idOf(view: String): Int {
    val group = groupOf(view)
    return group.shouldNotBeNull().id
}

class DockLayoutTest : FunSpec({
    context("a layout") {
        test("opens a view as a tab and shows it when it is open already") {
            val layout = DockLayout.EMPTY.open(A).open(B)

            layout.tabs() shouldBe listOf(listOf(A, B))
            layout.actives() shouldBe listOf(B)
            layout.open(A).actives() shouldBe listOf(A)
            layout.open(A).views shouldBe listOf(A, B)
        }

        test("opens a view beside the group that was used last") {
            val layout = tabs(A).beside(B)
            val more = layout.open(C)

            layout.split().orientation shouldBe Orientation.Horizontal
            layout.split().sizes shouldBe listOf(HALF, HALF)
            layout.tabs() shouldBe listOf(listOf(A), listOf(B))
            layout.current shouldBe layout.idOf(B)
            more.tabs() shouldBe listOf(listOf(A), listOf(B, C))
        }

        test("shows the neighbour of a tab that is closed and is empty after the last one") {
            val layout = tabs(A, B, C)

            layout.activeWithout(shown = B, closed = B) shouldBe C
            layout.activeWithout(shown = C, closed = C) shouldBe B
            layout.activeWithout(shown = A, closed = B) shouldBe A
            layout.closed(A, B, C) shouldBe DockLayout.EMPTY
        }

        test("closes the gap a group leaves and keeps its other sizes in proportion") {
            val layout = tabs(A).beside(B, C)

            layout.split().sizes shouldBe listOf(HALF, HALF / 2, HALF / 2)
            layout.closed(A).split().sizes shouldBe listOf(HALF, HALF)
            layout.closed(A, B).root shouldBe layout.groupOf(C)
        }

        test("moves a tab within its group to the place it is dropped at") {
            val layout = tabs(A, B, C)
            val moved = { view: String, index: Int ->
                layout.move(view = view, target = DockTarget.Tab(group = layout.idOf(view), index = index))
            }

            moved(A, layout.views.size).tabs() shouldBe listOf(listOf(B, C, A))
            moved(A, 2).tabs() shouldBe listOf(listOf(B, A, C))
            moved(C, 0).tabs() shouldBe listOf(listOf(C, A, B))
            moved(C, 0).actives() shouldBe listOf(C)
        }

        test("splits a group on every side") {
            DockSide.entries.forEach { side ->
                val layout = tabs(A, B)
                val split = layout.move(view = B, target = DockTarget.Beside(group = layout.idOf(A), side = side))
                val order = listOf(listOf(B), listOf(A)).takeIf { side.isBefore } ?: listOf(listOf(A), listOf(B))

                split.split().orientation shouldBe side.orientation
                split.tabs() shouldBe order
            }
        }

        test("leaves a group alone that would be split by its only tab") {
            val layout = tabs(A)
            val group = layout.idOf(A)

            layout.move(view = A, target = DockTarget.Beside(group = group, side = DockSide.End)) shouldBe layout
            layout.move(view = A, target = DockTarget.Tab(group = group, index = 0)) shouldBe layout
        }

        test("puts a view along a whole side of the area") {
            val layout = tabs(A).beside(B)
            val below = layout.move(view = C, target = DockTarget.Rim(DockSide.Bottom))
            val after = layout.move(view = C, target = DockTarget.Rim(DockSide.End))

            below.split().orientation shouldBe Orientation.Vertical
            below.split().parts.last() shouldBe below.groupOf(C)
            after.split().parts.size shouldBe after.views.size
        }
    }

    context("the stripes of a layout") {
        val settled = tabs(A).settle(view = LOG, edge = DockEdge.Bottom)
        val layout = settled.settle(view = TOOL, edge = DockEdge.End, isOpen = true)

        test("hold the views that have a home, open or not") {
            layout.viewsOf(DockEdge.Bottom) shouldBe listOf(LOG)
            layout.isOpen(LOG) shouldBe false
            layout.isOpen(TOOL) shouldBe true
            layout.shown shouldBe setOf(A, TOOL)
        }

        test("open one panel at an edge unless another one is wanted beside it") {
            val other = layout.settle(view = B, edge = DockEdge.End)
            val more = other.toggle(B)

            more.shown shouldBe setOf(A, B)
            more.toggle(view = TOOL, isBeside = true).shown shouldBe setOf(A, B, TOOL)
            more.toggle(B).shown shouldBe setOf(A)
        }

        test("take a tool window back when it is closed elsewhere") {
            val free = layout.ruled(FREE)
            val tabbed = free.move(view = TOOL, target = DockTarget.Tab())
            val detached = layout.move(view = TOOL, target = DockTarget.Window())

            tabbed.tabs() shouldBe listOf(listOf(A, TOOL))
            tabbed.panelOf(TOOL).shouldBeNull()
            tabbed.close(TOOL) shouldBe free.close(TOOL)
            detached.close(TOOL) shouldBe layout.close(TOOL).open(A)
            layout.close(TOOL).isOpen(TOOL) shouldBe false
        }

        test("give a tool window another home when it moves to another edge, and a tab none") {
            val moved = layout.move(view = TOOL, target = DockTarget.Stripe(edge = DockEdge.Bottom, index = 0))
            val pinned = layout.move(view = A, target = DockTarget.Stripe(DockEdge.End))

            moved.viewsOf(DockEdge.Bottom) shouldBe listOf(TOOL, LOG)
            moved.homes[TOOL] shouldBe DockEdge.Bottom
            moved.isOpen(TOOL) shouldBe true
            pinned.viewsOf(DockEdge.End) shouldBe listOf(TOOL, A)
            pinned.root.shouldBeNull()
            pinned.close(A).homes[A].shouldBeNull()
        }

        test("order the views of a stripe") {
            val more = layout.settle(view = B, edge = DockEdge.End)
            val last = more.move(view = TOOL, target = DockTarget.Stripe(edge = DockEdge.End, index = 2))

            more.viewsOf(DockEdge.End) shouldBe listOf(TOOL, B)
            last.viewsOf(DockEdge.End) shouldBe listOf(B, TOOL)
        }

        test("take an icon away until its tool window is opened or the icon is wanted again") {
            val hidden = layout.showIcon(view = TOOL, isShown = false)

            hidden.isOpen(TOOL) shouldBe false
            hidden.panelOf(TOOL)?.isIconShown shouldBe false
            hidden.viewsOf(DockEdge.End) shouldBe listOf(TOOL)
            hidden.toggle(view = LOG).panelOf(TOOL)?.isIconShown shouldBe false
            hidden.open(TOOL) shouldBe layout
            hidden.showIcon(TOOL) shouldBe layout.close(TOOL)
            hidden.showIcon(view = A, isShown = false) shouldBe hidden
        }

        test("hold a view only at the edges it may lie at") {
            val limited = layout.settle(view = B, edge = DockEdge.End, edges = setOf(DockEdge.End))
            val below = DockTarget.Stripe(DockEdge.Bottom)

            limited.allows(view = B, target = below) shouldBe false
            limited.allows(view = TOOL, target = below) shouldBe true
            limited.move(view = B, target = below) shouldBe limited
            limited.remove(B).limits shouldBe emptyMap()
            limited.settle(view = B, edge = DockEdge.End).allows(view = B, target = below) shouldBe true
        }

        test("move a view that lies where it may not any longer, with the state it has") {
            val only = setOf(DockEdge.Bottom)
            val open = layout.settle(view = TOOL, edge = DockEdge.Bottom, edges = only)
            val hidden = layout.showIcon(view = TOOL, isShown = false)
            val gone = hidden.settle(view = TOOL, edge = DockEdge.Bottom, edges = only)
            val away = layout.move(view = TOOL, target = DockTarget.Window())

            open.viewsOf(DockEdge.Bottom) shouldBe listOf(LOG, TOOL)
            open.isOpen(TOOL) shouldBe true
            gone.viewsOf(DockEdge.Bottom) shouldBe listOf(LOG, TOOL)
            gone.panelOf(TOOL)?.isIconShown shouldBe false
            away.settle(view = TOOL, edge = DockEdge.Bottom, edges = only).homes[TOOL] shouldBe DockEdge.Bottom
            shouldThrow<IllegalArgumentException> { layout.settle(view = TOOL, edge = DockEdge.End, edges = only) }
        }

        test("keep the home and the place a view has when it settles again") {
            val moved = layout.move(view = TOOL, target = DockTarget.Window())
            val gone = moved.remove(TOOL)

            moved.settle(view = TOOL, edge = DockEdge.Bottom) shouldBe moved
            gone.homes.keys shouldBe setOf(LOG)
            gone.views shouldBe listOf(A, LOG)
        }
    }

    context("the windows of a layout") {
        val place = DockPlace(x = -100, y = 20, width = 800, height = 600)
        val detached = tabs(A, B).move(view = B, target = DockTarget.Window(place))
        val window = detached.windows.single()

        test("hold a view that is popped out, and close with their last one") {
            val more = detached.open(C)

            window.place shouldBe place
            detached.windowOf(B) shouldBe window
            detached.windowOf(A).shouldBeNull()
            detached.current shouldBe detached.idOf(B)
            more.tabs() shouldBe listOf(listOf(A, C), listOf(B))
            detached.close(B).windows.shouldBeEmpty()
        }

        test("split like the main area and remember where they lie") {
            val next = DockPlace(x = 1, y = 2, isMaximized = true)
            val free = detached.ruled(FREE)
            val split = free.move(view = C, target = DockTarget.Rim(side = DockSide.Bottom, window = window.id))
            val moved = split.place(window = window.id, place = next)

            moved.windows shouldBe listOf(DockWindow(id = window.id, root = split.windows.single().root, place = next))
        }

        test("come back as tabs, with their splits, and tool windows to their edge") {
            val free = detached.ruled(FREE)
            val split = free.move(view = C, target = DockTarget.Rim(side = DockSide.Bottom, window = window.id))
            val settled = split.settle(view = TOOL, edge = DockEdge.End)
            val tabbed = settled.move(view = TOOL, target = DockTarget.Tab(detached.idOf(B)))
            val back = tabbed.attach(window.id)

            detached.attach(window.id).tabs() shouldBe listOf(listOf(A, B))
            detached.attach(-1) shouldBe detached
            back.windows.shouldBeEmpty()
            back.split().parts.last() shouldBe split.windows.single().root
            back.tabs() shouldBe listOf(listOf(A), listOf(B), listOf(C))
            back.isOpen(TOOL) shouldBe true
        }

        test("come back to the main area although another window was used last") {
            val both = detached.move(view = C, target = DockTarget.Window())
            val back = both.attach(window.id)

            back.tabs() shouldBe listOf(listOf(A, B), listOf(C))
            back.windowOf(B).shouldBeNull()
        }

        test("bring back tool windows alone without a tab") {
            val settled = DockLayout.EMPTY.settle(view = TOOL, edge = DockEdge.End)
            val tool = settled.move(view = TOOL, target = DockTarget.Window())
            val back = tool.attach(tool.windows.single().id)

            back.root.shouldBeNull()
            back.shown shouldBe setOf(TOOL)
        }
    }

    context("a layout made from its parts") {
        test("repairs what does not fit together") {
            val inner = DockSplit(
                orientation = Orientation.Horizontal,
                parts = listOf(DockGroup(listOf(B)), DockGroup(emptyList()), DockGroup(listOf(C))),
                sizes = listOf(Float.NaN, 1f, 1f),
            )
            val layout = DockLayout.of(
                root = DockSplit(
                    orientation = Orientation.Horizontal,
                    parts = listOf(DockGroup(views = listOf(A, A), active = "gone"), inner),
                ),
                panels = listOf(DockPanel(view = B, edge = DockEdge.End), DockPanel(LOG, DockEdge.Bottom)),
                windows = listOf(DockWindow(DockGroup(listOf(A)))),
                edgeSizes = mapOf(DockEdge.End to 400f, DockEdge.Bottom to Float.NaN),
            )

            layout.views shouldBe listOf(A, B, C, LOG)
            layout.split().sizes shouldBe listOf(HALF, HALF / 2, HALF / 2)
            layout.actives() shouldBe listOf(A, B, C)
            layout.windows.shouldBeEmpty()
            layout.edgeSizes shouldBe mapOf(
                DockEdge.Start to HALF / 2,
                DockEdge.End to MOST,
                DockEdge.Bottom to HALF / 2,
            )
        }

        test("shares the space anew") {
            val layout = tabs(A).beside(B)
            val split = layout.split().id
            val resized = layout.resize(split = split, sizes = listOf(HALF, HALF + WHOLE))
            val unusable = resized.resize(split = split, sizes = listOf(1f))

            resized.split().sizes shouldBe listOf(HALF / 2, HALF + HALF / 2)
            unusable.split().sizes shouldBe listOf(HALF, HALF)
            layout.resize(split = -1, sizes = listOf(1f, 2f)) shouldBe layout
            layout.resize(edge = DockEdge.End, size = HALF).edgeSizes[DockEdge.End] shouldBe HALF
        }

        test("counts a target that is gone as the group used last") {
            val layout = tabs(A)
            val tab = layout.move(view = B, target = DockTarget.Tab(GONE))
            val beside = layout.move(view = B, target = DockTarget.Beside(group = GONE, side = DockSide.End))

            tab.tabs() shouldBe listOf(listOf(A, B))
            beside.tabs() shouldBe listOf(listOf(A, B))
            layout.toggle(A) shouldBe layout
            layout.close(B) shouldBe layout
        }
    }
})
