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

package com.davils.kiro.ui.media.comparison

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.runLoggingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.math.roundToInt

private const val HANDLE: String = "handle"
private const val PERCENT: Float = 100f
private const val QUARTER: Float = 0.25f
private const val HALF: Float = 0.5f
private const val THREE_QUARTERS: Float = 0.75f
private const val FORTY: Int = 40
private const val MIDDLE: Float = 50f
private const val SCROLLED: Float = 30f
private const val BEFORE_X: Int = 20
private const val AFTER_X: Int = 150
private const val LINE_X: Int = 50
private const val ROW: Int = 25

private fun percentOf(value: Float): Int = (value * PERCENT).roundToInt()

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private fun plain(style: ComparisonStyle): ComparisonStyle = style.copy(
    shape = RectangleShape,
    border = Border(width = Dp.Hairline, color = Color.Transparent),
    dividerColor = Color.Green,
    dividerWidth = 4.dp,
)

@OptIn(ExperimentalTestApi::class)
class ComparisonTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its lengths, colors and texts from the theme") {
        val style = ComparisonStyles.Default.resolve(light)

        style.handleSize shouldBe light.sizes.sm.height
        style.iconSize shouldBe light.sizes.sm.icon
        style.dividerWidth shouldBe light.borders.thick
        style.dividerColor shouldBe light.colors.knob
        style.handleActiveContainer shouldBe light.colors.accent.solid
        style.focusRing shouldBe Border(width = light.borders.thick, color = light.colors.stroke.focus)
        style.label shouldBe "Divider between before and after"
        style.valueText(FORTY) shouldBe "Before: 40 %"
    }

    test("shows the first content up to the line and the second behind it, in a changed style") {
        runComposeUiTest {
            setContent {
                Themed {
                    Comparison(
                        value = QUARTER,
                        onValueChange = {},
                        before = { Box(Modifier.size(width = 200.dp, height = 50.dp).background(Color.Red)) },
                        after = { Box(Modifier.size(width = 200.dp, height = 50.dp).background(Color.Blue)) },
                        modifier = Modifier.testTag(TAG),
                        style = plain(comparisonStyle()),
                        handle = {},
                    )
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[BEFORE_X, ROW] shouldBe Color.Red
            pixels[AFTER_X, ROW] shouldBe Color.Blue
            pixels[LINE_X, ROW] shouldBe Color.Green
        }
    }

    test("mirrors the contents in a layout from right to left") {
        runComposeUiTest {
            setContent {
                Themed {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Comparison(
                            value = QUARTER,
                            onValueChange = {},
                            before = { Box(Modifier.size(width = 200.dp, height = 50.dp).background(Color.Red)) },
                            after = { Box(Modifier.size(width = 200.dp, height = 50.dp).background(Color.Blue)) },
                            modifier = Modifier.testTag(TAG),
                            style = plain(comparisonStyle()),
                            handle = {},
                        )
                    }
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width - BEFORE_X, ROW] shouldBe Color.Red
            pixels[BEFORE_X, ROW] shouldBe Color.Blue
        }
    }

    test("stays where it is under a finger that scrolls, and follows one that slides") {
        val moves = mutableListOf<Int>()
        runComposeUiTest {
            setContent {
                Themed {
                    Box(modifier = Modifier.height(100.dp).verticalScroll(rememberScrollState())) {
                        Comparison(
                            value = HALF,
                            onValueChange = { next -> moves += percentOf(next) },
                            before = { Box(Modifier.size(width = 200.dp, height = 200.dp)) },
                            after = { Box(Modifier.size(width = 200.dp, height = 200.dp)) },
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }
            }

            val node = onNodeWithTag(TAG)
            node.performTouchInput { swipeUp(startY = MIDDLE + SCROLLED, endY = MIDDLE - SCROLLED) }
            waitForIdle()
            moves.shouldBeEmpty()
            node.performTouchInput { swipeRight(startX = centerX, endX = right) }
        }

        moves.last() shouldBe PERCENT.roundToInt()
    }

    test("shows a value that is no number at the start") {
        runComposeUiTest {
            setContent {
                Themed {
                    Comparison(
                        value = Float.NaN,
                        onValueChange = {},
                        before = { Box(Modifier.size(50.dp)) },
                        after = { Box(Modifier.size(50.dp)) },
                        modifier = Modifier.testTag(TAG),
                    )
                }
            }

            onNodeWithTag(TAG).assert(spoken("Before: 0 %"))
        }
    }

    test("moves the line with the keys, by a large step with shift and to the edges with home and end") {
        val moves = runLoggingComposeUiTest<Int> { log ->
            setContent {
                Themed {
                    var value by remember { mutableFloatStateOf(HALF) }
                    Comparison(
                        value = value,
                        onValueChange = { next ->
                            value = next
                            log(percentOf(next))
                        },
                        before = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        after = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        modifier = Modifier.testTag(TAG),
                    )
                }
            }

            val node = onNodeWithTag(TAG)
            node.requestFocus()
            node.performKeyInput { pressKey(Key.DirectionRight) }
            node.performKeyInput { pressKey(Key.DirectionLeft) }
            node.performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionRight) } }
            node.performKeyInput { pressKey(Key.PageDown) }
            node.performKeyInput { pressKey(Key.MoveEnd) }
            node.performKeyInput { pressKey(Key.MoveHome) }
            node.performKeyInput { pressKey(Key.Spacebar) }
        }

        moves.joinToString(separator = " ") shouldBe "51 50 60 50 100 0"
    }

    test("moves the line where it is pressed and dragged") {
        val moves = runLoggingComposeUiTest<Int> { log ->
            setContent {
                Themed {
                    Comparison(
                        value = HALF,
                        onValueChange = { next -> log(percentOf(next)) },
                        before = { Box(Modifier.size(width = 200.dp, height = 100.dp)) },
                        after = { Box(Modifier.size(width = 200.dp, height = 100.dp)) },
                        modifier = Modifier.testTag(TAG),
                    )
                }
            }

            val node = onNodeWithTag(TAG)
            node.performTouchInput { click(Offset(x = MIDDLE, y = MIDDLE)) }
            node.performTouchInput { swipeRight(startX = MIDDLE, endX = right) }
        }

        moves.first() shouldBe percentOf(QUARTER)
        moves.last() shouldBe percentOf(1f)
    }

    test("follows a hovering pointer only in the hover mode") {
        val moves = runLoggingComposeUiTest<String> { log ->
            setContent {
                Themed {
                    ComparisonMode.entries.forEach { mode ->
                        Comparison(
                            value = HALF,
                            onValueChange = { next -> log("$mode ${percentOf(next)}") },
                            before = { Box(Modifier.size(width = 200.dp, height = 100.dp)) },
                            after = { Box(Modifier.size(width = 200.dp, height = 100.dp)) },
                            modifier = Modifier.testTag(mode.name),
                            mode = mode,
                        )
                    }
                }
            }

            onNodeWithTag(ComparisonMode.Drag.name).performMouseInput { moveTo(Offset(x = MIDDLE, y = MIDDLE)) }
            onNodeWithTag(ComparisonMode.Hover.name).performMouseInput { moveTo(Offset(x = MIDDLE, y = MIDDLE)) }
        }

        moves.distinct() shouldBe listOf("Hover 25")
    }

    test("is a slider to a screen reader") {
        val moves = runLoggingComposeUiTest<Int> { log ->
            setContent {
                Themed {
                    Comparison(
                        value = QUARTER,
                        onValueChange = { next -> log(percentOf(next)) },
                        before = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        after = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        modifier = Modifier.testTag(TAG),
                    )
                }
            }

            val node = onNodeWithTag(TAG)
            node.assertContentDescriptionEquals("Divider between before and after")
            node.assert(spoken("Before: 25 %"))
            val range = ProgressBarRangeInfo(current = QUARTER, range = 0f..1f)
            node.assert(SemanticsMatcher.expectValue(key = SemanticsProperties.ProgressBarRangeInfo, range))
            node.performSemanticsAction(SemanticsActions.SetProgress) { action ->
                action(THREE_QUARTERS) shouldBe true
            }
        }

        moves shouldBe listOf(percentOf(THREE_QUARTERS))
    }

    test("replaces the handle through its slot and tells it when the comparison is active") {
        val states = runLoggingComposeUiTest<Boolean> { log ->
            setContent {
                Themed {
                    Comparison(
                        value = HALF,
                        onValueChange = {},
                        before = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        after = { Box(Modifier.size(width = 200.dp, height = 50.dp)) },
                        modifier = Modifier.testTag(TAG),
                    ) { isActive ->
                        log(isActive)
                        Box(Modifier.size(10.dp).testTag(HANDLE))
                    }
                }
            }

            onNodeWithTag(HANDLE).assertExists()
            onNodeWithTag(TAG).performMouseInput { enter(center) }
            waitForIdle()
        }

        states.first() shouldBe false
        states.last() shouldBe true
    }

    test("draws the default handle in its active colors") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = comparisonStyle().copy(
                        handleActiveContainer = Color.Red,
                        handleBorder = Border(width = Dp.Hairline, color = Color.Red),
                    )
                    ComparisonHandle(isActive = true, modifier = Modifier.testTag(TAG), style = style)
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, 2] shouldBe Color.Red
        }
    }
})
