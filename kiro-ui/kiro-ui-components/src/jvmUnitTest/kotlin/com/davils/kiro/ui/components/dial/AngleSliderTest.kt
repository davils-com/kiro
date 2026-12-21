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
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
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
import androidx.compose.ui.test.performSemanticsAction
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
private const val NEAR: Float = 6f
private const val FAR: Float = 90f
private const val THUMB_ROW: Int = 7
private const val TICK_ROW: Int = 16
private const val CENTER: Int = 48
private const val QUARTER: Float = 90f
private const val LAST: Float = 359f
private const val STEPS: Int = 358
private const val TICKS: Int = 12
private const val TARGET: Float = 200.4f

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private fun ranged(info: ProgressBarRangeInfo): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.ProgressBarRangeInfo, expectedValue = info)

@OptIn(ExperimentalTestApi::class)
class AngleSliderTest : FunSpec({
    val light = Theme.light()
    val styles = AngleSliderStyles.Default

    context("styles") {
        test("derive the dial from the tokens of the theme") {
            val style = styles.resolve(light, DialSize.Default)

            style.size shouldBe light.spacing(steps = 24f)
            styles.resolve(light, DialSize.Sm).size shouldBe light.spacing(steps = 16f)
            styles.resolve(light, DialSize.Lg).size shouldBe light.spacing(steps = 32f)
            style.trackThickness shouldBe light.borders.thick
            style.trackColor shouldBe light.colors.stroke.default
            style.thumbSize shouldBe light.spacing(steps = 3.5f)
            style.thumbColor shouldBe light.colors.accent.solid
            style.ring.width shouldBe light.focusRing.width
            style.tickCount shouldBe 0
            style.valueColor shouldBe light.colors.content.strong
            style.valueStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("write the angle in degrees") {
            styles.resolve(light, DialSize.Default).valueText(QUARTER) shouldBe "90°"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("angle slider") {
        test("says its angle as a slider and shows it in the centre") {
            runComposeUiTest {
                setContent {
                    Themed { AngleSlider(value = QUARTER, onValueChange = {}, modifier = Modifier.testTag(TAG)) }
                }

                val node = onNodeWithTag(TAG)
                node.assert(spoken("90°"))
                node.assert(ranged(ProgressBarRangeInfo(current = QUARTER, range = 0f..LAST, steps = STEPS)))
                node.assertWidthIsEqualTo(light.spacing(steps = 24f))
            }
        }

        test("turns to the angle under the pointer and commits when the pointer is released") {
            val events = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        var angle by remember { mutableFloatStateOf(0f) }
                        AngleSlider(
                            value = angle,
                            onValueChange = { next ->
                                angle = next
                                log("change $next")
                            },
                            modifier = Modifier.testTag(TAG),
                            onValueCommit = { next -> log("commit $next") },
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performTouchInput { click(Offset(x = FAR, y = MIDDLE)) }
                node.assert(spoken("90°"))
                node.performTouchInput {
                    down(Offset(x = MIDDLE, y = FAR))
                    moveTo(Offset(x = NEAR, y = MIDDLE))
                    up()
                }
                node.assert(spoken("270°"))
            }

            events.joinToString(separator = ", ") shouldBe
                "change 90.0, commit 90.0, change 180.0, change 270.0, commit 270.0"
        }

        test("turns with the keys, by ten steps with Shift and the Page keys, and goes around") {
            val angles = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        var angle by remember { mutableFloatStateOf(QUARTER) }
                        AngleSlider(
                            value = angle,
                            onValueChange = { next ->
                                angle = next
                                log(next)
                            },
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.requestFocus()
                node.performKeyInput {
                    pressKey(Key.DirectionRight)
                    pressKey(Key.DirectionUp)
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionDown)
                    withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionRight) }
                    pressKey(Key.PageUp)
                    pressKey(Key.PageDown)
                    pressKey(Key.MoveEnd)
                    pressKey(Key.DirectionRight)
                    pressKey(Key.MoveHome)
                    pressKey(Key.A)
                }
            }

            angles.joinToString(separator = " ") shouldBe "91.0 92.0 91.0 90.0 100.0 110.0 100.0 359.0 0.0"
        }

        test("takes a value from a screen reader onto a step") {
            val angles = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        AngleSlider(
                            value = 0f,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            onValueCommit = log,
                            step = 15f,
                        )
                    }
                }

                onNodeWithTag(TAG).performSemanticsAction(SemanticsActions.SetProgress) { set ->
                    val _ = set(TARGET)
                }
            }

            angles.joinToString(separator = " ") shouldBe "195.0"
        }

        test("changes nothing while it is disabled") {
            val angles = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        AngleSlider(
                            value = QUARTER,
                            onValueChange = log,
                            modifier = Modifier.testTag(TAG),
                            enabled = false,
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertIsNotEnabled()
                node.performTouchInput { click(Offset(x = MIDDLE, y = FAR)) }
            }

            angles shouldBe emptyList()
        }

        test("draws a changed style: size, thumb and tick marks") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = angleSliderStyle().copy(
                            thumbColor = Color.Red,
                            thumbBorder = angleSliderStyle().thumbBorder.copy(color = Color.Red),
                            tickCount = TICKS,
                            tickColor = Color.Blue,
                            tickThickness = 2.dp,
                        )
                        AngleSlider(
                            value = 0f,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            style = changed,
                            content = {},
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                val pixels = node.captureToImage().toPixelMap()
                pixels[CENTER, THUMB_ROW] shouldBe Color.Red
                pixels[CENTER, TICK_ROW] shouldBe Color.Blue
                pixels[CENTER, CENTER].alpha shouldBe 0f
            }
        }

        test("takes another centre, which a screen reader does not read") {
            val composed = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        AngleSlider(
                            value = QUARTER,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            style = angleSliderStyle(DialSize.Lg),
                            content = {
                                SideEffect(count)
                                Text(text = "East")
                            },
                        )
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(light.spacing(steps = 32f))
                onNodeWithText("East").assertDoesNotExist()
            }

            composed shouldBe 1
        }
    }
})
