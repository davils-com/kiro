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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.ResizableState
import com.davils.kiro.ui.components.resizable.junction.fixture.Panels
import com.davils.kiro.ui.components.resizable.junction.fixture.SPLIT_SIZE
import com.davils.kiro.ui.components.resizable.junction.fixture.Split
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.math.abs

private const val QUARTER: Float = 25f
private const val FULL: Float = 100f
private const val NEAR: Float = 4f

private const val HALF: Float = 50f
private const val DRAG: Float = 80f
private const val MOVES: Int = 20
private const val JUNCTION: String = "Resize in both directions"

private const val CLOSE: Float = 51f
private const val LOWER: Float = 60f
private const val FLOOR: Float = 45f
private const val EXACT: Float = 0.3f

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOfGrips(): Int {
    waitForIdle()
    return onAllNodesWithContentDescription(JUNCTION).fetchSemanticsNodes().size
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pull(from: Offset, by: Offset) {
    val group = onNodeWithTag(TAG)
    group.performMouseInput {
        moveTo(from)
        press()
    }
    repeat(MOVES) {
        group.performMouseInput { moveBy(by / MOVES.toFloat()) }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.drag(from: Offset, by: Offset) {
    pull(from = from, by = by)
    onNodeWithTag(TAG).performMouseInput { release() }
    waitForIdle()
}

private fun spotOf(x: Float = HALF, y: Float): Offset = Offset(x = SPLIT_SIZE * x / FULL, y = SPLIT_SIZE * y / FULL)

@OptIn(ExperimentalTestApi::class)
class JunctionGripTest : FunSpec({
    context("junction") {
        test("resizes the outer and one inner group past the grip of the other and moves with the arrow keys") {
            val columns = ResizableState(listOf(HALF, HALF))
            val left = ResizableState(listOf(QUARTER, FULL - QUARTER))
            val right = ResizableState(listOf(HALF, HALF))

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(state = columns, modifier = Modifier.size(400.dp), isGripShown = true) {
                            panel {
                                ResizablePanelGroup(state = left, orientation = Orientation.Vertical) {
                                    panel { Text("Tree") }
                                    panel { Text("Outline") }
                                }
                            }
                            panel {
                                ResizablePanelGroup(state = right, orientation = Orientation.Vertical) {
                                    panel { Text("Editor") }
                                    panel { Text("Terminal") }
                                }
                            }
                        }
                    }
                }

                val grips = onAllNodesWithContentDescription(JUNCTION)
                val heights = grips.fetchSemanticsNodes().map { node -> node.boundsInRoot.top }
                heights.size shouldBe 2
                val grip = grips[heights.indexOf(heights.min())]
                grip.performMouseInput {
                    moveTo(center)
                    press()
                }
                repeat(MOVES) {
                    grip.performMouseInput { moveBy(Offset(x = DRAG / MOVES, y = DRAG * 2 / MOVES)) }
                    waitForIdle()
                }
                grip.performMouseInput { release() }
                waitForIdle()
                columns.sizes.first() shouldBeGreaterThan HALF
                left.sizes.first() shouldBeGreaterThan HALF
                right.sizes.first() shouldBe HALF
                val moved = columns.sizes.first()
                grip.requestFocus()
                grip.pressChord(Key.DirectionLeft)
                waitForIdle()
                columns.sizes.first() shouldBe moved
                grip.performKeyInput { pressKey(Key.DirectionLeft) }
                grip.performKeyInput { pressKey(Key.DirectionUp) }
                waitForIdle()
                columns.sizes.first() shouldBeLessThan moved
            }
        }
    }

    context("snapping") {
        test("joins a junction that is released near another one, and one junction then moves three handles") {
            val panels = Panels(right = LOWER)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                countOfGrips() shouldBe 2
                drag(from = spotOf(y = LOWER), by = Offset(x = 0f, y = -35f))
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
                panels.left.sizes.first() shouldBe HALF

                drag(from = spotOf(y = HALF), by = Offset(x = DRAG, y = DRAG))
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
                panels.left.sizes.first() shouldBeGreaterThan LOWER
                panels.columns.sizes.first() shouldBeGreaterThan LOWER
            }
        }

        test("slides to the other junction and joins it once it rests") {
            val panels = Panels(right = LOWER)
            runComposeUiTest {
                setContent { Themed { Split(panels) } }

                drag(from = spotOf(y = LOWER), by = Offset(x = 0f, y = -35f))
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
            }
        }

        test("leaves a junction alone that is released too far away or passes the other one") {
            val panels = Panels(right = LOWER)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                drag(from = spotOf(y = LOWER), by = Offset(x = 0f, y = -20f))
                countOfGrips() shouldBe 2
                drag(from = spotOf(y = LOWER - 5f), by = Offset(x = 0f, y = -DRAG))
                countOfGrips() shouldBe 2
                panels.right.sizes.first() shouldBeLessThan FLOOR
                panels.left.sizes.first() shouldBe HALF
            }
        }

        test("joins a junction that is clicked near another one") {
            val panels = Panels(right = CLOSE)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                countOfGrips() shouldBe 2
                onNodeWithTag(TAG).performMouseInput { click(spotOf(y = CLOSE + 1f)) }
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
            }
        }

        test("never snaps without a distance") {
            val panels = Panels(right = CLOSE)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels, snapDistance = 0.dp) } }

                onNodeWithTag(TAG).performMouseInput { click(spotOf(y = CLOSE)) }
                countOfGrips() shouldBe 2
                panels.right.sizes.first() shouldBe CLOSE
            }
        }

        test("does not snap to a place that the limits of its panel refuse") {
            val panels = Panels(right = CLOSE)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels, minSize = CLOSE, maxSize = HALF) } }

                onNodeWithTag(TAG).performMouseInput { click(spotOf(y = CLOSE + 1f)) }
                countOfGrips() shouldBe 2
                panels.right.sizes.first() shouldBe CLOSE
            }
        }

        test("lights both junctions up while a release would join them") {
            val panels = Panels(right = LOWER)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels, isGripShown = false) } }

                val accent = reducedMotion.colors.accent.solid
                val target = spotOf(y = HALF)
                pull(from = spotOf(y = LOWER), by = Offset(x = 0f, y = -20f))
                val idle = pixelsOf(TAG)[target.x.toInt() - 2, target.y.toInt() - 2]
                onNodeWithTag(TAG).performMouseInput { moveBy(Offset(x = 0f, y = -15f)) }
                waitForIdle()
                val lit = pixelsOf(TAG)[target.x.toInt() - 2, target.y.toInt() - 2]
                (idle == accent) shouldBe false
                lit shouldBe accent
                panels.left.sizes.first() shouldBe HALF
                panels.isLevel shouldBe false
            }
        }
    }

    context("joined junction") {
        test("exists from the start where the handles lie on each other, and all of them stop at the same limit") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels, minSize = FLOOR) } }

                countOfGrips() shouldBe 1
                drag(from = spotOf(y = HALF), by = Offset(x = 0f, y = -DRAG))
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
                abs(panels.left.sizes.first() - FLOOR) shouldBeLessThan EXACT
            }
        }

        test("comes apart by a double click and joins again only by another click") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                onNodeWithTag(TAG).performMouseInput { doubleClick(spotOf(y = HALF)) }
                countOfGrips() shouldBe 2
                panels.isLevel shouldBe true
                onNodeWithTag(TAG).performMouseInput { click(spotOf(y = HALF)) }
                countOfGrips() shouldBe 1
            }
        }

        test("comes apart by one of its rows, which does not join again by itself") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                drag(from = spotOf(x = QUARTER, y = HALF), by = Offset(x = 0f, y = DRAG))
                countOfGrips() shouldBe 2
                panels.right.sizes.first() shouldBe HALF
                runOnIdle { panels.left.resize(handle = 0, delta = HALF - panels.left.sizes.first()) }
                countOfGrips() shouldBe 2
                panels.isLevel shouldBe true
            }
        }

        test("stays together when the shared column moves") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                drag(from = spotOf(y = QUARTER), by = Offset(x = DRAG, y = 0f))
                countOfGrips() shouldBe 1
                panels.columns.sizes.first() shouldBeGreaterThan LOWER
            }
        }

        test("moves with the arrow keys and is parted and joined with the Enter key") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed { Split(panels) } }

                val grip = onNodeWithContentDescription(JUNCTION)
                grip.requestFocus()
                grip.performKeyInput { pressKey(Key.DirectionDown) }
                grip.performKeyInput { pressKey(Key.DirectionRight) }
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
                panels.left.sizes.first() shouldBeGreaterThan HALF
                panels.columns.sizes.first() shouldBeGreaterThan HALF

                val focused = onNode(isFocused())
                focused.performKeyInput { pressKey(Key.Enter) }
                countOfGrips() shouldBe 2
                focused.performKeyInput { pressKey(Key.Spacebar) }
                countOfGrips() shouldBe 1
                focused.assertIsFocused()
            }
        }

        test("is parted by an assistive technology") {
            val panels = Panels(right = HALF)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Split(panels) } }

                countOfGrips() shouldBe 1
                onNodeWithContentDescription(JUNCTION).performSemanticsAction(SemanticsActions.OnClick)
                countOfGrips() shouldBe 2
            }
        }
    }

    context("columns on both sides of a row") {
        test("join into one junction that moves three handles") {
            val rows = ResizableState(listOf(HALF, HALF))
            val upper = ResizableState(listOf(HALF, HALF))
            val lower = ResizableState(listOf(LOWER, FULL - LOWER))
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(
                            state = rows,
                            modifier = Modifier.size(SPLIT_SIZE.dp).testTag(TAG),
                            orientation = Orientation.Vertical,
                        ) {
                            panel {
                                ResizablePanelGroup(state = upper) {
                                    panel { Text("Upper left") }
                                    panel { Text("Upper right") }
                                }
                            }
                            panel {
                                ResizablePanelGroup(state = lower) {
                                    panel { Text("Lower left") }
                                    panel { Text("Lower right") }
                                }
                            }
                        }
                    }
                }

                countOfGrips() shouldBe 2
                drag(from = spotOf(x = LOWER, y = HALF), by = Offset(x = -35f, y = 0f))
                countOfGrips() shouldBe 1
                drag(from = spotOf(y = HALF), by = Offset(x = DRAG, y = DRAG))
                abs(upper.sizes.first() - lower.sizes.first()) shouldBeLessThan EXACT
                upper.sizes.first() shouldBeGreaterThan LOWER
                rows.sizes.first() shouldBeGreaterThan LOWER
            }
        }
    }

    context("right to left") {
        test("lies on the crossing of the handles") {
            runComposeUiTest {
                setContent {
                    RightToLeft {
                        val inner = remember { ResizableState(listOf(HALF, HALF)) }
                        ResizablePanelGroup(
                            state = remember { ResizableState(listOf(QUARTER, FULL - QUARTER)) },
                            modifier = Modifier.size(400.dp).testTag(TAG),
                        ) {
                            panel { Text("Tree") }
                            panel {
                                ResizablePanelGroup(state = inner, orientation = Orientation.Vertical) {
                                    panel { Text("Editor") }
                                    panel { Text("Terminal") }
                                }
                            }
                        }
                    }
                }

                val group = onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot
                val grip = onNodeWithContentDescription(JUNCTION).fetchSemanticsNode().boundsInRoot
                val expected = group.left + group.width * (FULL - QUARTER) / FULL
                abs(grip.center.x - expected) shouldBeLessThan NEAR
            }
        }

        test("joins and moves three handles as well") {
            val panels = Panels(right = LOWER)
            runComposeUiTest {
                setContent { RightToLeft { Split(panels) } }

                drag(from = spotOf(y = LOWER), by = Offset(x = 0f, y = -35f))
                countOfGrips() shouldBe 1
                drag(from = spotOf(y = HALF), by = Offset(x = DRAG, y = DRAG))
                countOfGrips() shouldBe 1
                panels.isLevel shouldBe true
                panels.columns.sizes.first() shouldBeLessThan HALF
            }
        }
    }
})
