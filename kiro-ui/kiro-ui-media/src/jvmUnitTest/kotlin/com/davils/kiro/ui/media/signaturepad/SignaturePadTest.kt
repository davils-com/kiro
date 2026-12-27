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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.runLoggingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PAD: String = "Signature"
private const val UNDO: String = "Undo stroke"
private const val CLEAR: String = "Clear signature"
private const val TYPED: String = "Type your name instead"
private const val NAME: String = "Ada Lovelace"
private const val HINT: String = "hint"
private const val LEFT: Float = 0.1f
private const val RIGHT: Float = 0.9f
private const val MIDDLE: Float = 0.5f
private const val BASELINE: Float = 0.72f
private const val QUARTER: Int = 4

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private val line: SignatureStroke =
    SignatureStroke(points = listOf(Offset(x = LEFT, y = MIDDLE), Offset(x = RIGHT, y = MIDDLE)))

@OptIn(ExperimentalTestApi::class)
class SignaturePadTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its lengths, colors and texts from the theme") {
        val style = SignaturePadStyles.Default.resolve(light)

        style.height shouldBe 160.dp
        style.strokeWidth shouldBe light.borders.thick
        style.strokeColor shouldBe light.colors.content.strong
        style.baseline shouldBe BASELINE
        style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
        style.label shouldBe PAD
        style.hint shouldBe "Sign here"
    }

    test("draws a stroke with a drag, says that it is signed and removes it again") {
        val values = runLoggingComposeUiTest<Signature> { log ->
            setContent {
                Themed {
                    var value by remember { mutableStateOf(Signature()) }
                    SignaturePad(
                        value = value,
                        onValueChange = { next ->
                            value = next
                            log(next)
                        },
                        modifier = Modifier.width(300.dp),
                    )
                }
            }

            val pad = onNodeWithContentDescription(PAD)
            pad.assert(spoken("Empty"))
            onNodeWithContentDescription(UNDO).assertIsNotEnabled()
            pad.performTouchInput { swipe(start = centerLeft, end = centerRight) }
            pad.assert(spoken("Signed"))
            pad.performTouchInput { swipe(start = topCenter, end = bottomCenter) }
            onNodeWithContentDescription(UNDO).performClick()
            onNodeWithContentDescription(CLEAR).performClick()
            pad.assert(spoken("Empty"))
        }

        values.map { value -> value.strokes.size }.joinToString(separator = " ") shouldBe "1 2 1 0"
        val points = values.flatMap { value -> value.strokes }.flatMap { stroke -> stroke.points }
        points.all { point -> point.x in 0f..1f && point.y in 0f..1f } shouldBe true
    }

    test("forgets the stroke that is being drawn when it is switched off") {
        var isEnabled by mutableStateOf(true)
        runComposeUiTest {
            setContent {
                Themed {
                    SignaturePad(
                        value = Signature(),
                        onValueChange = {},
                        modifier = Modifier.width(300.dp),
                        enabled = isEnabled,
                        hint = {},
                    )
                }
            }

            val pad = onNodeWithContentDescription(PAD)
            val empty = pad.captureToImage().toPixelMap()
            pad.performTouchInput {
                down(centerLeft)
                moveTo(center)
            }
            waitForIdle()
            (pad.captureToImage().toPixelMap().buffer contentEquals empty.buffer) shouldBe false
            isEnabled = false
            waitForIdle()
            isEnabled = true
            waitForIdle()
            (pad.captureToImage().toPixelMap().buffer contentEquals empty.buffer) shouldBe true
        }
    }

    test("takes a tap as a dot, such as the one of an i") {
        val values = runLoggingComposeUiTest<Signature> { log ->
            setContent {
                Themed { SignaturePad(value = Signature(), onValueChange = log, modifier = Modifier.width(300.dp)) }
            }

            onNodeWithContentDescription(PAD).performTouchInput { click(center) }
        }

        val strokes = values.single().strokes
        strokes.single().points.size shouldBe 1
    }

    test("takes a typed name instead of the strokes and shows it on the line") {
        val values = runLoggingComposeUiTest<Signature> { log ->
            setContent {
                Themed {
                    var value by remember { mutableStateOf(Signature(strokes = listOf(line))) }
                    SignaturePad(
                        value = value,
                        onValueChange = { next ->
                            value = next
                            log(next)
                        },
                    )
                }
            }

            onNodeWithContentDescription(TYPED).performTextInput(NAME)
            onAllNodesWithText(NAME).assertCountEquals(2)
            onNodeWithContentDescription(PAD).assert(spoken("Signed"))
        }

        values.last().typedName shouldBe NAME
        values.last().strokes shouldBe emptyList()
    }

    test("draws the strokes of its value in a changed style") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = signaturePadStyle().copy(
                        strokeColor = Color.Red,
                        strokeWidth = 6.dp,
                        container = Color.Blue,
                    )
                    SignaturePad(
                        value = Signature(strokes = listOf(line)),
                        onValueChange = {},
                        modifier = Modifier.width(300.dp).testTag(TAG),
                        style = style,
                    )
                }
            }

            val image = onNodeWithContentDescription(PAD).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Red
            pixels[pixels.width / 2, pixels.height / QUARTER] shouldBe Color.Blue
        }
    }

    test("takes nothing while it is disabled") {
        val values = runLoggingComposeUiTest<Signature> { log ->
            setContent {
                Themed { SignaturePad(value = Signature(strokes = listOf(line)), onValueChange = log, enabled = false) }
            }

            onNodeWithContentDescription(PAD).performTouchInput { swipe(start = centerLeft, end = centerRight) }
            onNodeWithContentDescription(UNDO).assertIsNotEnabled()
            onNodeWithContentDescription(CLEAR).assertIsNotEnabled()
        }

        values shouldBe emptyList()
    }

    test("replaces the hint through its slot") {
        runComposeUiTest {
            setContent {
                Themed { SignaturePad(value = Signature(), onValueChange = {}) { Box(Modifier.testTag(HINT)) } }
            }

            onNodeWithTag(HINT).assertExists()
            onNodeWithContentDescription(TYPED).assertIsEnabled()
        }
    }
})
