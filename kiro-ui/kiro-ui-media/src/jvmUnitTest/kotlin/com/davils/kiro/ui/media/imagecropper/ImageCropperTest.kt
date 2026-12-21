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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.SizedPainter
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.picture
import com.davils.kiro.ui.media.fixture.runLoggingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.math.roundToInt

private const val AREA: String = "Crop area"
private const val PERCENT: Float = 100f
private const val QUARTER: Float = 0.25f
private const val THREE_QUARTERS: Float = 0.75f
private const val EIGHTH: Int = 8
private const val LEFT: Int = 1
private const val TOP: Int = 2
private const val WIDTH: Int = 3
private const val HEIGHT: Int = 4

private val middle: Rect = Rect(left = QUARTER, top = QUARTER, right = THREE_QUARTERS, bottom = THREE_QUARTERS)

private fun Rect.text(): String =
    listOf(left, top, right, bottom).joinToString(separator = " ") { edge -> (edge * PERCENT).roundToInt().toString() }

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

@Composable
private fun Cropping(log: (Rect) -> Unit) {
    Themed {
        var value by remember { mutableStateOf(middle) }
        ImageCropper(
            painter = picture(),
            value = value,
            onValueChange = { next ->
                value = next
                log(next)
            },
            modifier = Modifier.size(200.dp),
        )
    }
}

@OptIn(ExperimentalTestApi::class)
class ImageCropperTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its lengths, colors, steps and texts from the theme") {
        val style = ImageCropperStyles.Default.resolve(light)

        style.minSize shouldBe 32.dp
        style.handleSize shouldBe 12.dp
        style.touchSize shouldBe light.sizes.md.height
        style.frame shouldBe Border(width = light.borders.thin, color = light.colors.knob)
        style.scrim.copy(alpha = 1f) shouldBe light.colors.scrim
        style.scrim.alpha shouldBeLessThan 1f
        style.guides shouldBe 2
        style.label shouldBe AREA
        style.valueText(LEFT, TOP, WIDTH, HEIGHT) shouldBe "Left 1 %, top 2 %, width 3 %, height 4 %"
    }

    test("moves and resizes the crop area with the keyboard") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent {
                Themed {
                    var value by remember { mutableStateOf(middle) }
                    ImageCropper(
                        painter = picture(),
                        value = value,
                        onValueChange = { next ->
                            value = next
                            log(next)
                        },
                        modifier = Modifier.size(200.dp),
                    )
                }
            }

            val area = onNodeWithContentDescription(AREA)
            area.assert(spoken("Left 25 %, top 25 %, width 50 %, height 50 %"))
            area.requestFocus()
            area.performKeyInput {
                pressKey(Key.DirectionRight)
                withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionDown) }
                withKeyDown(Key.ShiftLeft) { pressKey(Key.Minus) }
                pressKey(Key.A)
            }
            area.assert(spoken("Left 31 %, top 40 %, width 40 %, height 40 %"))
        }

        values.joinToString(separator = ", ") { value -> value.text() } shouldBe "26 25 76 75, 26 35 76 85, 31 40 71 80"
    }

    test("moves the crop area with a drag inside it and keeps its size") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent { Cropping(log = log) }

            val area = onNodeWithContentDescription(AREA)
            area.performTouchInput { swipe(start = center, end = center + Offset(x = width * QUARTER, y = 0f)) }
            area.performTouchInput { swipe(start = Offset(x = 1f, y = 1f), end = center) }
        }

        val last = values.last()
        (last.left in QUARTER..THREE_QUARTERS) shouldBe true
        last.copy(left = 0f, right = last.width).text() shouldBe "0 25 50 75"
    }

    test("resizes the crop area with a drag at a corner") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent { Cropping(log = log) }

            onNodeWithContentDescription(AREA).performTouchInput {
                swipe(start = Offset(x = width * THREE_QUARTERS, y = height * THREE_QUARTERS), end = bottomRight)
            }
        }

        values.last().text() shouldBe "25 25 100 100"
    }

    test("offers the moves and the resizes as actions to a screen reader") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent {
                Themed {
                    val size = Modifier.size(200.dp)
                    ImageCropper(painter = picture(), value = middle, onValueChange = log, modifier = size)
                }
            }

            val node = onNodeWithContentDescription(AREA).fetchSemanticsNode()
            val actions = node.config[SemanticsActions.CustomActions]
            actions.joinToString(separator = ", ") { action -> action.label } shouldBe
                "Move left, Move right, Move up, Move down, Enlarge, Reduce"
            actions.forEach { action -> action.action() shouldBe true }
        }

        values.joinToString(separator = ", ") { value -> value.text() } shouldBe
            "24 25 74 75, 26 25 76 75, 25 24 75 74, 25 26 75 76, 25 25 76 76, 26 26 75 75"
    }

    test("shows and changes the crop area in an aspect ratio of the picture") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent {
                Themed {
                    val wide = SizedPainter(color = Color.Red, intrinsicSize = Size(width = 2f, height = 1f))
                    ImageCropper(
                        painter = wide,
                        value = middle,
                        onValueChange = log,
                        modifier = Modifier.size(200.dp),
                        aspectRatio = 1f,
                    )
                }
            }

            val area = onNodeWithContentDescription(AREA)
            area.assert(spoken("Left 38 %, top 25 %, width 25 %, height 50 %"))
            area.requestFocus()
            area.performKeyInput { pressKey(Key.DirectionLeft) }
        }

        values.single().text() shouldBe "37 25 62 75"
    }

    test("takes nothing while it is disabled") {
        val values = runLoggingComposeUiTest<Rect> { log ->
            setContent {
                Themed {
                    ImageCropper(
                        painter = picture(),
                        value = middle,
                        onValueChange = log,
                        modifier = Modifier.size(200.dp),
                        enabled = false,
                    )
                }
            }

            val area = onNodeWithContentDescription(AREA)
            area.performTouchInput { swipe(start = center, end = centerRight) }
            area.performKeyInput { pressKey(Key.DirectionRight) }
            val config = area.fetchSemanticsNode().config
            config.getOrElse(SemanticsActions.CustomActions) { emptyList() } shouldBe emptyList()
        }

        values shouldBe emptyList()
    }

    test("covers the picture outside the crop area with the scrim of the style") {
        runComposeUiTest {
            setContent {
                Themed {
                    ImageCropper(
                        painter = SizedPainter(color = Color.Red, intrinsicSize = Size(width = 1f, height = 1f)),
                        value = middle,
                        onValueChange = {},
                        modifier = Modifier.size(200.dp).testTag(TAG),
                        style = imageCropperStyle().copy(scrim = Color.Blue, guides = 0),
                    )
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2 + 1] shouldBe Color.Red
            pixels[pixels.width / EIGHTH, pixels.height / EIGHTH] shouldBe Color.Blue
        }
    }
})
