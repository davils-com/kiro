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

package com.davils.kiro.ui.components.rating

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Heart
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Star
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FOURTH_STAR: Float = 81f
private const val FOURTH_STAR_START: Float = 70f
private const val MIDDLE: Float = 10f
private const val SCORE: Float = 3f
private const val HALF_SCORE: Float = 2.5f
private const val MAX: Int = 5
private const val ROW: Int = 22
private const val FIRST_HEART: Int = 20
private const val SECOND_HEART: Int = 60
private const val FILLED_HALF: Int = 14
private const val EMPTY_HALF: Int = 26

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

@OptIn(ExperimentalTestApi::class)
class RatingTest : FunSpec({
    val light = Theme.light()
    val styles = RatingStyles.Default

    context("styles") {
        test("size the stars in steps of the spacing and fill the star of Lucide") {
            val style = styles.resolve(light, RatingSize.Default)

            style.size shouldBe 20.dp
            styles.resolve(light, RatingSize.Sm).size shouldBe 16.dp
            styles.resolve(light, RatingSize.Lg).size shouldBe 24.dp
            style.gap shouldBe 2.dp
            style.icon shouldBe Lucide.Star
            style.filledIcon.paths.all { path -> path.isFilled } shouldBe true
            style.filledColor shouldBe light.colors.rating.fill
            style.filledOutlineColor shouldBe light.colors.rating.outline
            style.emptyColor shouldBe light.colors.stroke.strong
        }

        test("speak the score in English for a theme without a language") {
            val style = styles.resolve(light, RatingSize.Default)

            style.label(SCORE, MAX) shouldBe "3 of 5 stars"
            style.label(HALF_SCORE, MAX) shouldBe "2.5 of 5 stars"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("rating") {
        test("says its score and gives the star that is pressed") {
            val scores = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        var score by remember { mutableFloatStateOf(2f) }
                        Rating(
                            value = score,
                            onValueChange = { next ->
                                score = next
                                log(next)
                            },
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assert(spoken("2 of 5 stars"))
                node.assertWidthIsEqualTo(108.dp)
                node.performTouchInput { click(Offset(x = FOURTH_STAR, y = MIDDLE)) }
                node.assert(spoken("4 of 5 stars"))
                node.performTouchInput { click(Offset(x = FOURTH_STAR, y = MIDDLE)) }
                node.assert(spoken("0 of 5 stars"))
            }

            scores.joinToString(separator = " ") shouldBe "4.0 0.0"
        }

        test("gives half a star on the first half of a star and keeps a score that cannot be cleared") {
            val scores = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        var score by remember { mutableFloatStateOf(0f) }
                        Rating(
                            value = score,
                            onValueChange = { next ->
                                score = next
                                log(next)
                            },
                            modifier = Modifier.testTag(TAG),
                            isHalfAllowed = true,
                            isClearable = false,
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performTouchInput { click(Offset(x = FOURTH_STAR_START, y = MIDDLE)) }
                node.performTouchInput { click(Offset(x = FOURTH_STAR_START, y = MIDDLE)) }
                node.assert(spoken("3.5 of 5 stars"))
            }

            scores.joinToString(separator = " ") shouldBe "3.5 3.5"
        }

        test("changes the score with the keys") {
            val scores = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        var score by remember { mutableFloatStateOf(3f) }
                        Rating(
                            value = score,
                            onValueChange = { next ->
                                score = next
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
                    pressKey(Key.MoveHome)
                    pressKey(Key.MoveEnd)
                    pressKey(Key.A)
                }
            }

            scores.joinToString(separator = " ") shouldBe "4.0 5.0 4.0 3.0 0.0 5.0"
        }

        test("changes nothing while it is disabled") {
            val scores = runLoggingComposeUiTest<Float> { log ->
                setContent {
                    Themed {
                        Rating(value = 1f, onValueChange = log, modifier = Modifier.testTag(TAG), enabled = false)
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertIsNotEnabled()
                node.performTouchInput { click(Offset(x = FOURTH_STAR, y = MIDDLE)) }
            }

            scores shouldBe emptyList()
        }

        test("shows its own score again when it is disabled under the pointer") {
            runComposeUiTest {
                var isEnabled by mutableStateOf(true)
                setContent {
                    Themed {
                        val plain = ratingStyle(RatingSize.Default)
                        val changed = plain.copy(size = 40.dp, gap = 0.dp, filledColor = Color.Red, disabledAlpha = 1f)
                        Rating(
                            value = 0f,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            max = 2,
                            enabled = isEnabled,
                            style = changed,
                        )
                    }
                }
                val node = onNodeWithTag(TAG)
                node.performMouseInput { moveTo(Offset(x = FIRST_HEART.toFloat(), y = MIDDLE)) }
                node.captureToImage().toPixelMap()[FIRST_HEART, ROW] shouldBe Color.Red

                isEnabled = false
                waitForIdle()

                node.captureToImage().toPixelMap()[FIRST_HEART, ROW].alpha shouldBe 0f
            }
        }

        test("draws a changed style: icon, size and colors") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val heart = Lucide.Heart
                        val changed = ratingStyle(RatingSize.Default).copy(
                            icon = heart,
                            filledIcon = heart.copy(paths = heart.paths.map { path -> path.copy(isFilled = true) }),
                            size = 40.dp,
                            gap = 0.dp,
                            filledColor = Color.Red,
                            emptyColor = Color.Blue,
                        )
                        Rating(
                            value = 1f,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            max = 2,
                            style = changed,
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertWidthIsEqualTo(80.dp)
                val pixels = node.captureToImage().toPixelMap()
                pixels[FIRST_HEART, ROW] shouldBe Color.Red
                pixels[SECOND_HEART, ROW].alpha shouldBe 0f
            }
        }
    }

    context("rating display") {
        test("is one picture named by its score and fills a star in part") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = ratingStyle(RatingSize.Default)
                            .copy(size = 40.dp, gap = 0.dp, filledColor = Color.Red)
                        RatingDisplay(value = 0.5f, modifier = Modifier.testTag(TAG), max = 1, style = changed)
                    }
                }

                onNodeWithContentDescription("0.5 of 1 stars").assertExists()
                val pixelsNode = onNodeWithTag(TAG)
                val pixels = pixelsNode.captureToImage().toPixelMap()
                pixels[FILLED_HALF, ROW] shouldBe Color.Red
                pixels[EMPTY_HALF, ROW].alpha shouldBe 0f
            }
        }
    }
})
