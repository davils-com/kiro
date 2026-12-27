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

package com.davils.kiro.ui.components.inputotp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.seconds

private val FIRST_HALF: IntRange = 0..2
private val SECOND_HALF: IntRange = 3..5

private const val CODE: String = "123456"
private const val SLOT: Int = 31
private const val LAST_TYPED: Int = SLOT * 3
private const val NEXT: Int = SLOT * 4
private const val RING: Int = 2

@Composable
private fun Code(initial: String, record: (String) -> Unit) {
    var value by remember { mutableStateOf(initial) }
    InputOtp(
        value = value,
        onValueChange = { typed ->
            value = typed
            record(typed)
        },
        length = 6,
        modifier = Modifier.testTag(TAG),
    )
}

@OptIn(ExperimentalTestApi::class)
class InputOtpTest : FunSpec({
    context("styles") {
        test("tint the fill and draw the border of the slots in dark mode") {
            val dark = Theme.dark()
            val colors = InputOtpStyles.Default.resolve(dark).colors

            colors.container.default shouldBe dark.inputTint(1f)
            colors.border.default shouldBe dark.colors.stroke.field
        }

        test("are size-8 slots joined into rounded-lg groups with a blinking caret") {
            val light = Theme.light()
            val style = InputOtpStyles.Default.resolve(light)

            style.slotSize shouldBe light.sizes.md.height
            style.radius shouldBe light.radii.lg
            style.gap shouldBe light.spacing(steps = 2f)
            style.separatorSize shouldBe light.sizes.md.icon
            style.caret.width shouldBe light.borders.thin
            style.caret.height shouldBe light.spacing(steps = 4f)
            style.colors.border.default shouldBe light.colors.stroke.field
            style.invalidRing shouldBe light.colors.status.critical.content
                .copy(alpha = 0.2f)
            style.caret.period shouldBe 1.seconds
            val still = InputOtpStyles.Default.resolve(reducedMotion)
            still.caret.period shouldBe null
        }

        test("follow the density of the theme") {
            val compact = Theme.light().copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            InputOtpStyles.Default.resolve(compact).slotSize shouldBe compact.sizes.md.height
        }
    }

    context("input otp") {
        test("fills its slots and stops at the length") {
            val code = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        var value by remember { mutableStateOf("") }
                        InputOtp(
                            value = value,
                            onValueChange = { typed ->
                                value = typed
                                record(typed)
                            },
                            length = 6,
                            modifier = Modifier.testTag(TAG),
                        ) {
                            group(FIRST_HALF)
                            separator()
                            group(SECOND_HALF)
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(32.dp)
                node.performClick()
                waitForIdle()
                node.performTextInput("1234567")
                onNodeWithText("4").assertExists()
            }

            code shouldBe CODE
        }

        test("shows a steady caret without motion and can be disabled and invalid") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        InputOtp(
                            value = "1",
                            onValueChange = {},
                            length = 4,
                            modifier = Modifier.testTag(TAG),
                            isInvalid = true,
                        )
                        InputOtp(value = "", onValueChange = {}, length = 4, enabled = false)
                    }
                }

                onNodeWithTag(TAG).performClick()
                onNodeWithText("1").assertExists()
            }
        }

        listOf<Pair<String, SemanticsNodeInteraction.() -> Unit>>(
            "mouse" to { performMouseInput { click(Offset(x = 4f, y = 4f)) } },
            "finger" to { performTouchInput { click(Offset(x = 4f, y = 4f)) } },
        ).forEach { (name, press) ->
            test("goes on at the end of the code after a click with the $name on the first slot") {
                val code = runRecordingComposeUiTest(initial = "1234") { record ->
                    setContent { Themed { Code(initial = "1234", record = record) } }

                    val node = onNodeWithTag(TAG)
                    node.press()
                    waitForIdle()
                    node.performTextInput("56")
                    waitForIdle()
                    node.press()
                    waitForIdle()
                    node.performKeyInput { pressKey(Key.Backspace) }
                }

                code shouldBe "12345"
            }
        }

        test("lights the slot the cursor is on") {
            runComposeUiTest {
                setContent { Themed { Code(initial = "123", record = {}) } }

                val node = onNodeWithTag(TAG)
                node.performClick()
                waitForIdle()
                node.performKeyInput {
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionLeft)
                }
                waitForIdle()
                val image = onNodeWithTag(TAG).captureToImage()
                val ring = image.toPixelMap()
                val middle = ring.height / 2
                ring[SLOT - RING, middle] shouldNotBe ring[LAST_TYPED - RING, middle]
                ring[NEXT - RING, middle] shouldBe ring[LAST_TYPED - RING, middle]
            }
        }

        test("shows its slots from left to right in a language that is written from right to left") {
            runComposeUiTest {
                setContent { RightToLeft { Code(initial = CODE, record = {}) } }

                val places = CODE.map { sign ->
                    val slot = onNodeWithText("$sign", useUnmergedTree = true)
                    slot.fetchSemanticsNode().positionInRoot.x
                }

                places shouldBe places.sorted()
            }
        }
    }
})
