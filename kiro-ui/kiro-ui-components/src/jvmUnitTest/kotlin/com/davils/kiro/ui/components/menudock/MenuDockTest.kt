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

package com.davils.kiro.ui.components.menudock

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OVERVIEW: String = "Overview"
private const val REPORTS: String = "Reports"
private const val TEAM: String = "Team"
private const val ICON: String = "icon"
private const val QUARTER: Int = 4
private const val EDGE: Int = 2

@Composable
private fun Sections(selected: String, orientation: Orientation, onSelectedChange: (String) -> Unit) {
    MenuDock(selected = selected, onSelectedChange = onSelectedChange, orientation = orientation) {
        item(value = OVERVIEW, label = OVERVIEW) {}
        item(value = REPORTS, label = REPORTS) {}
        item(value = TEAM, label = TEAM) {}
    }
}

@Composable
private fun Marked(orientation: Orientation) {
    val changed = menuDockStyle().copy(
        padding = 0.dp,
        gap = 0.dp,
        shape = RectangleShape,
        containerColor = Color.Blue,
        border = Border(width = 0.dp, color = Color.Transparent),
        itemHeight = 40.dp,
        rowHeight = 40.dp,
        itemMinWidth = 100.dp,
        indicatorColor = Color.Red,
        indicatorShape = RectangleShape,
        indicatorThickness = 4.dp,
    )
    MenuDock(
        selected = "a",
        onSelectedChange = {},
        modifier = Modifier.testTag(TAG),
        orientation = orientation,
        style = changed,
    ) {
        item(value = "a", label = "") {}
        item(value = "b", label = "") {}
    }
}

@OptIn(ExperimentalTestApi::class)
class MenuDockTest : FunSpec({
    val light = Theme.light()
    val styles = MenuDockStyles.Default

    context("styles") {
        test("take their lengths from the control sizes of the theme") {
            val style = styles.resolve(light, MenuDockSize.Default)
            val control = light.sizes.md

            style.rowHeight shouldBe control.height
            style.itemPadding shouldBe control.padding
            style.rowGap shouldBe control.gap
            style.iconSize shouldBe control.icon
            style.containerColor shouldBe light.colors.surface.raised
            style.indicatorColor shouldBe light.colors.accent.solid
            style.indicatorThickness shouldBe light.borders.thick
        }

        test("grow and shrink with the size") {
            val small = styles.resolve(light, MenuDockSize.Sm)
            val large = styles.resolve(light, MenuDockSize.Lg)

            small.rowHeight shouldBe light.sizes.sm.height
            small.iconSize shouldBe light.sizes.sm.icon
            large.rowHeight shouldBe light.sizes.lg.height
            large.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("let the line jump while the motion is reduced") {
            val style = styles.resolve(reducedMotion, MenuDockSize.Default)

            style.indicatorLeading shouldBe snap()
            style.indicatorTrailing shouldBe snap()
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("menu dock") {
        test("marks the chosen item and reports a click on another") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var section by remember { mutableStateOf(OVERVIEW) }
                        Sections(selected = section, orientation = Orientation.Horizontal) { value ->
                            section = value
                            log(value)
                        }
                    }
                }

                onNodeWithText(OVERVIEW).assertIsSelected()
                onNodeWithText(TEAM).performClick()
                onNodeWithText(TEAM).assertIsSelected()
                onNodeWithText(OVERVIEW).assertIsNotSelected()
            }

            chosen shouldBe listOf(TEAM)
        }

        test("chooses the neighbor with the arrow keys of a row") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var section by remember { mutableStateOf(OVERVIEW) }
                        Sections(selected = section, orientation = Orientation.Horizontal) { value ->
                            section = value
                            log(value)
                        }
                    }
                }

                onNodeWithText(OVERVIEW).requestFocus()
                onNodeWithText(OVERVIEW).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(REPORTS).assertIsFocused()
                onNodeWithText(REPORTS).performKeyInput { pressKey(Key.DirectionDown) }
                onNodeWithText(REPORTS).assertIsSelected()
                onNodeWithText(REPORTS).performKeyInput { pressKey(Key.MoveEnd) }
                onNodeWithText(TEAM).assertIsFocused()
            }

            chosen shouldBe listOf(REPORTS, TEAM)
        }

        test("chooses the neighbor with the up and down keys of a column") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var section by remember { mutableStateOf(OVERVIEW) }
                        Sections(selected = section, orientation = Orientation.Vertical) { value ->
                            section = value
                            log(value)
                        }
                    }
                }

                onNodeWithText(OVERVIEW).requestFocus()
                onNodeWithText(OVERVIEW).performKeyInput { pressKey(Key.DirectionDown) }
                onNodeWithText(REPORTS).assertIsFocused()
                onNodeWithText(REPORTS).performKeyInput { pressKey(Key.DirectionUp) }
                onNodeWithText(OVERVIEW).assertIsSelected()
            }

            chosen shouldBe listOf(REPORTS, OVERVIEW)
        }

        test("stacks the items of a column with one width, the icon before the label") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        MenuDock(selected = "a", onSelectedChange = {}, orientation = Orientation.Vertical) {
                            item(value = "a", label = "Short") { Box(modifier = Modifier.size(16.dp).testTag(ICON)) }
                            item(value = "b", label = "A much longer item") {}
                        }
                    }
                }

                val short = onNodeWithText("Short").fetchSemanticsNode()
                val long = onNodeWithText("A much longer item").fetchSemanticsNode()
                val icon = onNodeWithTag(ICON, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                short.size.width shouldBe long.size.width
                (long.boundsInRoot.top >= short.boundsInRoot.bottom) shouldBe true
                (icon.left < short.boundsInRoot.center.x) shouldBe true
            }
        }

        test("draws a changed style, with the line below the chosen item of a row") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Marked(orientation = Orientation.Horizontal) } }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val quarter = pixels.width / QUARTER
                pixels[quarter, pixels.height - EDGE] shouldBe Color.Red
                pixels[quarter, pixels.height / 2] shouldBe Color.Blue
                pixels[pixels.width - quarter, pixels.height - EDGE] shouldBe Color.Blue
            }
        }

        test("draws the line along the start edge of the chosen item of a column") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Marked(orientation = Orientation.Vertical) } }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val quarter = pixels.height / QUARTER
                pixels[EDGE, quarter] shouldBe Color.Red
                pixels[pixels.width / 2, quarter] shouldBe Color.Blue
                pixels[EDGE, pixels.height - quarter] shouldBe Color.Blue
            }
        }
    }
})
