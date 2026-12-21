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

package com.davils.kiro.ui.components.dial

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MIDDLE: Float = 48f
private const val TOP: Float = 6f
private const val FAR: Float = 90f
private const val GAP_END: Float = 60f
private const val GAP_START: Float = 36f
private const val HALF: Float = 50f
private const val STEPS: Int = 99
private const val CENTER: Int = 48
private const val ARC_ROW: Int = 15
private const val LEFT_ARC: Int = 15
private const val RIGHT_ARC: Int = 80
private const val BELOW: Int = 94
private const val START: Float = 180f
private const val SWEEP: Float = 180f

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private fun ranged(info: ProgressBarRangeInfo): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.ProgressBarRangeInfo, expectedValue = info)

@OptIn(ExperimentalTestApi::class)
class CircularSliderTest : FunSpec({
    val light = Theme.light()
    val styles = CircularSliderStyles.Default

    context("styles") {
        test("derive the knob from the tokens of the theme") {
            val style = styles.resolve(light, DialSize.Default)

            style.size shouldBe light.spacing(steps = 24f)
            styles.resolve(light, DialSize.Sm).size shouldBe light.spacing(steps = 16f)
            styles.resolve(light, DialSize.Lg).size shouldBe light.spacing(steps = 32f)
            style.trackThickness shouldBe light.spacing(steps = 2f)
            style.trackColor shouldBe light.colors.fill.soft
            style.rangeColor shouldBe light.colors.accent.solid
            style.thumbSize shouldBe light.spacing(steps = 4f)
            style.thumbColor shouldBe light.colors.knob
            style.thumbBorder.color shouldBe light.colors.stroke.focus
            style.valueStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            styles.resolve(light, DialSize.Lg).valueStyle.fontSize shouldBe light.typography.scale.lg.fontSize
        }

        test("write the value as a number") {
            styles.resolve(light, DialSize.Default).valueText(HALF) shouldBe "50"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("scale") {
        test("is a value with a copy") {
            val scale = CircularSliderScale(range = 16f..28f, step = 0.5f)

            (scale.copy() == scale) shouldBe true
            (scale.copy(step = 1f) == scale) shouldBe false
            scale.toString() shouldBe "CircularSliderScale(range=16.0..28.0, step=0.5)"
        }
    }

    context("circular slider") {
        test("says its value as a slider and shows it in the centre") {
            runComposeUiTest {
                setContent {
                    Themed { CircularSlider(value = HALF, onValueChange = {}, modifier = Modifier.testTag(TAG)) }
                }

                val node = onNodeWithTag(TAG)
                node.assert(spoken("50"))
                node.assert(ranged(ProgressBarRangeInfo(current = HALF, range = 0f..100f, steps = STEPS)))
                node.assertWidthIsEqualTo(light.spacing(steps = 24f))
            }
        }

        test("follows the pointer, stays at the end it passed and commits when the pointer is released") {
            val events = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        var level by remember { mutableFloatStateOf(0f) }
                        CircularSlider(
                            value = level,
                            onValueChange = { next ->
                                level = next
                                log("change $next")
                            },
                            modifier = Modifier.testTag(TAG),
                            onValueCommit = { next -> log("commit $next") },
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performTouchInput { click(Offset(x = MIDDLE, y = TOP)) }
                node.assert(spoken("50"))
                node.performTouchInput {
                    down(Offset(x = FAR, y = MIDDLE))
                    moveTo(Offset(x = GAP_END, y = FAR))
                    moveTo(Offset(x = GAP_START, y = FAR))
                    up()
                }
                node.assert(spoken("100"))
            }

            events.joinToString(separator = ", ") shouldBe
                "change 50.0, commit 50.0, change 83.0, change 100.0, commit 100.0"
        }

        test("changes the value with the keys in the steps of its scale") {
            val values = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        var degrees by remember { mutableFloatStateOf(20f) }
                        CircularSlider(
                            value = degrees,
                            onValueChange = { next ->
                                degrees = next
                                log(next)
                            },
                            modifier = Modifier.testTag(TAG),
                            scale = CircularSliderScale(range = 16f..28f, step = 0.5f),
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.requestFocus()
                node.performKeyInput {
                    pressKey(Key.DirectionRight)
                    pressKey(Key.DirectionDown)
                    withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionUp) }
                    pressKey(Key.PageDown)
                    pressKey(Key.MoveEnd)
                    pressKey(Key.DirectionRight)
                    pressKey(Key.MoveHome)
                }
            }

            values.joinToString(separator = " ") shouldBe "20.5 20.0 25.0 20.0 28.0 16.0"
        }

        test("changes nothing while it is disabled") {
            val values = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        CircularSlider(
                            value = HALF,
                            onValueChange = log,
                            modifier = Modifier.testTag(TAG),
                            enabled = false,
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertIsNotEnabled()
                node.performTouchInput { click(Offset(x = FAR, y = MIDDLE)) }
            }

            values shouldBe emptyList()
        }

        test("draws a changed style: colors, angles and thumb") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = circularSliderStyle().copy(
                            trackColor = Color.Blue,
                            rangeColor = Color.Red,
                            cap = StrokeCap.Butt,
                            startAngle = START,
                            sweepAngle = SWEEP,
                            thumbSize = 4.dp,
                            trackThickness = 4.dp,
                        )
                        CircularSlider(
                            value = HALF,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            style = changed,
                            content = {},
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                val pixels = node.captureToImage().toPixelMap()
                pixels[LEFT_ARC, ARC_ROW] shouldBe Color.Red
                pixels[RIGHT_ARC, ARC_ROW] shouldBe Color.Blue
                pixels[CENTER, CENTER].alpha shouldBe 0f
                pixels[CENTER, BELOW].alpha shouldBe 0f
            }
        }

        test("takes another centre, which a screen reader does not read") {
            val composed = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        CircularSlider(
                            value = HALF,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            style = circularSliderStyle(DialSize.Sm),
                            content = {
                                SideEffect(count)
                                Text(text = "Half")
                            },
                        )
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(light.spacing(steps = 16f))
                onNodeWithText("Half").assertDoesNotExist()
            }

            composed shouldBe 1
        }
    }
})
