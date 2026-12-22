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

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SOURCE: String = "Source"
private const val TARGET: String = "Target"
private const val CANVAS: String = "Canvas"
private const val WIDTH: Int = 600
private const val HEIGHT: Int = 400
private const val TOLERANCE: Float = 0.001f
private const val ZOOM_OUTS: Int = 8

private fun startNodes(): List<CanvasNode> = listOf(
    CanvasNode(id = "a", position = DpOffset(x = 40.dp, y = 60.dp), label = SOURCE),
    CanvasNode(id = "b", position = DpOffset(x = 320.dp, y = 160.dp), label = TARGET),
)

private val link: List<CanvasEdge> = listOf(CanvasEdge(from = "a", to = "b"))

@OptIn(ExperimentalTestApi::class)
class NodeCanvasTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = CanvasStyles.Default.resolve(light)

            style.background shouldBe light.colors.surface.sunken
            style.gridSpacing shouldBe light.spacing(steps = 5f)
            style.nodeContainer shouldBe light.colors.surface.raised
            style.nodeBorder shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.nodePadding shouldBe light.sizes.md.padding
            style.edgeColor shouldBe light.colors.stroke.strong
            style.edgeWidth shouldBe light.borders.thick
            style.moveStep shouldBe light.spacing(steps = 2f)
            style.panStep shouldBe light.spacing(steps = 10f)
            style.isAnimated shouldBe true
            CanvasStyles.Default.resolve(reducedMotion).isAnimated shouldBe false
        }

        test("name the canvas and its controls in the language of the theme") {
            val english = CanvasStyles.Default.resolve(light)
            val german = CanvasStyles.Default.resolve(meterTheme(tag = "de"))

            english.label shouldBe CANVAS
            english.zoomInLabel shouldBe "Zoom in"
            english.fitLabel shouldBe "Fit to view"
            german.resetLabel shouldBe "Ansicht zurücksetzen"
        }
    }

    context("canvas") {
        test("moves a node by the keyboard and hands the new position over") {
            runComposeUiTest {
                var nodes by mutableStateOf(startNodes())
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = nodes,
                            edges = link,
                            onNodeMove = { id, position -> nodes = moved(nodes, id, position) },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp),
                        )
                    }
                }

                val node = onNodeWithContentDescription(SOURCE)
                node.requestFocus()
                node.performKeyInput { pressKey(Key.DirectionRight) }
                node.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                val step = reducedMotion.spacing(steps = 2f)
                nodes.first().position shouldBe DpOffset(x = 40.dp + step, y = 60.dp + step)
            }
        }

        test("leaves the keys to an element in a node that has the focus") {
            val state = NodeCanvasState()
            val moves = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = link,
                            onNodeMove = { id, _ -> moves += id },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp),
                            state = state,
                        ) { node -> Box(modifier = Modifier.testTag(node.label).size(8.dp).focusable()) }
                    }
                }

                val field = onNodeWithTag(SOURCE, useUnmergedTree = true)
                field.requestFocus()
                field.performKeyInput { pressKey(Key.DirectionRight) }
                field.performKeyInput { pressKey(Key.Equals) }
                waitForIdle()
                moves shouldBe emptyList()
                state.zoom shouldBe 1f
                state.pan shouldBe Offset.Zero
            }
        }

        test("moves a node by the pointer") {
            runComposeUiTest {
                var nodes by mutableStateOf(startNodes())
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = nodes,
                            edges = link,
                            onNodeMove = { id, position -> nodes = moved(nodes, id, position) },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp),
                        )
                    }
                }

                onNodeWithContentDescription(SOURCE).performTouchInput {
                    swipe(start = center, end = center + Offset(x = 100f, y = 0f))
                }
                waitForIdle()
                val first = nodes.first()
                first.position.x shouldBeGreaterThan startNodes().first().position.x
                nodes.last().position shouldBe startNodes().last().position
            }
        }

        test("pans and zooms by the keyboard and the pointer") {
            val state = NodeCanvasState()
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = link,
                            onNodeMove = { _, _ -> },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp).testTag(TAG),
                            state = state,
                        )
                    }
                }

                val canvas = onNodeWithContentDescription(CANVAS)
                canvas.requestFocus()
                canvas.performKeyInput { pressKey(Key.DirectionRight) }
                state.pan.x shouldBeLessThan 0f
                canvas.performKeyInput { pressKey(Key.Equals) }
                state.zoom shouldBeGreaterThan 1f
                canvas.performKeyInput { pressKey(Key.Zero) }
                state.zoom shouldBe 1f
                state.pan shouldBe Offset.Zero
                onNodeWithTag(TAG).performTouchInput {
                    swipe(start = Offset(x = 10f, y = 10f), end = Offset(x = 60f, y = 30f))
                }
                state.pan.x shouldBeGreaterThan 0f
                onNodeWithTag(TAG).performMouseInput { scroll(delta = -1f) }
                state.zoom shouldBeGreaterThan 1f
            }
        }

        test("zooms out to a quiet grid and leaves other keys alone") {
            val state = NodeCanvasState()
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = link,
                            onNodeMove = { _, _ -> },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp),
                            state = state,
                        )
                    }
                }

                val canvas = onNodeWithContentDescription(CANVAS)
                canvas.requestFocus()
                repeat(times = ZOOM_OUTS) { canvas.performKeyInput { pressKey(Key.Minus) } }
                waitForIdle()
                state.zoom shouldBe state.minZoom
                canvas.performKeyInput { pressKey(Key.A) }
                state.zoom shouldBe state.minZoom
                val node = onNodeWithContentDescription(SOURCE)
                node.requestFocus()
                node.performKeyInput { pressKey(Key.A) }
                state.pan shouldNotBe Offset.Zero
            }
        }

        test("changes the view by its controls") {
            val state = NodeCanvasState()
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = link,
                            onNodeMove = { _, _ -> },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp),
                            state = state,
                            overlay = { CanvasControls(state = state) },
                        )
                    }
                }

                onNodeWithContentDescription("Zoom in").performClick()
                waitForIdle()
                state.zoom shouldBe state.zoomStep
                onNodeWithContentDescription("Zoom out").performSemanticsAction(SemanticsActions.OnClick)
                waitForIdle()
                state.zoom shouldBe (1f plusOrMinus TOLERANCE)
                onNodeWithContentDescription("Fit to view").performSemanticsAction(SemanticsActions.OnClick)
                state.pan shouldNotBe Offset.Zero
                onNodeWithContentDescription("Reset view").performSemanticsAction(SemanticsActions.OnClick)
                state.pan shouldBe Offset.Zero
            }
        }

        test("draws its edges in their color") {
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = link,
                            onNodeMove = { _, _ -> },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp).testTag(TAG),
                            style = canvasStyle().copy(edgeColor = Color.Red, flowColor = Color.Blue),
                        )
                    }
                }

                pixelsOf(onNodeWithTag(TAG).captureToImage()) shouldContain Color.Red
            }
        }

        test("shows the dot of an animated edge and a panel") {
            runComposeUiTest {
                setContent {
                    Themed {
                        NodeCanvas(
                            nodes = startNodes(),
                            edges = listOf(CanvasEdge(from = "a", to = "b", kind = CanvasEdgeKind.Animated)),
                            onNodeMove = { _, _ -> },
                            modifier = Modifier.size(width = WIDTH.dp, height = HEIGHT.dp).testTag(TAG),
                            style = canvasStyle().copy(flowColor = Color.Blue),
                            overlay = { CanvasPanel { Text(text = "Legend") } },
                        )
                    }
                }

                pixelsOf(onNodeWithTag(TAG).captureToImage()) shouldContain Color.Blue
            }
        }
    }
})

private fun pixelsOf(image: ImageBitmap): List<Color> {
    val pixels = image.toPixelMap()
    return (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
}

private fun moved(nodes: List<CanvasNode>, id: String, position: DpOffset): List<CanvasNode> =
    nodes.map { item -> item.copy(position = position).takeIf { item.id == id } ?: item }
