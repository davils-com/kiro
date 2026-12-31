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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.docking.fixture.MotionHost
import com.davils.kiro.ui.components.docking.fixture.boundsOf
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.style.DockAreaStyle
import com.davils.kiro.ui.components.docking.style.DockAreaStyles
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeBetween
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val ALPHA: String = "Alpha"
private const val TOOL: String = "Tool"
private const val LOG: String = "Log"
private const val DURATION: Int = 1000
private const val HALFWAY: Long = 500
private const val AFTER: Long = 1100
private const val NEAR: Float = 40f
private const val EXACT: Float = 1f

private val tabs: DockLayout = DockLayout.EMPTY.open(ALPHA)
private val closed: DockLayout = tabs
    .settle(view = TOOL, edge = DockEdge.End)
    .settle(view = LOG, edge = DockEdge.End)
private val open: DockLayout = closed.toggle(view = TOOL, isOpen = true)

private val normal: DockAreaStyle = DockAreaStyles.Default.resolve(Theme.light())
private val slow: DockAreaStyle = normal.copy(
    panels = normal.panels.copy(openAnimation = tween(durationMillis = DURATION, easing = LinearEasing)),
)

private fun ComposeUiTest.showMoving(initial: DockLayout, style: DockAreaStyle = slow): MotionHost {
    val host = MotionHost(initial)
    setContent {
        Themed(reducedMotion) {
            Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                DockArea(
                    layout = host.layout,
                    state = rememberDockState(onChange = { change -> host.layout = change(host.layout) }),
                    style = style,
                ) { view -> DockItem(title = view) { Box(modifier = Modifier.testTag(view).fillMaxSize()) } }
            }
        }
    }
    waitForIdle()
    mainClock.autoAdvance = false
    return host
}

private fun ComposeUiTest.change(host: MotionHost, millis: Long, change: (DockLayout) -> DockLayout) {
    host.layout = change(host.layout)
    mainClock.advanceTimeBy(millis)
}

private fun ComposeUiTest.visible(name: String): Rect = boundsOf(onNodeWithTag(name))

private fun ComposeUiTest.whole(name: String): DpRect = onNodeWithTag(name).getUnclippedBoundsInRoot()

class DockMotionTest : FunSpec({
    context("a tool window") {
        test("slides in from its edge in its full size, while the tabs give way") {
            runComposeUiTest {
                val host = showMoving(closed)
                val free = visible(ALPHA).width
                change(host = host, millis = HALFWAY) { layout -> layout.toggle(view = TOOL, isOpen = true) }
                val halfway = visible(TOOL)
                val size = whole(TOOL).width.value
                halfway.width.shouldBeBetween(a = size / 2, b = size / 2, tolerance = NEAR)
                visible(ALPHA).width shouldBeLessThan free
                mainClock.advanceTimeBy(AFTER)
                visible(TOOL).width.shouldBeBetween(a = size, b = size, tolerance = EXACT)
                visible(TOOL).left shouldBeLessThan halfway.left
            }
        }

        test("slides out again and is gone only then") {
            runComposeUiTest {
                val host = showMoving(open)
                val size = visible(TOOL).width
                change(host = host, millis = HALFWAY) { layout -> layout.toggle(view = TOOL, isOpen = false) }
                visible(TOOL).width.shouldBeBetween(a = size / 2, b = size / 2, tolerance = NEAR)
                whole(TOOL).width.value.shouldBeBetween(a = size, b = size, tolerance = EXACT)
                mainClock.advanceTimeBy(AFTER)
                onNodeWithTag(TOOL).assertDoesNotExist()
            }
        }

        test("turns back from where it is when it is opened while it leaves") {
            runComposeUiTest {
                val host = showMoving(open)
                val size = visible(TOOL).width
                change(host = host, millis = HALFWAY) { layout -> layout.toggle(view = TOOL, isOpen = false) }
                change(host = host, millis = HALFWAY / 2) { layout -> layout.toggle(view = TOOL, isOpen = true) }
                visible(TOOL).width shouldBeGreaterThan size / 2
                mainClock.advanceTimeBy(AFTER)
                visible(TOOL).width.shouldBeBetween(a = size, b = size, tolerance = EXACT)
            }
        }

        test("takes the place of another one at once") {
            runComposeUiTest {
                val host = showMoving(open)
                val place = visible(TOOL)
                change(host = host, millis = HALFWAY / 5) { layout -> layout.toggle(view = LOG, isOpen = true) }
                onNodeWithTag(TOOL).assertDoesNotExist()
                visible(LOG) shouldBe place
            }
        }

        test("slides beside another one that stays") {
            runComposeUiTest {
                val host = showMoving(open)
                val alone = visible(TOOL).height
                change(host = host, millis = HALFWAY) { layout ->
                    layout.toggle(view = LOG, isOpen = true, isBeside = true)
                }
                val half = whole(LOG).run { bottom - top }.value
                visible(LOG).height.shouldBeBetween(a = half / 2, b = half / 2, tolerance = NEAR)
                visible(TOOL).height shouldBeLessThan alone
                change(host = host, millis = AFTER) { layout -> layout.toggle(view = LOG, isOpen = false) }
                onNodeWithTag(LOG).assertDoesNotExist()
                visible(TOOL).height shouldBe alone
            }
        }

        test("leaves its edge at once when it goes to another place") {
            runComposeUiTest {
                val host = showMoving(open.ruled(DockRules(isToolTabbed = true)))
                change(host = host, millis = HALFWAY / 5) { layout ->
                    layout.move(view = TOOL, target = DockTarget.Tab())
                }
                visible(TOOL).width shouldBeGreaterThan visible(TOOL).height
                whole(TOOL).left.value shouldBe 0f
            }
        }

        test("stands still when the motion of the theme is reduced") {
            runComposeUiTest {
                val host = showMoving(initial = closed, style = DockAreaStyles.Default.resolve(reducedMotion))
                change(host = host, millis = HALFWAY / 10) { layout -> layout.toggle(view = TOOL, isOpen = true) }
                val size = whole(TOOL).width.value
                visible(TOOL).width shouldBe size
                change(host = host, millis = HALFWAY / 10) { layout -> layout.toggle(view = TOOL, isOpen = false) }
                onNodeWithTag(TOOL).assertDoesNotExist()
            }
        }
    }
})
