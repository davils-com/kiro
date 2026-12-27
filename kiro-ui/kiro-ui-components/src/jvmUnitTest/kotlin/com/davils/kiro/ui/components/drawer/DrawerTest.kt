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

package com.davils.kiro.ui.components.drawer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Move goal"
private const val FAR: Float = 600f
private const val NEAR: Float = 5f
private const val QUARTER: Float = 0.25f
private const val HALF: Float = 0.5f
private const val UP: Float = 250f
private const val FIT: Float = 2f
private const val PANEL: String = "panel"
private const val SUBMIT: String = "Submit"

@OptIn(ExperimentalTestApi::class)
class DrawerTest : FunSpec({
    context("styles") {
        test("are extra large rounded panels with a handle of 24 steps that dismiss after a quarter") {
            val light = Theme.light()
            val style = DrawerStyles.Default.resolve(light)

            style.radius shouldBe light.radii.xl
            style.handleLength shouldBe light.spacing(steps = 24f)
            style.handleThickness shouldBe light.spacing(steps = 1f)
            style.handleColor shouldBe light.colors.fill.soft
            style.handleFocusColor shouldBe light.colors.stroke.focus
            style.dismissFraction shouldBe QUARTER
            style.snapPoints shouldBe listOf(HALF, 1f)
        }
    }

    context("drawer") {
        test("closes when it is dragged far enough") {
            var isOpen by mutableStateOf(true)

            runComposeUiTest {
                setContent {
                    Themed {
                        Drawer(open = isOpen, onOpenChange = { isOpen = it }) {
                            DrawerHeader {
                                DrawerTitle(text = TITLE)
                                DrawerDescription(text = "Set your daily activity goal.")
                            }
                            Text("Body")
                            DrawerFooter { Text(SUBMIT) }
                        }
                    }
                }

                val title = onNodeWithText(TITLE)
                title.performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = NEAR))
                    release()
                }
                waitForIdle()
                title.assertExists()
                title.performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = FAR))
                    release()
                }
                waitForIdle()
            }

            isOpen shouldBe false
        }

        test("opens from the other sides") {
            listOf(Side.Top, Side.Start, Side.End).forEach { side ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            Drawer(open = true, onOpenChange = {}, side = side) {
                                DrawerHeader { DrawerTitle(text = "$TITLE $side") }
                                DrawerFooter { Text(SUBMIT) }
                            }
                        }
                    }

                    onNodeWithText("$TITLE $side").assertExists()
                }
            }
        }

        test("opens at the first snap point and snaps up to the full height") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Drawer(open = true, onOpenChange = {}, modifier = Modifier.testTag(PANEL)) {
                            DrawerHeader { DrawerTitle(text = TITLE) }
                            DrawerFooter { Text(SUBMIT) }
                        }
                    }
                }

                val half = onNodeWithTag(PANEL).getBoundsInRoot()
                val halfHeight = half.bottom - half.top
                onNodeWithText(TITLE).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = -UP))
                    release()
                }
                waitForIdle()
                val full = onNodeWithTag(PANEL).getBoundsInRoot()
                (full.bottom - full.top).value shouldBe ((halfHeight * 2).value plusOrMinus FIT)
            }
        }
    }

    context("released drawer") {
        test("comes back when the caller keeps it open") {
            listOf(Side.End, Side.Bottom).forEach { side ->
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            Drawer(open = true, onOpenChange = {}, modifier = Modifier.testTag(PANEL), side = side) {
                                DrawerHeader { DrawerTitle(text = TITLE) }
                            }
                        }
                    }

                    val resting = onNodeWithTag(PANEL).getBoundsInRoot()
                    onNodeWithText(TITLE).performMouseInput {
                        moveTo(center)
                        press()
                        moveBy(Offset(x = UP, y = UP))
                        release()
                    }
                    waitForIdle()

                    onNodeWithTag(PANEL).getBoundsInRoot() shouldBe resting
                }
            }
        }

        test("lies on the side of its reading direction with the handle at its inner edge") {
            runComposeUiTest {
                setContent {
                    RightToLeft {
                        val style = drawerStyle().copy(handleColor = Color.Red)
                        Drawer(
                            open = true,
                            onOpenChange = {},
                            modifier = Modifier.testTag(PANEL),
                            side = Side.End,
                            style = style,
                        ) { DrawerTitle(text = TITLE) }
                    }
                }

                val panel = onNodeWithTag(PANEL)
                val pixels = panel.captureToImage().toPixelMap()
                val middle = pixels.height / 2

                panel.getBoundsInRoot().left shouldBe 0.dp
                (pixels.width / 2 until pixels.width).any { x -> pixels[x, middle] == Color.Red } shouldBe true
                (0 until pixels.width / 2).any { x -> pixels[x, middle] == Color.Red } shouldBe false
            }
        }

        test("keeps its share of the window when that grows") {
            val snaps = DrawerSnaps(points = listOf(HALF, 1f))
            snaps.measure(FAR)
            snaps.drag(FAR * HALF)

            snaps.measure(FAR * 2)

            snaps.shown shouldBe FAR * 2
        }
    }

    context("size") {
        test("takes the size of the caller at the bottom and at the side") {
            listOf(Side.Bottom, Side.End).forEach { side ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            Drawer(
                                open = true,
                                onOpenChange = {},
                                modifier = Modifier.testTag(PANEL),
                                side = side,
                                size = 200.dp,
                            ) {
                                DrawerBody { Text("Body") }
                            }
                        }
                    }

                    val panel = onNodeWithTag(PANEL).getBoundsInRoot()
                    val height = (panel.bottom - panel.top).takeIf { side == Side.Bottom }
                    val extent = height ?: panel.width
                    extent shouldBe 200.dp
                    onNodeWithText("Body").assertExists()
                }
            }
        }
    }
})
