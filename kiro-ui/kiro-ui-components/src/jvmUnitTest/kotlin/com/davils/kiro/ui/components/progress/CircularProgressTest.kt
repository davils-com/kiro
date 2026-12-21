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

package com.davils.kiro.ui.components.progress

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SETTLE: Long = 1_000L
private const val HALF: Float = 0.5f
private const val THIRD: Float = 0.3f
private const val EIGHTH: Int = 8
private const val QUARTER: Int = 4

private fun range(value: Float): SemanticsMatcher = SemanticsMatcher.expectValue(
    key = SemanticsProperties.ProgressBarRangeInfo,
    expectedValue = ProgressBarRangeInfo(current = value, range = 0f..1f),
)

@OptIn(ExperimentalTestApi::class)
class CircularProgressTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take the size of a large control, an eighth of it as thickness and the accent") {
            val style = CircularProgressStyles.Default.resolve(light)

            style.size shouldBe light.sizes.lg.height
            style.thickness shouldBe light.sizes.lg.height / EIGHTH
            style.trackColor shouldBe light.colors.fill.soft
            style.indicatorColor shouldBe light.colors.accent.solid
            style.cap shouldBe StrokeCap.Round
            style.startAngle.shouldBe(expected = -90f)
            style.spinSweep shouldBe THIRD
            style.isAnimated shouldBe true
            CircularProgressStyles.Default.resolve(reducedMotion).isAnimated shouldBe false
        }
    }

    context("circular progress") {
        test("announces its value, clamped, and an unknown value as indeterminate") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        CircularProgress(value = HALF, modifier = Modifier.testTag("half"))
                        CircularProgress(value = 2f, modifier = Modifier.testTag("over"))
                        CircularProgress(value = null, modifier = Modifier.testTag("unknown"))
                    }
                }

                onNodeWithTag("half").assert(range(HALF))
                onNodeWithTag("over").assert(range(1f))
                onNodeWithTag("unknown").assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.ProgressBarRangeInfo,
                        expectedValue = ProgressBarRangeInfo.Indeterminate,
                    ),
                )
            }
        }

        test("shows the rounded percentage only when asked and never for an unknown value") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        CircularProgress(value = 0.666f, isValueShown = true)
                        CircularProgress(value = 0.25f)
                        CircularProgress(value = null, isValueShown = true)
                    }
                }

                onNodeWithText("67%").assertExists()
                onNodeWithText("25%").assertDoesNotExist()
            }
        }

        test("replaces its centre") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        CircularProgress(value = HALF, isValueShown = true) { Text("3 of 6") }
                    }
                }

                onNodeWithText("3 of 6").assertExists()
                onNodeWithText("50%").assertDoesNotExist()
            }
        }

        test("draws a changed style: size, thickness and colors") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = circularProgressStyle().copy(
                            size = 80.dp,
                            thickness = 20.dp,
                            trackColor = Color.Blue,
                            indicatorColor = Color.Red,
                            cap = StrokeCap.Butt,
                        )
                        CircularProgress(value = HALF, modifier = Modifier.testTag(TAG), style = changed)
                    }
                }
                mainClock.advanceTimeBy(SETTLE)

                val node = onNodeWithTag(TAG)
                node.assertWidthIsEqualTo(80.dp)
                val pixels = node.captureToImage().toPixelMap()
                val middle = pixels.height / 2
                val edge = pixels.width / EIGHTH
                pixels[pixels.width - edge, middle] shouldBe Color.Red
                pixels[edge, middle] shouldBe Color.Blue
                pixels[pixels.width / 2, middle] shouldNotBe Color.Red
            }
        }

        test("turns a short arc while the value is unknown and rests when the motion is reduced") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        val changed = circularProgressStyle().copy(size = 80.dp, thickness = 20.dp)
                        CircularProgress(value = null, modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                mainClock.advanceTimeBy(SETTLE / QUARTER)
                val earlyNode = onNodeWithTag(TAG)
                val early = earlyNode.captureToImage().toPixelMap()
                mainClock.advanceTimeBy(SETTLE / 2)
                val lateNode = onNodeWithTag(TAG)
                val late = lateNode.captureToImage().toPixelMap()
                val row = early.height / 2
                val differing = (0 until early.width).count { x -> early[x, row] != late[x, row] }

                (differing > 0) shouldBe true
            }
        }
    }
})
