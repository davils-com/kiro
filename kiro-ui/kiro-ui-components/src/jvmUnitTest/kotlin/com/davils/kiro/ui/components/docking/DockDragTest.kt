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
@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.components.docking

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.fixture.DockHost
import com.davils.kiro.ui.components.docking.fixture.body
import com.davils.kiro.ui.components.docking.fixture.boundsOf
import com.davils.kiro.ui.components.docking.fixture.drag
import com.davils.kiro.ui.components.docking.fixture.drop
import com.davils.kiro.ui.components.docking.fixture.icon
import com.davils.kiro.ui.components.docking.fixture.lift
import com.davils.kiro.ui.components.docking.fixture.tab
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.fixture.FREE
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ALPHA: String = "Alpha"
private const val BETA: String = "Beta"
private const val GAMMA: String = "Gamma"
private const val TOOL: String = "Tool"
private const val NEAR: Float = 60f
private const val CLOSE: Float = 4f
private const val OUTSIDE: Float = 60f
private const val HEADER: Float = 200f
private const val WINDOW: Float = 300f

private val tabs: DockLayout = DockLayout.EMPTY.open(ALPHA).open(BETA)
private val split: DockLayout = tabs.open(view = GAMMA, isBeside = true)
private val tools: DockLayout = tabs.settle(view = TOOL, edge = DockEdge.End)

private fun DockLayout.columns(): List<List<String>> = groups.map { group -> group.views }

private fun dragging(
    initial: DockLayout,
    isDetachable: Boolean = true,
    steps: ComposeUiTest.(DockHost) -> Unit,
): DockLayout {
    val host = DockHost(initial = initial, isDetachable = isDetachable)
    runComposeUiTest {
        setContent { Themed(reducedMotion) { host.Main() } }
        waitForIdle()
        steps(host)
        waitForIdle()
    }
    return host.layout
}

private fun ComposeUiTest.area(): Rect = boundsOf(onNode(isRoot()))

class DockDragTest : FunSpec({
    context("a dragged tab") {
        test("moves among the tabs of its group") {
            val layout = dragging(tabs) {
                drag(node = tab(BETA), to = boundsOf(tab(ALPHA)).centerLeft + Offset(x = CLOSE, y = 0f))
            }

            layout.columns() shouldBe listOf(listOf(BETA, ALPHA))
        }

        test("moves into another group") {
            val layout = dragging(split) { drag(node = tab(ALPHA), to = boundsOf(tab(GAMMA)).center) }

            layout.columns().map { views -> views.toSet() } shouldBe listOf(setOf(BETA), setOf(ALPHA, GAMMA))
        }

        test("splits a group at the side it is dropped on") {
            val beside = dragging(tabs) {
                drag(node = tab(ALPHA), to = area().centerRight - Offset(x = NEAR, y = 0f))
            }
            val below = dragging(tabs) {
                drag(node = tab(ALPHA), to = area().bottomCenter - Offset(x = 0f, y = NEAR))
            }

            beside.columns() shouldBe listOf(listOf(BETA), listOf(ALPHA))
            beside.root.shouldBeInstanceOf<DockSplit>().orientation shouldBe Orientation.Horizontal
            below.columns() shouldBe listOf(listOf(BETA), listOf(ALPHA))
            below.root.shouldBeInstanceOf<DockSplit>().orientation shouldBe Orientation.Vertical
        }

        test("takes a whole side at the edge of the area") {
            val stacked = tabs.settle(view = TOOL, edge = DockEdge.End).open(view = GAMMA, isBeside = true)
            val layout = dragging(stacked) {
                drag(node = tab(ALPHA), to = Offset(x = area().center.x, y = boundsOf(tab(ALPHA)).top + 1f))
            }

            layout.root.shouldBeInstanceOf<DockSplit>().orientation shouldBe Orientation.Vertical
            layout.columns() shouldBe listOf(listOf(ALPHA), listOf(BETA), listOf(GAMMA))
        }

        test("becomes a tool window on a stripe, also where none is shown yet") {
            val shown = dragging(tools) {
                drag(node = tab(ALPHA), to = area().centerRight - Offset(x = CLOSE, y = 0f))
            }
            val hidden = dragging(tabs) {
                drag(node = tab(ALPHA), to = area().bottomCenter - Offset(x = 0f, y = CLOSE))
            }

            shown.panels.map { panel -> panel.view } shouldBe listOf(TOOL, ALPHA)
            hidden.panels.map { panel -> panel.edge } shouldBe listOf(DockEdge.Bottom)
        }

        test("becomes a window where it is dropped outside") {
            val layout = dragging(tabs) { drag(node = tab(ALPHA), to = Offset(x = OUTSIDE, y = -OUTSIDE)) }

            val place = DockPlace(x = OUTSIDE.toInt(), y = -OUTSIDE.toInt())
            layout.windows.map { window -> window.place } shouldBe listOf(place)
        }

        test("stays where windows are not offered") {
            dragging(initial = tabs, isDetachable = false) {
                drag(node = tab(ALPHA), to = Offset(x = OUTSIDE, y = -OUTSIDE))
            } shouldBe tabs
        }

        test("stays when it is given up with Escape") {
            val layout = dragging(tabs) { host ->
                lift(node = tab(ALPHA), to = area().centerRight - Offset(x = NEAR, y = 0f))
                host.state?.dragged shouldBe ALPHA
                onNode(isRoot()).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                host.state?.dragged.shouldBeNull()
                drop()
            }

            layout shouldBe tabs
        }

        test("stays under another button of the mouse") {
            val layout = dragging(tabs) {
                val start = boundsOf(tab(ALPHA)).center
                onNode(isRoot()).performMouseInput {
                    moveTo(start)
                    press(MouseButton.Tertiary)
                    moveTo(center)
                }
                waitForIdle()
            }

            layout.columns() shouldBe listOf(listOf(BETA))
        }
    }

    context("a dragged tool window") {
        test("stays where it is over the tabs and in the middle") {
            val places = listOf<ComposeUiTest.() -> Offset>(
                { boundsOf(tab(BETA)).center },
                { boundsOf(body(BETA)).center },
            )

            val limited = tools.settle(view = TOOL, edge = DockEdge.End, edges = setOf(DockEdge.End))
            places.forEach { place -> dragging(limited) { drag(node = icon(TOOL), to = place()) } shouldBe limited }
        }

        test("goes to the stripe of another edge") {
            val layout = dragging(tools) {
                drag(node = icon(TOOL), to = area().bottomCenter - Offset(x = 0f, y = CLOSE))
            }

            layout.panels.map { panel -> panel.edge } shouldBe listOf(DockEdge.Bottom)
        }

        test("opens where its place appears, far from the stripe, and only at an edge it may lie at") {
            val below: ComposeUiTest.() -> Offset = { area().bottomCenter - Offset(x = 0f, y = OUTSIDE) }
            val layout = dragging(tools) { drag(node = icon(TOOL), to = below()) }
            val beside = dragging(tools) {
                val strip = Offset(x = HEADER / 2, y = 0f)
                drag(node = icon(TOOL), to = area().centerRight - strip)
            }
            val limited = tools.settle(view = TOOL, edge = DockEdge.End, edges = setOf(DockEdge.End))

            layout.panels.map { panel -> panel.edge to panel.isOpen } shouldBe listOf(DockEdge.Bottom to true)
            beside.panels.map { panel -> panel.edge to panel.isOpen } shouldBe listOf(DockEdge.End to true)
            dragging(limited) { drag(node = icon(TOOL), to = below()) } shouldBe limited
        }

        test("becomes a tab from its icon and from its title where the rules allow it") {
            val icon = dragging(tools.ruled(FREE)) {
                drag(node = icon(TOOL), to = boundsOf(tab(BETA)).centerRight - Offset(x = CLOSE, y = 0f))
            }
            val title = dragging(tools.toggle(TOOL).ruled(FREE)) {
                val header = Offset(x = area().right - HEADER, y = CLOSE * CLOSE)
                onNode(isRoot()).performMouseInput {
                    moveTo(header)
                    press()
                    moveBy(Offset(x = -NEAR, y = 0f))
                    moveTo(boundsOf(tab(BETA)).centerRight - Offset(x = CLOSE, y = 0f))
                    release()
                }
            }

            icon.columns() shouldBe listOf(listOf(ALPHA, BETA, TOOL))
            icon.panels.shouldBeEmpty()
            title.columns() shouldBe listOf(listOf(ALPHA, BETA, TOOL))
        }

        test("goes back to its stripe from a window") {
            val away = tools.ruled(FREE).move(view = TOOL, target = DockTarget.Window())
            val layout = dragging(away) {
                val main = boundsOf(body(BETA))
                drag(node = tab(TOOL), to = Offset(x = area().right - WINDOW - CLOSE, y = main.center.y + OUTSIDE))
            }

            layout.windows.shouldBeEmpty()
            layout.panels.map { panel -> panel.view } shouldBe listOf(TOOL)
        }
    }

    test("a window of its own takes no other view, so one that is dropped there gets another window") {
        val layout = dragging(tabs.move(view = BETA, target = DockTarget.Window()).open(GAMMA)) {
            drag(node = tab(ALPHA), to = boundsOf(body(BETA)).center)
        }

        layout.columns() shouldBe listOf(listOf(GAMMA), listOf(BETA), listOf(ALPHA))
    }

    test("mirrors the sides from right to left") {
        val host = DockHost(tabs)
        runComposeUiTest {
            setContent { RightToLeft { host.Main() } }
            waitForIdle()
            drag(node = tab(ALPHA), to = area().centerLeft + Offset(x = NEAR, y = 0f))
        }

        host.layout.columns() shouldBe listOf(listOf(BETA), listOf(ALPHA))
    }
})
