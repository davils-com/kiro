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
package com.davils.kiro.ui.components.docking.drag

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val LEFT: Int = 1
private const val RIGHT: Int = 2
private const val RIM: Float = 8f
private const val STRIP: Float = 24f
private const val BAR: Float = 40f
private const val TAB: Float = 100f
private const val MIDDLE: Float = 600f
private const val SLIM: Float = 10f
private const val HALF: Float = 50f
private const val SECOND: Int = 3
private const val TOOL: String = "tool"
private const val LOG: String = "log"

private val main: Rect = Rect(left = 0f, top = 0f, right = 800f, bottom = 600f)

private fun rowOf(bounds: Rect, vararg items: Rect): DropRow =
    DropRow(bounds = bounds, items = items.toList(), isVertical = false)

private fun groupOf(id: Int, left: Float, right: Float): DropGroup {
    val first = Rect(left = left, top = 0f, right = left + TAB, bottom = BAR)
    val second = first.translate(translateX = TAB, translateY = 0f)
    return DropGroup(
        id = id,
        tabs = rowOf(Rect(left = left, top = 0f, right = right, bottom = BAR), first, second),
        body = Rect(left = left, top = BAR, right = right, bottom = main.bottom),
    )
}

private val groups: List<DropGroup> = listOf(
    groupOf(id = LEFT, left = 0f, right = 400f),
    groupOf(id = RIGHT, left = 400f, right = 800f),
)

private val hidden: DropStripe = DropStripe(
    edge = DockEdge.End,
    row = DropRow(bounds = main.copy(left = main.right - STRIP), items = emptyList(), isVertical = true),
    isShown = false,
)

private val shown: DropStripe = DropStripe(
    edge = DockEdge.Bottom,
    row = rowOf(
        Rect(left = 0f, top = 600f, right = 800f, bottom = 640f),
        Rect(left = 0f, top = 600f, right = 40f, bottom = 640f),
    ),
    isShown = true,
)

private fun zonesOf(
    groups: List<DropGroup>,
    stripes: List<DropStripe> = emptyList(),
    panels: List<DropPanel> = emptyList(),
    regions: List<DropRegion> = emptyList(),
    isReversed: Boolean = false,
): DropZones = DropZones(
    main = main.takeIf { regions.isEmpty() } ?: Rect.Zero,
    stripes = stripes,
    groups = groups,
    panels = panels,
    regions = regions,
    sides = DropSides(isReversed),
    rim = RIM,
    window = null,
)

private fun DropZones.targetAt(x: Float, y: Float): DockTarget? = spotAt(Offset(x = x, y = y))?.target

class DropZonesTest : FunSpec({
    val zones = zonesOf(groups = groups, stripes = listOf(hidden, shown))

    test("offer a place between the tabs, with a line where the tab goes") {
        zones.targetAt(x = 10f, y = 20f) shouldBe DockTarget.Tab(group = LEFT, index = 0)
        zones.targetAt(x = 90f, y = 20f) shouldBe DockTarget.Tab(group = LEFT, index = 1)
        zones.targetAt(x = 390f, y = 20f) shouldBe DockTarget.Tab(group = LEFT, index = 2)
        zones.spotAt(Offset(x = 90f, y = 20f))?.line shouldBe Rect(left = 100f, top = 0f, right = 100f, bottom = BAR)
        zones.spotAt(Offset(x = 390f, y = 20f))?.line shouldBe Rect(left = 200f, top = 0f, right = 200f, bottom = BAR)
    }

    test("offer the tabs before a stripe that is not shown, and the stripe elsewhere") {
        zones.targetAt(x = 795f, y = 20f) shouldBe DockTarget.Tab(group = RIGHT, index = 2)
        zones.targetAt(x = 780f, y = 300f) shouldBe DockTarget.Stripe(edge = DockEdge.End, index = 0)
    }

    test("offer the four sides of a group and its middle") {
        zones.targetAt(x = 450f, y = 300f) shouldBe DockTarget.Beside(group = RIGHT, side = DockSide.Start)
        zones.targetAt(x = 350f, y = 300f) shouldBe DockTarget.Beside(group = LEFT, side = DockSide.End)
        zones.targetAt(x = 200f, y = 80f) shouldBe DockTarget.Beside(group = LEFT, side = DockSide.Top)
        zones.targetAt(x = 200f, y = 580f) shouldBe DockTarget.Beside(group = LEFT, side = DockSide.Bottom)
        zones.targetAt(x = 200f, y = 300f) shouldBe DockTarget.Tab(group = LEFT)
        zones.spotAt(Offset(x = 450f, y = 300f))?.bounds shouldBe
            Rect(left = 400f, top = BAR, right = 600f, bottom = 600f)
    }

    test("offer the whole side of the area at its rim") {
        zones.targetAt(x = 4f, y = 300f) shouldBe DockTarget.Rim(DockSide.Start)
        zones.targetAt(x = 200f, y = 4f) shouldBe DockTarget.Rim(DockSide.Top)
        zones.targetAt(x = 200f, y = 596f) shouldBe DockTarget.Rim(DockSide.Bottom)
        zones.spotAt(Offset(x = 200f, y = 4f))?.run { bounds.width } shouldBe main.width
    }

    test("mirror the sides from right to left") {
        val mirrored = zonesOf(groups = groups, isReversed = true)

        mirrored.targetAt(x = 4f, y = 300f) shouldBe DockTarget.Rim(DockSide.End)
        mirrored.targetAt(x = 450f, y = 300f) shouldBe DockTarget.Beside(group = RIGHT, side = DockSide.End)
        mirrored.spotAt(Offset(x = 450f, y = 300f))?.run { bounds.right } shouldBe MIDDLE
    }

    test("offer the places of a stripe and of an open tool window") {
        val panel = DropPanel(
            edge = DockEdge.End,
            index = 1,
            bounds = Rect(left = 800f, top = 0f, right = 1000f, bottom = 600f),
        )
        val open = zonesOf(groups = groups, stripes = listOf(shown), panels = listOf(panel))

        zones.targetAt(x = 10f, y = 620f) shouldBe DockTarget.Stripe(edge = DockEdge.Bottom, index = 0)
        zones.targetAt(x = 500f, y = 620f) shouldBe DockTarget.Stripe(edge = DockEdge.Bottom, index = 1)
        open.targetAt(x = 900f, y = 300f) shouldBe DockTarget.Stripe(edge = DockEdge.End, index = 1)
    }

    test("offer a tool window the room it would open in, the nearer one where two meet") {
        val layout = DockLayout.EMPTY.settle(view = TOOL, edge = DockEdge.End)
        val edges = listOf(DockEdge.End, DockEdge.Bottom)
        val regions = DropRegions(center = main, sides = DropSides(isReversed = false))
        val offered = regions.of(layout = layout, view = TOOL, edges = edges)
        val tool = zonesOf(groups = emptyList(), regions = offered)

        tool.targetAt(x = 700f, y = 300f) shouldBe DockTarget.Stripe(edge = DockEdge.End, index = 0)
        tool.targetAt(x = 300f, y = 500f) shouldBe DockTarget.Stripe(DockEdge.Bottom)
        tool.targetAt(x = 790f, y = 500f) shouldBe DockTarget.Stripe(edge = DockEdge.End, index = 0)
        tool.targetAt(x = 700f, y = 590f) shouldBe DockTarget.Stripe(DockEdge.Bottom)
        tool.targetAt(x = 300f, y = 200f).shouldBeNull()
        tool.spotAt(Offset(x = 700f, y = 300f))?.bounds shouldBe main.copy(left = MIDDLE)
        tool.spotAt(Offset(x = 700f, y = 300f))?.isOpened shouldBe true
    }

    test("offer the room beside a tool window that is open below, and a slim one within reach") {
        val open = DockLayout.EMPTY.settle(view = LOG, edge = DockEdge.Bottom, isOpen = true)
        val layout = open.resize(edge = DockEdge.Start, size = SLIM).resize(edge = DockEdge.Bottom, size = HALF)
        val regions = DropRegions(center = main, sides = DropSides(isReversed = false))
        val offered = regions.of(layout = layout, view = TOOL, edges = listOf(DockEdge.Start))
        val slim = zonesOf(groups = emptyList(), regions = offered)
        val spot = slim.spotAt(Offset(x = 100f, y = 100f))
        val alone = regions.of(layout = layout, view = LOG, edges = listOf(DockEdge.Start)).single()

        spot?.bounds shouldBe Rect(left = 0f, top = 0f, right = 80f, bottom = 300f)
        slim.targetAt(x = 100f, y = 400f).shouldBeNull()
        alone.bounds.height shouldBe main.height
    }

    test("name the place among all tool windows of a stripe, also those without an icon") {
        val gaps = DropStripe(edge = DockEdge.Bottom, row = shown.row, isShown = true, places = listOf(1, SECOND))
        val some = zonesOf(groups = groups, stripes = listOf(gaps))

        some.targetAt(x = 10f, y = 620f) shouldBe DockTarget.Stripe(edge = DockEdge.Bottom, index = 1)
        some.targetAt(x = 500f, y = 620f) shouldBe DockTarget.Stripe(edge = DockEdge.Bottom, index = SECOND)
    }

    test("offer the whole area while nothing is open, and nothing outside of it") {
        val empty = zonesOf(emptyList())

        empty.targetAt(x = 4f, y = 4f) shouldBe DockTarget.Tab()
        empty.targetAt(x = 900f, y = 4f).shouldBeNull()
        zones.targetAt(x = 900f, y = 700f).shouldBeNull()
    }
})
