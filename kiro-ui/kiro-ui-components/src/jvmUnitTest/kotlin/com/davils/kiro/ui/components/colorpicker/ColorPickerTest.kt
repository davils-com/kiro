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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val PURE_RED: String = "#FF0000"
private const val UNREADABLE: String = "zz"

private const val AREA: String = "Saturation and brightness"
private const val HUE: String = "Hue"
private const val ALPHA: String = "Opacity"
private const val HEX: String = "Hex color"
private const val RED: String = "Color #FF0000"
private const val GREEN: String = "Color #00FF00"
private const val BLUE: String = "Color #0000FF"
private const val CENTER_X: Float = 120f
private const val CENTER_Y: Float = 80f
private const val TRACK_Y: Float = 12f
private const val EDGE: Float = 236f
private const val CORNER_X: Int = 232
private const val CORNER_Y: Int = 6
private const val BOTTOM_X: Int = 120
private const val BOTTOM_Y: Int = 156
private const val CHECKER_X: Int = 14
private const val CHECKER_Y: Int = 180
private const val STRONG: Float = 0.8f
private const val WEAK: Float = 0.2f
private const val HEX_RADIX: Int = 16
private const val SATURATION: Float = 0.4f
private const val BRIGHTNESS: Float = 0.8f
private const val BLUE_HUE: Float = 210f
private const val HALF: Float = 0.5f
private const val RED_TEXT: String = "#FF0000"
private const val TURN: Int = 210
private const val STRENGTH: Int = 44
private const val LIGHTNESS: Int = 64
private const val WHOLE: Int = 100
private const val KEY_COMMITS: Int = 6

private val swatches: List<Color> = listOf(Color.Red, Color.Green, Color.Blue)

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private fun hexOf(color: Color): String {
    val bits = color.toArgb().toUInt()
    return bits.toString(HEX_RADIX)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showPicker(
    initial: Color,
    log: (String) -> Unit,
    isAlphaAllowed: Boolean = false,
    enabled: Boolean = true,
) {
    setContent {
        Themed {
            var color by remember { mutableStateOf(initial) }
            ColorPicker(
                value = color,
                onValueChange = { next ->
                    color = next
                    log("change ${hexOf(next)}")
                },
                modifier = Modifier.testTag(TAG),
                onValueCommit = { next -> log("commit ${hexOf(next)}") },
                swatches = swatches,
                isAlphaAllowed = isAlphaAllowed,
                enabled = enabled,
            )
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class ColorPickerTest : FunSpec({
    val light = Theme.light()
    val style = ColorPickerStyles.Default.resolve(light)

    context("styles") {
        test("derive the picker from the tokens of the theme") {
            style.width shouldBe light.spacing(steps = 60f)
            style.areaHeight shouldBe light.spacing(steps = 40f)
            style.gap shouldBe light.spacing(steps = 3f)
            style.trackHeight shouldBe light.sizes.xs.height
            style.trackThickness shouldBe light.spacing(steps = 4f)
            style.swatchSize shouldBe light.sizes.xs.height
            style.previewSize shouldBe light.sizes.md.height
            style.thumbBorder.color shouldBe light.colors.knob
            style.areaBorder.color shouldBe light.colors.stroke.default
            style.checkerLight shouldBe light.colors.surface.canvas
            style.checkerDark shouldBe light.colors.fill.pressed
            style.ring.width shouldBe light.focusRing.width
        }

        test("name the parts and say their values in English for a theme without a language") {
            style.areaLabel shouldBe AREA
            style.hueLabel shouldBe HUE
            style.alphaLabel shouldBe ALPHA
            style.hexLabel shouldBe HEX
            style.areaValue(SATURATION, BRIGHTNESS) shouldBe "Saturation 40%, brightness 80%"
            style.hueValue(BLUE_HUE) shouldBe "210°"
            style.alphaValue(HALF) shouldBe "50%"
            style.swatchLabel(RED_TEXT) shouldBe RED
        }
    }

    context("color picker") {
        test("names every part, and after the label of a field around it") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field {
                            FieldLabel(text = "Accent")
                            ColorPicker(value = Color.Red, onValueChange = {}, isAlphaAllowed = true)
                        }
                    }
                }

                onNodeWithContentDescription("Accent, $AREA").assert(spoken("Saturation 100%, brightness 100%"))
                onNodeWithContentDescription("Accent, $HUE").assert(spoken("0°"))
                onNodeWithContentDescription("Accent, $ALPHA").assert(spoken("100%"))
                onNodeWithContentDescription("Accent, $HEX").assert(hasText(RED_TEXT))
            }
        }

        test("leaves the opacity out unless it is allowed") {
            runComposeUiTest {
                showPicker(initial = Color.Red.copy(alpha = 0.5f), log = {})

                onNodeWithContentDescription(ALPHA).assertDoesNotExist()
                onNodeWithContentDescription(HEX).assert(hasText(RED_TEXT))
                onNodeWithTag(TAG).assertWidthIsEqualTo(light.spacing(steps = 60f))
            }
        }

        test("sets the saturation and the brightness under the pointer and commits on release") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log)

                val area = onNodeWithContentDescription(AREA)
                area.performTouchInput { click(Offset(x = CENTER_X, y = CENTER_Y)) }
                area.assert(spoken("Saturation 50%, brightness 50%"))
                area.performTouchInput {
                    down(Offset(x = CENTER_X, y = CENTER_Y))
                    moveTo(Offset(x = 0f, y = 0f))
                    up()
                }
                onNodeWithContentDescription(HEX).assert(hasText("#FFFFFF"))
                onNodeWithContentDescription(HUE).assert(spoken("0°"))
            }

            events.joinToString(separator = ", ") shouldBe
                "change ff804040, commit ff804040, change ffffffff, commit ffffffff"
        }

        test("moves the thumb of the area with the keys") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log)

                val area = onNodeWithContentDescription(AREA)
                area.requestFocus()
                area.performKeyInput {
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionDown)
                    withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionLeft) }
                    pressKey(Key.PageDown)
                    pressKey(Key.A)
                }
                area.assert(spoken("Saturation 89%, brightness 89%"))
                area.performKeyInput { pressKey(Key.MoveHome) }
                area.assert(spoken("Saturation 0%, brightness 89%"))
                area.performKeyInput { pressKey(Key.MoveEnd) }
                area.assert(spoken("Saturation 100%, brightness 89%"))
            }

            events.count { event -> event.startsWith("commit") } shouldBe KEY_COMMITS
        }

        test("sets the hue with the pointer and the keys and keeps it for a gray") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log)

                val hue = onNodeWithContentDescription(HUE)
                hue.performTouchInput { click(Offset(x = CENTER_X, y = TRACK_Y)) }
                hue.assert(spoken("180°"))
                hue.requestFocus()
                hue.performKeyInput {
                    pressKey(Key.DirectionRight)
                    pressKey(Key.PageUp)
                }
                hue.assert(spoken("191°"))
                onNodeWithContentDescription(AREA).performTouchInput { click(Offset(x = 0f, y = 0f)) }
                hue.assert(spoken("191°"))
            }

            events.take(2).joinToString(separator = ", ") shouldBe "change ff00ffff, commit ff00ffff"
            events.last() shouldBe "commit ffffffff"
        }

        test("sets the opacity when it is allowed and writes it into the digits") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log, isAlphaAllowed = true)

                val alpha = onNodeWithContentDescription(ALPHA)
                alpha.performTouchInput { click(Offset(x = CENTER_X, y = TRACK_Y)) }
                alpha.assert(spoken("50%"))
                onNodeWithContentDescription(HEX).assert(hasText("#FF000080"))
                alpha.requestFocus()
                alpha.performKeyInput { pressKey(Key.MoveHome) }
                alpha.assert(spoken("0%"))
            }

            events.joinToString(separator = ", ") shouldBe
                "change 80ff0000, commit 80ff0000, change ff0000, commit ff0000"
        }

        test("takes complete digits while they are typed and the short form on Enter") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log)

                val field = onNode(hasSetTextAction())
                field.performTextReplacement("#00f")
                field.performTextReplacement("#00ff00")
                field.performKeyInput { pressKey(Key.Enter) }
                field.assert(hasText("#00FF00"))
                field.performTextReplacement("#0af")
                field.performKeyInput { pressKey(Key.Enter) }
                field.assert(hasText("#00AAFF"))
                field.performTextReplacement("nothing")
                field.performKeyInput { pressKey(Key.Enter) }
                field.assert(hasText("#00AAFF"))
            }

            events.joinToString(separator = ", ") shouldBe
                "change ff00ff00, change ff00ff00, commit ff00ff00, change ff00aaff, commit ff00aaff, " +
                "commit ff00aaff"
        }

        test("marks the swatch of the color and chooses one with a click or the arrow keys") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log)

                onNodeWithContentDescription(RED).assertIsSelected()
                onNodeWithContentDescription(BLUE).performClick()
                onNodeWithContentDescription(BLUE).assertIsSelected()
                onNodeWithContentDescription(BLUE).requestFocus()
                onNodeWithContentDescription(BLUE).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithContentDescription(GREEN).assertIsSelected()
            }

            events.joinToString(separator = ", ") shouldBe
                "change ff0000ff, commit ff0000ff, change ff00ff00, commit ff00ff00"
        }

        test("changes nothing while it is disabled") {
            val events = runLoggingComposeUiTest<String> { log ->
                showPicker(initial = Color.Red, log = log, enabled = false)

                onNodeWithContentDescription(AREA).assertIsNotEnabled()
                onNodeWithContentDescription(HUE).assertIsNotEnabled()
                onNodeWithContentDescription(HEX).assertIsNotEnabled()
                onNodeWithContentDescription(BLUE).assertIsNotEnabled()
                onNodeWithContentDescription(AREA).performTouchInput { click(Offset(x = CENTER_X, y = CENTER_Y)) }
                onNodeWithContentDescription(HUE).performTouchInput { click(Offset(x = EDGE, y = TRACK_Y)) }
            }

            events shouldBe emptyList()
        }

        test("draws the ramps of the hue and a changed style: width, checker and gap") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = colorPickerStyle().copy(
                            gap = 4.dp,
                            checkerLight = Color.Green,
                            checkerDark = Color.Green,
                        )
                        ColorPicker(
                            value = Color.Black,
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            isAlphaAllowed = true,
                            style = changed,
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                val pixels = node.captureToImage().toPixelMap()
                pixels[CORNER_X, CORNER_Y].red shouldBeGreaterThan STRONG
                pixels[CORNER_X, CORNER_Y].green shouldBeLessThan WEAK
                pixels[BOTTOM_X, BOTTOM_Y].red shouldBeLessThan WEAK
                pixels[CHECKER_X, CHECKER_Y + TRACK_Y.toInt() + TRACK_Y.toInt()].green shouldBeGreaterThan STRONG
            }
        }
    }

    context("outer value") {
        test("is what a refused text leaves behind") {
            var color by mutableStateOf(Color.Red)
            val committed = runLoggingComposeUiTest<Color> { log ->
                setContent {
                    Themed {
                        ColorPicker(value = color, onValueChange = { color = it }, onValueCommit = log)
                    }
                }

                onNode(hasSetTextAction()).performTextReplacement(PURE_RED)
                color = Color.Blue
                waitForIdle()
                onNode(hasSetTextAction()).performTextReplacement(UNREADABLE)
                onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            committed.last() shouldBe Color.Blue
        }
    }

    context("typed digits") {
        test("belong to the color they were typed for") {
            var color by mutableStateOf(Color.Red)
            runComposeUiTest {
                setContent { Themed { ColorPicker(value = color, onValueChange = { next -> color = next }) } }

                val field = onNode(hasSetTextAction())
                field.performTextReplacement("#0af")
                color = Color.Blue
                waitForIdle()
                field.assert(hasText("#0000FF"))
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            color shouldBe Color.Blue
        }

        test("give way to a swatch that is chosen after them") {
            var color by mutableStateOf(Color.Red)
            runComposeUiTest {
                setContent {
                    Themed { ColorPicker(value = color, onValueChange = { next -> color = next }, swatches = swatches) }
                }

                onNode(hasSetTextAction()).performTextReplacement("#0af")
                onNodeWithContentDescription(BLUE).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assert(hasText("#0000FF"))
                onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            color shouldBe Color.Blue
        }

        test("are taken with the Enter key of the number pad and dropped when the picker is locked") {
            var isEnabled by mutableStateOf(true)
            val events = runLoggingComposeUiTest<Color> { log ->
                setContent {
                    Themed {
                        var color by remember { mutableStateOf(Color.Red) }
                        ColorPicker(
                            value = color,
                            onValueChange = { next -> color = next },
                            onValueCommit = log,
                            enabled = isEnabled,
                            style = colorPickerStyle().copy(channels = ColorChannels.Rgb),
                        )
                    }
                }

                val fields = onAllNodes(hasSetTextAction())
                fields[0].performTextReplacement("#00f")
                fields[0].performKeyInput { pressKey(Key.NumPadEnter) }
                fields[1].performTextReplacement("255")
                fields[1].performKeyInput { pressKey(Key.NumPadEnter) }
                fields[1].requestFocus()
                fields[1].performTextReplacement("7x")
                isEnabled = false
                waitForIdle()
                isEnabled = true
                waitForIdle()
                fields[1].assert(hasText("255"))
                fields[0].requestFocus()
                fields[0].performTextReplacement("#0f0")
                isEnabled = false
                waitForIdle()
                isEnabled = true
                waitForIdle()
                fields[0].assert(hasText("#FF00FF"))
            }

            events shouldBe listOf(Color.Blue, Color.Magenta)
        }

        test("leave the arrow keys with Control to the application") {
            var color by mutableStateOf(Color.Red)
            runComposeUiTest {
                setContent {
                    Themed {
                        ColorPicker(
                            value = color,
                            onValueChange = { next -> color = next },
                            style = colorPickerStyle().copy(channels = ColorChannels.Rgb),
                        )
                    }
                }

                val channel = onAllNodes(hasSetTextAction())[1]
                val planes = listOf(AREA, HUE).map(::onNodeWithContentDescription)
                (planes + channel).forEach { node ->
                    node.requestFocus()
                    node.performKeyInput {
                        withKeyDown(Key.CtrlLeft) {
                            pressKey(Key.DirectionDown)
                            pressKey(Key.DirectionUp)
                            pressKey(Key.DirectionLeft)
                        }
                    }
                }
            }

            color shouldBe Color.Red
        }
    }

    context("channels") {
        test("take the parts of a color as numbers and refuse what is out of range") {
            var picked by mutableStateOf(Color.Red)

            runComposeUiTest {
                setContent {
                    Themed {
                        ColorPicker(
                            value = picked,
                            onValueChange = { picked = it },
                            style = colorPickerStyle().copy(channels = ColorChannels.Rgb),
                        )
                    }
                }

                val green = onNode(hasContentDescription(value = "Green", substring = true).and(hasSetTextAction()))
                green.requestFocus()
                green.performTextReplacement("255")
                waitForIdle()
                picked shouldBe Color.Yellow
                green.performTextReplacement("300")
                waitForIdle()
                green.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
                picked shouldBe Color.Yellow
                green.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                hexOf(picked) shouldBe "fffffe00"
            }
        }

        test("keep the other parts of HSL and come back from black") {
            val blue = HsvColor(hue = BLUE_HUE, saturation = SATURATION, value = BRIGHTNESS)
            val dark = blue.with(channel = ColorChannel.Lightness, number = 0)
            val again = dark.with(channel = ColorChannel.Lightness, number = blue.numberOf(ColorChannel.Lightness))

            blue.numberOf(ColorChannel.Hue) shouldBe TURN
            blue.numberOf(ColorChannel.Saturation) shouldBe STRENGTH
            blue.numberOf(ColorChannel.Lightness) shouldBe LIGHTNESS
            dark.toColor() shouldBe Color.Black
            again.numberOf(ColorChannel.Hue) shouldBe TURN
            again.numberOf(ColorChannel.Saturation) shouldBe STRENGTH
            val vivid = blue.with(channel = ColorChannel.Saturation, number = WHOLE)
            vivid.numberOf(ColorChannel.Lightness) shouldBe LIGHTNESS
        }
    }
})
