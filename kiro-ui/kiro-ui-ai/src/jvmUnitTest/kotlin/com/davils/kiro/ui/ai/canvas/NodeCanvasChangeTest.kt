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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isFinite
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "First"
private const val SECOND: String = "Second"
private const val NEW: String = "New"
private const val WIDTH: Int = 600
private const val HEIGHT: Int = 400
private const val HUGE: Float = 3e38f

private fun nodesOf(vararg nodes: Pair<String, DpOffset>): SnapshotStateList<CanvasNode> =
    nodes.map { (id, at) -> CanvasNode(id = id, position = at, label = id) }.toMutableStateList()

private fun twoNodes(): SnapshotStateList<CanvasNode> = nodesOf(
    FIRST to DpOffset(x = 40.dp, y = 60.dp),
    SECOND to DpOffset(x = 320.dp, y = 160.dp),
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(
    nodes: List<CanvasNode>,
    state: NodeCanvasState = NodeCanvasState(),
    onNodeMove: (id: String, position: DpOffset) -> Unit = { _, _ -> },
) {
    setContent {
        Themed {
            NodeCanvas(
                nodes = nodes,
                edges = listOf(CanvasEdge(from = FIRST, to = SECOND)),
                onNodeMove = onNodeMove,
                modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp).testTag(TAG),
                state = state,
            )
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.changeBeforeFrame(change: () -> Unit) {
    mainClock.autoAdvance = false
    change()
    onNodeWithTag(TAG).performMouseInput { moveTo(center) }
    onNodeWithTag(TAG).performMouseInput { scroll(delta = 1f) }
    mainClock.autoAdvance = true
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class NodeCanvasChangeTest : FunSpec({
    context("observable nodes") {
        test("can lose a node before the next frame") {
            val nodes = twoNodes()
            runComposeUiTest {
                show(nodes = nodes)
                changeBeforeFrame { nodes.removeAt(nodes.lastIndex) }

                onNodeWithContentDescription(FIRST).assertIsDisplayed()
                onNodeWithContentDescription(SECOND).assertDoesNotExist()
            }
        }

        test("can change a node for another one before the next frame") {
            val nodes = twoNodes()
            runComposeUiTest {
                show(nodes = nodes)
                changeBeforeFrame { nodes[0] = nodes[0].copy(id = NEW, label = NEW) }

                onNodeWithContentDescription(NEW).assertIsDisplayed()
            }
        }

        test("can gain a node in front before the next frame") {
            val nodes = twoNodes()
            runComposeUiTest {
                show(nodes = nodes)
                val new = CanvasNode(id = NEW, position = DpOffset(x = 100.dp, y = 300.dp), label = NEW)
                changeBeforeFrame { nodes.add(index = 0, element = new) }

                onNodeWithContentDescription(NEW).assertIsDisplayed()
            }
        }
    }

    context("positions that are no place") {
        val broken = listOf(
            DpOffset.Unspecified,
            DpOffset(x = Dp(Float.NaN), y = 0.dp),
            DpOffset(x = Dp.Infinity, y = 0.dp),
            DpOffset(x = 0.dp, y = Dp(Float.NEGATIVE_INFINITY)),
        )

        test("leave the other nodes visible, movable and fitted into view") {
            broken.forEach { position ->
                val state = NodeCanvasState()
                val moved = mutableListOf<String>()
                runComposeUiTest {
                    show(
                        nodes = nodesOf(FIRST to DpOffset(x = 40.dp, y = 60.dp), SECOND to position),
                        state = state,
                        onNodeMove = { id, _ -> moved += id },
                    )

                    onNodeWithContentDescription(SECOND).assertDoesNotExist()
                    val node = onNodeWithContentDescription(FIRST)
                    node.requestFocus()
                    node.performKeyInput { pressKey(Key.DirectionRight) }
                    state.fit()
                    waitForIdle()
                    node.assertIsDisplayed()
                }

                moved shouldBe listOf(FIRST)
                state.pan.isFinite shouldBe true
                state.zoom.isFinite() shouldBe true
            }
        }

        test("far apart fit without an endless view") {
            val state = NodeCanvasState()
            runComposeUiTest {
                val far = DpOffset(x = Dp(HUGE), y = 0.dp)
                show(nodes = nodesOf(FIRST to far, SECOND to DpOffset(x = Dp(-HUGE), y = 0.dp)), state = state)
                state.fit()
                state.zoomIn()
                waitForIdle()
            }

            state.pan.isFinite shouldBe true
        }

        test("never reach the view through its own functions") {
            val state = NodeCanvasState()
            state.zoomBy(factor = Float.NaN)
            state.zoomBy(factor = 1f, focus = Offset(x = Float.NaN, y = 0f))
            state.panBy(delta = Offset(x = Float.POSITIVE_INFINITY, y = 0f))

            state.zoom shouldBe 1f
            state.pan shouldBe Offset.Zero
        }
    }
})
