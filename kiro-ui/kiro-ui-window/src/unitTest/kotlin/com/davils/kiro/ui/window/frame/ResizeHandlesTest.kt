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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.frame

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseInjectionScope
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.ChromeWindowStyle
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kiro.ui.window.fixture.ScrolledPane
import com.davils.kiro.ui.window.fixture.Themed
import com.davils.kiro.ui.window.testing.DetachedWindowScope
import com.davils.kiro.ui.window.testing.WindowFrameMock
import com.davils.kiro.ui.window.titlebar.titleBarStyle
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val STEPS: Int = 4

private const val CORNER_PLACES: Int = 3

private const val ALONG: Float = 100f

private const val OUTERMOST: Float = 1.5f

private const val ON_BAR: Float = 5f

private const val BESIDE_BAR: Float = 11f

private val small: DpSize = DpSize(width = 10.dp, height = 10.dp)

private val down: Offset = Offset(x = 0f, y = 80f)

private val sideways: Offset = Offset(x = 80f, y = 0f)

private fun placeOf(isFirst: Boolean, isLast: Boolean, length: Int): Float {
    val rest = (length - OUTERMOST).takeIf { isLast } ?: ALONG
    return OUTERMOST.takeIf { isFirst } ?: rest
}

@OptIn(ExperimentalTestApi::class)
private fun framed(
    pane: ScrolledPane,
    api: WindowFrameMock,
    direction: LayoutDirection = LayoutDirection.Ltr,
    edit: (ChromeWindowStyle) -> ChromeWindowStyle = { style -> style },
    block: ComposeUiTest.() -> Unit,
) {
    runComposeUiTest {
        setContent {
            Themed {
                val setup = ChromeSetup(
                    state = ChromeWindowState(WindowState()),
                    strategy = FrameStrategy.Emulated,
                    style = edit(chromeWindowStyle(DesktopPlatform.Linux)),
                    titleBarStyle = titleBarStyle(DesktopPlatform.Linux),
                    theme = Theme.light(),
                    isFocusReleased = true,
                )
                with(DetachedWindowScope) {
                    ChromeContent(api = api, setup = setup, onCloseRequest = {}, titleBar = {}) {
                        CompositionLocalProvider(LocalLayoutDirection provides direction) {
                            ScrollArea(
                                modifier = Modifier.fillMaxSize(),
                                direction = pane.direction,
                                verticalState = pane.vertical,
                                horizontalState = pane.horizontal,
                            ) { Box(Modifier.size(pane.size)) }
                        }
                    }
                }
            }
        }
        waitForIdle()
        block()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.drag(by: Offset, from: MouseInjectionScope.() -> Offset) {
    onRoot().performMouseInput {
        moveTo(from())
        press()
        repeat(STEPS) { moveBy(by / STEPS.toFloat()) }
        release()
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class ResizeHandlesTest : FunSpec({
    context("a scrollbar at the edge of the window") {
        test("scrolls by a drag at the right edge and leaves the outermost part to the window") {
            val pane = ScrolledPane()
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = pane, api = api) {
                drag(down) { Offset(x = width - OUTERMOST, y = ALONG) }
                pane.vertical.value shouldBe 0
                api.systemResizes shouldContainExactly listOf(ResizeEdge.East)

                drag(down) { Offset(x = width - ON_BAR, y = ALONG) }
                pane.vertical.value shouldBeGreaterThan 0
                api.systemResizes shouldContainExactly listOf(ResizeEdge.East)
            }
        }

        test("scrolls by a drag at the left edge where the layout runs from right to left") {
            val pane = ScrolledPane()
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = pane, api = api, direction = LayoutDirection.Rtl) {
                drag(down) { Offset(x = OUTERMOST, y = ALONG) }
                pane.vertical.value shouldBe 0
                drag(down) { Offset(x = ON_BAR, y = ALONG) }
                pane.vertical.value shouldBeGreaterThan 0
            }

            api.systemResizes shouldContainExactly listOf(ResizeEdge.West)
        }

        test("scrolls by a drag at the lower edge") {
            val pane = ScrolledPane(ScrollDirection.Horizontal)
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = pane, api = api) {
                drag(sideways) { Offset(x = ALONG, y = height - OUTERMOST) }
                pane.horizontal.value shouldBe 0
                drag(sideways) { Offset(x = ALONG, y = height - ON_BAR) }
                pane.horizontal.value shouldBeGreaterThan 0
            }

            api.systemResizes shouldContainExactly listOf(ResizeEdge.South)
        }

        test("reaches into a corner that still resizes at its outermost part and beside the scrollbar") {
            val pane = ScrolledPane()
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = pane, api = api) {
                runOnIdle { pane.vertical.dispatchRawDelta(pane.vertical.maxValue.toFloat()) }
                drag(-down) { Offset(x = width - OUTERMOST, y = height - ON_BAR) }
                drag(-down) { Offset(x = width - ON_BAR, y = height - OUTERMOST) }
                drag(-down) { Offset(x = width - BESIDE_BAR, y = height - ON_BAR) }
                pane.vertical.value shouldBe pane.vertical.maxValue
                drag(-down) { Offset(x = width - ON_BAR, y = height - ON_BAR) }
                pane.vertical.value shouldBeLessThan pane.vertical.maxValue
            }

            api.systemResizes shouldContainExactly List(CORNER_PLACES) { ResizeEdge.SouthEast }
        }

        test("leaves the outermost part of every edge and corner to the window") {
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = ScrolledPane(ScrollDirection.Both), api = api) {
                ResizeEdge.entries.forEach { edge ->
                    drag(down + sideways) {
                        Offset(
                            x = placeOf(isFirst = edge.isLeft, isLast = edge.isRight, length = width),
                            y = placeOf(isFirst = edge.isTop, isLast = edge.isBottom, length = height),
                        )
                    }
                }
            }

            api.systemResizes shouldContainExactly ResizeEdge.entries
        }

        test("leaves the whole edge to the window as soon as it is gone") {
            val pane = ScrolledPane()
            val api = WindowFrameMock(isSystemResizing = true)

            framed(pane = pane, api = api) {
                drag(down) { Offset(x = width - ON_BAR, y = ALONG) }
                api.systemResizes.shouldBeEmpty()
                pane.size = small
                waitForIdle()
                drag(sideways) { Offset(x = width - ON_BAR, y = ALONG) }
                api.systemResizes shouldContainExactly listOf(ResizeEdge.East)
            }
        }

        test("gives way where the style keeps the whole edge for the window") {
            val pane = ScrolledPane()
            val api = WindowFrameMock(isSystemResizing = true)

            framed(
                pane = pane,
                api = api,
                edit = { style -> style.copy(minimumResizeThickness = style.resizeThickness) },
            ) { drag(down) { Offset(x = width - ON_BAR, y = ALONG) } }

            pane.vertical.value shouldBe 0
            api.systemResizes shouldContainExactly listOf(ResizeEdge.East)
        }
    }
})
