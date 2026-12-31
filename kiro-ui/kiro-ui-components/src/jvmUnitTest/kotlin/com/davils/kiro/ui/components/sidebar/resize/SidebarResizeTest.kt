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

package com.davils.kiro.ui.components.sidebar.resize

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.sidebar.SidebarStyle
import com.davils.kiro.ui.components.sidebar.SidebarStyles
import com.davils.kiro.ui.components.sidebar.resize.fixture.SidebarCase
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeBetween
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val EDGE: String = "Resize the sidebar"
private const val FAR: Float = 400f
private const val WANTED: Float = 300f
private const val NEAR: Float = 1f
private const val LOW: Int = 280

private val normal: SidebarStyle = SidebarStyles.Default.resolve(reducedMotion)

private fun resizing(state: SidebarState, case: SidebarCase = SidebarCase(), steps: ComposeUiTest.() -> Unit) {
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                CompositionLocalProvider(LocalLayoutDirection provides case.direction) {
                    Box(modifier = Modifier.size(width = 900.dp, height = 300.dp)) {
                        SidebarProvider(state = state) {
                            if (case.side == Side.End) SidebarInset { Text("Page") }
                            Sidebar(
                                modifier = Modifier.testTag(TAG),
                                side = case.side,
                                collapsible = case.collapsible,
                                isResizable = true,
                            ) { Text("Menu") }
                            if (case.side == Side.Start) SidebarInset { Text("Page") }
                        }
                    }
                }
            }
        }
        waitForIdle()
        steps()
    }
}

private fun ComposeUiTest.pull(distance: Float) {
    onNodeWithContentDescription(EDGE).performMouseInput {
        moveTo(center)
        press()
        moveBy(Offset(x = distance / 2, y = 0f))
        moveBy(Offset(x = distance / 2, y = 0f))
        release()
    }
    waitForIdle()
}

private fun ComposeUiTest.press(key: Key) {
    onNodeWithContentDescription(EDGE).requestFocus()
    onNodeWithContentDescription(EDGE).performKeyInput { pressKey(key) }
    waitForIdle()
}

private fun ComposeUiTest.isWide(width: Dp) {
    val found = onNodeWithTag(TAG).getUnclippedBoundsInRoot().width.value
    found.shouldBeBetween(a = width.value, b = width.value, tolerance = NEAR)
}

class SidebarResizeTest : FunSpec({
    context("the edge of a sidebar") {
        test("changes the width within the limits of the style") {
            val state = SidebarState()

            resizing(state) {
                pull(distance = 40f)
                isWide(normal.width + 40.dp)
                state.isDragged shouldBe false
                pull(distance = FAR)
                isWide(normal.maxWidth)
                pull(distance = (normal.minWidth - normal.maxWidth).value - 20f)
                isWide(normal.minWidth)
                state.isOpen shouldBe true
            }
        }

        test("collapses the sidebar far below the least width, which keeps the width it had, and opens it again") {
            val state = SidebarState(initialWidth = WANTED.dp)

            resizing(state) {
                isWide(WANTED.dp)
                pull(distance = -FAR)
                state.isOpen shouldBe false
                state.width shouldBe WANTED.dp
                isWide(normal.iconWidth)
                pull(distance = 200f)
                state.isOpen shouldBe true
                isWide(normal.iconWidth + 200.dp)
            }
        }

        test("returns to the width of the style with a double click") {
            val state = SidebarState(initialWidth = WANTED.dp)

            resizing(state) {
                onNodeWithContentDescription(EDGE).performMouseInput { doubleClick(center) }
                waitForIdle()
                state.width.shouldBeNull()
                isWide(normal.width)
            }
        }

        test("follows the arrow keys and collapses and opens with Enter") {
            val state = SidebarState()
            val step = (normal.maxWidth - normal.minWidth) * (normal.handle.keyboardStep / 100f)

            resizing(state) {
                press(Key.DirectionRight)
                isWide(normal.width + step)
                press(Key.DirectionLeft)
                isWide(normal.width)
                press(Key.Enter)
                state.isOpen shouldBe false
                press(Key.DirectionLeft)
                state.isOpen shouldBe false
                press(Key.DirectionRight)
                state.isOpen shouldBe true
                isWide(normal.width)
            }
        }

        test("tells assistive technologies how wide the sidebar is and lets them change it") {
            val state = SidebarState()

            resizing(state) {
                onNodeWithContentDescription(EDGE).performSemanticsAction(SemanticsActions.SetProgress) { set ->
                    set(WANTED)
                }
                waitForIdle()
                isWide(WANTED.dp)
            }
        }

        test("is mirrored at the end and from right to left") {
            val atEnd = SidebarState()
            val reversed = SidebarState()

            resizing(state = atEnd, case = SidebarCase(side = Side.End)) {
                pull(distance = -40f)
                isWide(normal.width + 40.dp)
            }
            resizing(state = reversed, case = SidebarCase(direction = LayoutDirection.Rtl)) {
                pull(distance = -40f)
                isWide(normal.width + 40.dp)
            }
        }

        test("has its line exactly on the line of the sidebar") {
            resizing(SidebarState()) {
                val image = onAllNodes(isRoot())[0].captureToImage()
                val pixels = image.toPixelMap()
                val edge = normal.width.value.toInt()
                val line = pixels[edge - 1, LOW]
                listOf(edge - 2, edge).forEach { place -> pixels[place, LOW] shouldNotBe line }
            }
        }

        test("leaves with a sidebar that leaves the window") {
            val state = SidebarState()

            resizing(state = state, case = SidebarCase(collapsible = SidebarCollapsible.Offcanvas)) {
                pull(distance = -FAR)
                state.isOpen shouldBe false
                isWide(0.dp)
                onNodeWithContentDescription(EDGE).assertDoesNotExist()
            }
        }

        test("keeps a sidebar that never collapses at the least width") {
            val state = SidebarState(isInitiallyOpen = false)

            resizing(state = state, case = SidebarCase(collapsible = SidebarCollapsible.None)) {
                press(Key.Enter)
                pull(distance = -FAR)
                isWide(normal.minWidth)
                state.isOpen shouldBe false
            }
        }
    }
})
