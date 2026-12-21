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

package com.davils.kiro.ui.components.limelightnav

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NOW: String = "Now"
private const val LATER: String = "Later"
private const val DONE: String = "Done"
private const val ICON: String = "icon"
private const val EDGE: Int = 2
private const val MIDDLE_OF_FIRST: Int = 4
private const val START_OF_FIRST: Int = 20
private const val HEIGHT_STEPS: Float = 2f
private const val THICKNESS_STEPS: Float = 0.75f
private const val WIDTH_STEPS: Float = 6f

@OptIn(ExperimentalTestApi::class)
class LimelightNavTest : FunSpec({
    val light = Theme.light()
    val styles = LimelightNavStyles.Default

    context("styles") {
        test("keep the other items quiet and light the chosen one in the accent color") {
            val style = styles.resolve(light)

            style.content.default shouldBe light.colors.content.subtle
            style.content.selected shouldBe light.colors.content.strong
            style.indicatorColor shouldBe light.colors.accent.solid
            style.containerColor shouldBe light.colors.surface.raised
            style.itemPadding shouldBe light.sizes.md.padding
            style.iconSize shouldBe light.sizes.md.icon
            style.padding shouldBe Dp.Hairline
        }

        test("take their lengths from the medium control size and the spacing of the theme") {
            val style = styles.resolve(light)
            val control = light.sizes.md

            style.itemHeight shouldBe control.height + light.spacing(steps = HEIGHT_STEPS)
            style.contentGap shouldBe control.gap
            style.indicatorThickness shouldBe light.spacing(steps = THICKNESS_STEPS)
            style.indicatorWidth shouldBe light.spacing(steps = WIDTH_STEPS)
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("let the bar jump while the motion is reduced") {
            val style = styles.resolve(reducedMotion)

            style.indicatorLeading shouldBe snap()
            style.indicatorTrailing shouldBe snap()
        }
    }

    context("limelight navigation") {
        test("marks the chosen item and reports a click on another") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var filter by remember { mutableStateOf(NOW) }
                        LimelightNav(
                            selected = filter,
                            onSelectedChange = { value ->
                                filter = value
                                log(value)
                            },
                        ) {
                            item(value = NOW, label = NOW)
                            item(value = LATER, label = LATER)
                            item(value = DONE, label = DONE, enabled = false)
                        }
                    }
                }

                onNodeWithText(NOW).assertIsSelected()
                onNodeWithText(DONE).assertIsNotEnabled()
                onNodeWithText(LATER).performClick()
                onNodeWithText(LATER).assertIsSelected()
                onNodeWithText(NOW).assertIsNotSelected()
            }

            chosen shouldBe listOf(LATER)
        }

        test("chooses the neighbor with the arrow keys") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var filter by remember { mutableStateOf(NOW) }
                        LimelightNav(
                            selected = filter,
                            onSelectedChange = { value ->
                                filter = value
                                log(value)
                            },
                        ) {
                            item(value = NOW, label = NOW)
                            item(value = LATER, label = LATER)
                            item(value = DONE, label = DONE)
                        }
                    }
                }

                onNodeWithText(NOW).requestFocus()
                onNodeWithText(NOW).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithText(DONE).assertIsFocused()
                onNodeWithText(DONE).performKeyInput { pressKey(Key.MoveHome) }
                onNodeWithText(NOW).assertIsSelected()
            }

            chosen shouldBe listOf(DONE, NOW)
        }

        test("takes the focus once, on the chosen item") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        LimelightNav(selected = LATER, onSelectedChange = {}) {
                            item(value = NOW, label = NOW)
                            item(value = LATER, label = LATER)
                        }
                    }
                }

                onNodeWithText(NOW).requestFocus()
                onNodeWithText(NOW).assertIsNotFocused()
                onNodeWithText(LATER).requestFocus()
                onNodeWithText(LATER).assertIsFocused()
            }
        }

        test("shows the content it is given and still says the label") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        LimelightNav(selected = NOW, onSelectedChange = {}) {
                            item(value = NOW, label = NOW) { Box(modifier = Modifier.size(16.dp).testTag(ICON)) }
                            item(value = LATER, label = LATER)
                        }
                    }
                }

                onNodeWithTag(ICON, useUnmergedTree = true).assertExists()
                onNodeWithText(NOW).assertDoesNotExist()
                onNodeWithContentDescription(NOW).assertIsSelected()
            }
        }

        test("draws a changed style, with a short bar above the middle of the chosen item") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = limelightNavStyle().copy(
                            gap = 0.dp,
                            shape = RectangleShape,
                            containerColor = Color.Blue,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            indicatorColor = Color.Red,
                            indicatorShape = RectangleShape,
                            indicatorThickness = 4.dp,
                            indicatorWidth = 20.dp,
                        )
                        LimelightNav(
                            selected = "a",
                            onSelectedChange = {},
                            modifier = Modifier.width(200.dp).testTag(TAG),
                            style = changed,
                        ) {
                            item(value = "a", label = "A")
                            item(value = "b", label = "B")
                        }
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[pixels.width / MIDDLE_OF_FIRST, EDGE] shouldBe Color.Red
                pixels[pixels.width / START_OF_FIRST, EDGE] shouldBe Color.Blue
                pixels[pixels.width - pixels.width / MIDDLE_OF_FIRST, EDGE] shouldBe Color.Blue
            }
        }
    }
})
