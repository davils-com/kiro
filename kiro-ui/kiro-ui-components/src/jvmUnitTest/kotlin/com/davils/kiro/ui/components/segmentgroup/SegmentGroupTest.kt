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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MONTH_VALUE: String = "month"
private const val MONTH: String = "Month"
private const val QUARTER: Int = 4
private const val INSET: Int = 10
private val NARROW: Dp = 90.dp

@OptIn(ExperimentalTestApi::class)
class SegmentGroupTest : FunSpec({
    val light = Theme.light()
    val styles = SegmentGroupStyles.Default

    context("styles") {
        test("take their lengths from the control sizes of the theme") {
            val style = styles.resolve(light, SegmentGroupVariant.Default, SegmentGroupSize.Default)
            val control = light.sizes.md

            style.segmentHeight + style.padding * 2 shouldBe control.height
            style.segmentPadding shouldBe control.padding
            style.contentGap shouldBe control.gap
            style.iconSize shouldBe control.icon
            style.trackColor shouldBe light.colors.fill.soft
            style.indicatorColor shouldBe light.colors.surface.raised
            style.indicatorThickness shouldBe Dp.Unspecified
        }

        test("grow and shrink with the size") {
            val small = styles.resolve(light, SegmentGroupVariant.Default, SegmentGroupSize.Sm)
            val large = styles.resolve(light, SegmentGroupVariant.Default, SegmentGroupSize.Lg)

            small.segmentHeight + small.padding * 2 shouldBe light.sizes.sm.height
            large.segmentHeight + large.padding * 2 shouldBe light.sizes.lg.height
        }

        test("draw the underline variant as a line in the accent color without a track") {
            val style = styles.resolve(light, SegmentGroupVariant.Underline, SegmentGroupSize.Default)

            style.trackColor shouldBe Color.Transparent
            style.padding shouldBe 0.dp
            style.segmentHeight shouldBe light.sizes.md.height
            style.indicatorColor shouldBe light.colors.accent.solid
            style.indicatorThickness shouldBe light.borders.thick
        }

        test("refuse a variant and a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown, SegmentGroupSize.Default) }
            shouldThrow<IllegalArgumentException> { styles.resolve(light, SegmentGroupVariant.Default, Unknown) }
        }
    }

    context("segment group") {
        test("marks the chosen segment and reports a click on another") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var view by remember { mutableStateOf("list") }
                        SegmentGroup(
                            selected = view,
                            onSelectedChange = { value ->
                                view = value
                                log(value)
                            },
                        ) {
                            segment(value = "list") { Text("List") }
                            segment(value = "grid") { Text("Grid") }
                            segment(value = "map", enabled = false) { Text("Map") }
                        }
                    }
                }

                onNodeWithText("List").assertIsSelected()
                onNodeWithText("Grid").assertIsNotSelected()
                onNodeWithText("Map").assertIsNotEnabled()
                onNodeWithText("Grid").performClick()
                onNodeWithText("Grid").assertIsSelected()
                onNodeWithText("List").assertIsNotSelected()
            }

            chosen shouldBe listOf("grid")
        }

        test("chooses the neighbor with the arrow keys and skips a disabled segment") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var view by remember { mutableStateOf("day") }
                        SegmentGroup(
                            selected = view,
                            onSelectedChange = { value ->
                                view = value
                                log(value)
                            },
                        ) {
                            segment(value = "day") { Text("Day") }
                            segment(value = "week", enabled = false) { Text("Week") }
                            segment(value = MONTH_VALUE) { Text(MONTH) }
                        }
                    }
                }

                onNodeWithText("Day").requestFocus()
                onNodeWithText("Day").performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(MONTH).assertIsFocused()
                onNodeWithText(MONTH).assertIsSelected()
                onNodeWithText(MONTH).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithText("Day").assertIsSelected()
            }

            chosen shouldBe listOf(MONTH_VALUE, "day")
        }

        test("becomes a column where its segments do not fit next to each other") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        var view by remember { mutableStateOf("day") }
                        Box(Modifier.width(NARROW)) {
                            SegmentGroup(selected = view, onSelectedChange = { value -> view = value }) {
                                segment(value = "day") { Text("Day") }
                                segment(value = MONTH_VALUE) { Text(MONTH) }
                            }
                        }
                    }
                }

                val day = onNodeWithText("Day").getUnclippedBoundsInRoot()
                val month = onNodeWithText(MONTH).getUnclippedBoundsInRoot()
                month.left shouldBe day.left
                (month.top >= day.bottom) shouldBe true
                (month.right <= NARROW) shouldBe true
                onNodeWithText("Day").requestFocus()
                onNodeWithText("Day").performKeyInput { pressKey(Key.DirectionDown) }
                onNodeWithText(MONTH).assertIsSelected()
            }
        }

        test("stays a row where it is narrow when it is told to") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(Modifier.width(NARROW)) {
                            val style = segmentGroupStyle().copy(isStackedWhenNarrow = false)
                            SegmentGroup(selected = "day", onSelectedChange = {}, style = style) {
                                segment(value = "day") { Text("Day") }
                                segment(value = MONTH_VALUE) { Text(MONTH) }
                            }
                        }
                    }
                }

                val day = onNodeWithText("Day").getUnclippedBoundsInRoot()
                val month = onNodeWithText(MONTH).getUnclippedBoundsInRoot()
                month.top shouldBe day.top
            }
        }

        test("chooses nothing while it is disabled") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        SegmentGroup(selected = "a", onSelectedChange = log, enabled = false) {
                            segment(value = "a") { Text("A") }
                            segment(value = "b") { Text("B") }
                        }
                    }
                }

                onNodeWithText("B").assertIsNotEnabled()
            }

            chosen shouldBe emptyList()
        }

        test("shares a fixed width equally between its segments") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val plain = segmentGroupStyle(SegmentGroupVariant.Default, SegmentGroupSize.Default)
                            .copy(padding = 0.dp, gap = 0.dp)
                        SegmentGroup(
                            selected = 1,
                            onSelectedChange = {},
                            modifier = Modifier.width(300.dp),
                            style = plain,
                        ) {
                            segment(value = 1) { Text("One") }
                            segment(value = 2) { Text("A longer second") }
                            segment(value = 3) { Text("3") }
                        }
                    }
                }

                onNodeWithText("One").assertWidthIsEqualTo(100.dp)
                onNodeWithText("3").assertWidthIsEqualTo(100.dp)
            }
        }

        test("draws a changed style: track, indicator and height") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = segmentGroupStyle(SegmentGroupVariant.Default, SegmentGroupSize.Default).copy(
                            padding = 0.dp,
                            gap = 0.dp,
                            shape = RectangleShape,
                            trackColor = Color.Blue,
                            segmentHeight = 50.dp,
                            indicatorColor = Color.Red,
                            indicatorShape = RectangleShape,
                            indicatorBorder = Border(width = 0.dp, color = Color.Transparent),
                        )
                        SegmentGroup(
                            selected = "b",
                            onSelectedChange = {},
                            modifier = Modifier.width(200.dp).testTag(TAG),
                            style = changed,
                        ) {
                            segment(value = "a") {}
                            segment(value = "b") {}
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(50.dp)
                val pixels = node.captureToImage().toPixelMap()
                val quarter = pixels.width / QUARTER
                pixels[quarter, pixels.height / 2] shouldBe Color.Blue
                pixels[pixels.width - quarter, pixels.height / 2] shouldBe Color.Red
            }
        }

        test("covers the whole chosen segment inside the padding of the track") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val style = segmentGroupStyle(SegmentGroupVariant.Default)
                        SegmentGroup(
                            selected = "a",
                            onSelectedChange = {},
                            modifier = Modifier.testTag(TAG),
                            style = style.copy(
                                padding = INSET.dp,
                                shape = RectangleShape,
                                trackColor = Color.Red,
                                trackBorder = Border(width = 0.dp, color = Color.Transparent),
                                indicatorColor = Color.Blue,
                                indicatorShape = RectangleShape,
                                indicatorBorder = Border(width = 0.dp, color = Color.Transparent),
                            ),
                        ) {
                            segment(value = "a") {}
                            segment(value = "b") {}
                        }
                    }
                }

                val group = onNodeWithTag(TAG)
                val pixels = group.captureToImage().toPixelMap()
                val middle = pixels.height / 2
                pixels[INSET - 1, middle] shouldBe Color.Red
                pixels[INSET, middle] shouldBe Color.Blue
                pixels[INSET, INSET - 1] shouldBe Color.Red
                pixels[INSET, INSET] shouldBe Color.Blue
                pixels[INSET, pixels.height - INSET - 1] shouldBe Color.Blue
            }
        }

        test("draws the underline as a line along the bottom edge of the chosen segment") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = segmentGroupStyle(SegmentGroupVariant.Underline, SegmentGroupSize.Default).copy(
                            gap = 0.dp,
                            segmentHeight = 40.dp,
                            indicatorColor = Color.Red,
                            indicatorShape = RectangleShape,
                            indicatorThickness = 4.dp,
                        )
                        SegmentGroup(
                            selected = "a",
                            onSelectedChange = {},
                            modifier = Modifier.width(200.dp).testTag(TAG),
                            style = changed,
                        ) {
                            segment(value = "a") {}
                            segment(value = "b") {}
                        }
                    }
                }

                val pixelsNode = onNodeWithTag(TAG)
                val pixels = pixelsNode.captureToImage().toPixelMap()
                val quarter = pixels.width / QUARTER
                pixels[quarter, pixels.height - 2] shouldBe Color.Red
                pixels[quarter, pixels.height / 2].alpha shouldBe 0f
                pixels[pixels.width - quarter, pixels.height - 2].alpha shouldBe 0f
            }
        }

        test("stacks its segments in a column with one width") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SegmentGroup(selected = "a", onSelectedChange = {}, orientation = Orientation.Vertical) {
                            segment(value = "a") { Text("Short") }
                            segment(value = "b") { Text("A much longer segment") }
                        }
                    }
                }

                val short = onNodeWithText("Short").fetchSemanticsNode().size
                val long = onNodeWithText("A much longer segment").fetchSemanticsNode().size
                short.width shouldBe long.width
            }
        }
    }

    context("focus") {
        test("reaches the group when its first segment is disabled and none is chosen") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SegmentGroup(selected = "", onSelectedChange = {}, modifier = Modifier.testTag(TAG)) {
                            segment(value = "day", enabled = false) { Text("Day") }
                            segment(value = "week") { Text("Week") }
                        }
                    }
                }

                onNodeWithText("Week").requestFocus()
                onNodeWithText("Week").assertIsFocused()
            }
        }

        test("does not come back later for a choice that was refused") {
            var view by mutableStateOf("day")
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Column {
                            SegmentGroup(selected = view, onSelectedChange = {}) {
                                segment(value = "day") { Text("Day") }
                                segment(value = "week") { Text("Week") }
                            }
                            Button(onClick = {}) { Text(MONTH) }
                        }
                    }
                }

                onNodeWithText("Day").requestFocus()
                onNodeWithText("Day").performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                onNodeWithText(MONTH).requestFocus()
                view = "week"
                waitForIdle()
                onNodeWithText(MONTH).assertIsFocused()
            }
        }
    }
})
