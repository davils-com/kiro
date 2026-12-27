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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.animation.core.SnapSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.floating.FloatPlacement
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val TITLE: String = "Inspector"
private const val BODY: String = "Width 320"
private const val HANDLE: String = "Move Inspector"
private const val MINIMIZE: String = "Minimize"
private const val MAXIMIZE: String = "Maximize"
private const val RESTORE: String = "Restore"
private const val CLOSE: String = "Close"
private const val TIMES: Int = 40
private const val DRAG: Float = 60f
private const val INSIDE: Float = 3f
private const val QUARTER: Int = 4

private val pane: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)

private fun newState(): FloatingPanelState = FloatingPanelState(
    initialOffset = DpOffset(x = 40.dp, y = 40.dp),
    initialSize = DpSize(width = 240.dp, height = 160.dp),
)

@Composable
private fun Workspace(
    state: FloatingPanelState,
    style: FloatingPanelStyle = floatingPanelStyle(),
    behind: @Composable () -> Unit = {},
) {
    Box(modifier = Modifier.size(width = 480.dp, height = 360.dp)) {
        behind()
        FloatingPanel(state = state, title = TITLE, style = style) { Text(BODY) }
    }
}

@OptIn(ExperimentalTestApi::class)
class FloatingPanelTest : FunSpec({
    context("styles") {
        test("derive a flat raised surface, the header and the steps from the tokens of the theme") {
            val light = Theme.light()
            val style = FloatingPanelStyles.Default.resolve(light)

            style.panel.container shouldBe light.colors.surface.overlay
            style.panel.ring.color shouldBe light.colors.stroke.default
            style.panel.ring.width shouldBe light.borders.thin
            style.panel.shadow shouldBe light.shadows.lg
            style.panel.padding shouldBe 12.dp
            style.headerContainer shouldBe light.colors.surface.raised
            style.headerHeight shouldBe light.sizes.lg.height
            style.controls shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.step shouldBe 8.dp
            style.largeStep shouldBe 32.dp
            style.edgeArea shouldBe 6.dp
            style.cornerArea shouldBe 12.dp
            style.minSize shouldBe DpSize(width = 192.dp, height = 96.dp)
        }

        test("name the buttons and the header in English without a language") {
            val style = FloatingPanelStyles.Default.resolve(Theme.light())

            style.minimizeLabel shouldBe MINIMIZE
            style.maximizeLabel shouldBe MAXIMIZE
            style.restoreLabel shouldBe RESTORE
            style.closeLabel shouldBe CLOSE
            style.handleLabel(TITLE) shouldBe HANDLE
        }

        test("jump when the motion is reduced and are equal for equal themes") {
            val reduced = FloatingPanelStyles.Default.resolve(reducedMotion)

            reduced.frameAnimation.shouldBeInstanceOf<SnapSpec<*>>()
            reduced shouldBe FloatingPanelStyles.Default.resolve(reducedMotion)
        }
    }

    context("floating panel") {
        test("floats at its offset with its size, is named by its title and passes the audit") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = remember { newState() }) }
                }

                val panel = onNode(pane)
                panel.assertLeftPositionInRootIsEqualTo(40.dp)
                panel.assertTopPositionInRootIsEqualTo(40.dp)
                panel.assertWidthIsEqualTo(240.dp)
                panel.assertHeightIsEqualTo(160.dp)
                onNodeWithText(TITLE).assertExists()
                onNodeWithText(BODY).assertExists()
                findings() shouldBe emptyList()
            }
        }

        test("moves with the arrow keys, further with shift, and stays in its container") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                val handle = onNodeWithContentDescription(HANDLE)
                handle.requestFocus()
                handle.pressChord(key = Key.DirectionRight, held = listOf(Key.CtrlLeft, Key.MetaLeft))
                state.offset shouldBe DpOffset(x = 40.dp, y = 40.dp)
                handle.performKeyInput { pressKey(Key.DirectionRight) }
                handle.performKeyInput { pressKey(Key.DirectionDown) }
                state.offset shouldBe DpOffset(x = 48.dp, y = 48.dp)
                handle.performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionRight) } }
                state.offset shouldBe DpOffset(x = 80.dp, y = 48.dp)
                handle.performKeyInput { pressKey(Key.DirectionUp) }
                state.offset shouldBe DpOffset(x = 80.dp, y = 40.dp)
                repeat(TIMES) { handle.performKeyInput { pressKey(Key.DirectionLeft) } }
                state.offset shouldBe DpOffset(x = 0.dp, y = 40.dp)
                repeat(TIMES) { handle.performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionRight) } } }
                state.offset shouldBe DpOffset(x = 240.dp, y = 40.dp)
                onNode(pane).assertLeftPositionInRootIsEqualTo(240.dp)
            }
        }

        test("is resized with alt and the arrow keys, down to the smallest size of its style") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                val handle = onNodeWithContentDescription(HANDLE)
                handle.requestFocus()
                handle.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionRight) } }
                handle.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionDown) } }
                state.size shouldBe DpSize(width = 248.dp, height = 168.dp)
                state.offset shouldBe DpOffset(x = 40.dp, y = 40.dp)
                repeat(TIMES) { handle.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionLeft) } } }
                repeat(TIMES) { handle.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionUp) } } }
                state.size shouldBe DpSize(width = 192.dp, height = 96.dp)
                onNode(pane).assertWidthIsEqualTo(192.dp)
            }
        }

        test("moves towards the arrow in a layout from right to left") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Workspace(state = state)
                        }
                    }
                }

                val handle = onNodeWithContentDescription(HANDLE)
                handle.requestFocus()
                handle.performKeyInput { pressKey(Key.DirectionLeft) }
                state.offset shouldBe DpOffset(x = 48.dp, y = 40.dp)
                onNode(pane).assertLeftPositionInRootIsEqualTo(192.dp)
            }
        }

        test("is dragged by its header and resized at a corner and an edge") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                onNodeWithText(TITLE).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = DRAG, y = DRAG / 2))
                    moveBy(Offset(x = DRAG, y = DRAG / 2))
                    release()
                }
                waitForIdle()
                state.offset.x shouldBeGreaterThan 100.dp
                state.offset.y shouldBeGreaterThan 70.dp
                state.isDragging shouldBe false
                onNode(pane).performMouseInput {
                    moveTo(Offset(x = width - INSIDE, y = height - INSIDE))
                    press()
                    moveBy(Offset(x = DRAG / 2, y = DRAG / 2))
                    moveBy(Offset(x = DRAG / 2, y = DRAG / 2))
                    release()
                }
                waitForIdle()
                state.size.width shouldBeGreaterThan 270.dp
                state.size.height shouldBeGreaterThan 190.dp
                val top = state.offset.y
                onNode(pane).performMouseInput {
                    moveTo(Offset(x = width / 2f, y = 1f))
                    press()
                    moveBy(Offset(x = 0f, y = -DRAG / 2))
                    moveBy(Offset(x = 0f, y = -DRAG / 2))
                    release()
                }
                waitForIdle()
                top shouldBeGreaterThan state.offset.y
            }
        }

        test("is reduced to its header, fills its container and floats again with its buttons") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                onNodeWithContentDescription(MINIMIZE).performClick()
                waitForIdle()
                state.mode shouldBe FloatingPanelMode.Minimized
                onNodeWithText(BODY).assertDoesNotExist()
                onNode(pane).assertWidthIsEqualTo(240.dp)
                onNode(pane).assertHeightIsEqualTo(state.header.dp)
                onNodeWithContentDescription(MINIMIZE).assertDoesNotExist()
                onNodeWithContentDescription(MAXIMIZE).performClick()
                waitForIdle()
                state.mode shouldBe FloatingPanelMode.Maximized
                onNode(pane).assertWidthIsEqualTo(480.dp)
                onNode(pane).assertHeightIsEqualTo(360.dp)
                onNodeWithText(BODY).assertExists()
                findings() shouldBe emptyList()
                onNodeWithContentDescription(RESTORE).performClick()
                waitForIdle()
                state.mode shouldBe FloatingPanelMode.Floating
                onNode(pane).assertWidthIsEqualTo(240.dp)
                onNode(pane).assertLeftPositionInRootIsEqualTo(40.dp)
            }
        }

        test("closes with its button and opens again from its state") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                onNodeWithContentDescription(CLOSE).performClick()
                waitForIdle()
                state.isOpen shouldBe false
                onNodeWithText(TITLE).assertDoesNotExist()
                state.open()
                waitForIdle()
                onNodeWithText(TITLE).assertExists()
            }
        }

        test("leaves what is behind it usable and keeps clicks on itself") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Workspace(state = remember { newState() }) {
                            Button(onClick = count, modifier = Modifier.size(width = 480.dp, height = 360.dp)) {
                                Text("Canvas")
                            }
                        }
                    }
                }

                onNodeWithText("Canvas").performMouseInput { click(Offset(x = 10f, y = 10f)) }
                onNodeWithText(BODY).performClick()
            }

            clicks shouldBe 1
        }

        test("shows a changed style: the color of the header, an icon and a name") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = floatingPanelStyle().copy(
                            headerContainer = Color.Red,
                            closeLabel = "Dismiss",
                            minimizeIcon = Lucide.X,
                            headerHeight = 80.dp,
                        )
                        Workspace(state = remember { newState() }, style = changed)
                    }
                }

                val panel = onNode(pane)
                val pixels = panel.captureToImage().toPixelMap()

                pixels[pixels.width / 2, pixels.height / QUARTER] shouldBe Color.Red
                onNodeWithContentDescription("Dismiss").assertExists()
                onNodeWithContentDescription(CLOSE).assertDoesNotExist()
            }
        }

        test("takes other buttons in its slot") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.size(width = 480.dp, height = 360.dp)) {
                            FloatingPanel(
                                state = state,
                                title = TITLE,
                                controls = { Text("Pinned") },
                            ) { Text(BODY) }
                        }
                    }
                }

                onNodeWithText("Pinned").assertExists()
                onNodeWithContentDescription(CLOSE).assertDoesNotExist()
            }
        }

        test("offers its buttons for a header of one's own") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed { FloatingPanelControls(state = state) }
                }

                onNodeWithContentDescription(MAXIMIZE).performClick()
                onNodeWithContentDescription(RESTORE).assertExists()
            }

            state.mode shouldBe FloatingPanelMode.Maximized
        }

        test("remembers a state with its limits") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val state = rememberFloatingPanelState(
                            size = DpSize(width = 900.dp, height = 200.dp),
                            maxSize = DpSize(width = 300.dp, height = 300.dp),
                        )
                        Workspace(state = state)
                    }
                }

                onNode(pane).assertWidthIsEqualTo(300.dp)
                onNode(pane).assertLeftPositionInRootIsEqualTo(0.dp)
            }
        }
    }

    context("menu of the title") {
        test("moves and resizes the panel without a drag") {
            val state = newState()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Workspace(state = state) }
                }

                val handle = onNodeWithContentDescription(HANDLE)
                handle.performClick()
                onNodeWithText("Larger").performClick()
                waitForIdle()
                state.size shouldBe DpSize(width = 272.dp, height = 192.dp)
                handle.performClick()
                onNodeWithText("Smaller").performClick()
                waitForIdle()
                state.size shouldBe DpSize(width = 240.dp, height = 160.dp)
                handle.performClick()
                onNodeWithText("Top right").performClick()
                waitForIdle()
                state.offset shouldBe DpOffset(x = 240.dp, y = 0.dp)
                handle.performClick()
                onNodeWithText("Center").performClick()
                waitForIdle()
                state.offset.x shouldBe 120.dp
            }
        }

        test("names the sides as they are seen from right to left") {
            val state = newState()
            runComposeUiTest {
                setContent {
                    RightToLeft { Workspace(state = state) }
                }

                onNodeWithContentDescription(HANDLE).performClick()
                onNodeWithText("Top left").performClick()
                waitForIdle()
                onNode(pane).assertLeftPositionInRootIsEqualTo(0.dp)
            }
        }

        test("leaves a maximized panel where it is") {
            val state = newState()
            state.maximize()
            state.moveTo(FloatPlacement.BottomEnd)

            state.offset shouldBe DpOffset(x = 40.dp, y = 40.dp)
        }
    }
})
