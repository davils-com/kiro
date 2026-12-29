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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.ui.components.fixture.Cldr
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val INCREASE: String = "Increase"
private const val DECREASE: String = "Decrease"
private const val FRACTION: Double = 1.5
private const val FIVE: Double = 5.0
private const val SEVEN: Double = 7.0
private const val FORTY: Double = 40.0

private val german: Theme = Theme.light().copy(formats = Cldr.formatsOf("de"))

private val hasError: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Error)

private val hasNoError: SemanticsMatcher = SemanticsMatcher.keyNotDefined(SemanticsProperties.Error)

@Composable
private fun Subject(log: (Double?) -> Unit = {}, scale: NumberScale = NumberScale(), enabled: Boolean = true) {
    var number by remember { mutableStateOf<Double?>(40.0) }
    NumberInput(
        value = number,
        onValueChange = { next ->
            number = next
            log(next)
        },
        scale = scale,
        enabled = enabled,
    )
}

@OptIn(ExperimentalTestApi::class)
class NumberInputTest : FunSpec({
    context("styles") {
        test("take minus and plus, English labels and ten steps for a page") {
            val style = NumberInputStyles.Default.resolve(Theme.light())

            style.decrementIcon shouldBe Lucide.Minus
            style.incrementIcon shouldBe Lucide.Plus
            style.decrementLabel shouldBe DECREASE
            style.incrementLabel shouldBe INCREASE
            style.largeSteps.shouldBe(expected = 10)
            style.format(FRACTION) shouldBe "1.5"
            style.parse("2.5").shouldBe(expected = 2.5)
        }
    }

    context("number input") {
        test("raises and lowers the number with its buttons and rests them at the ends of the range") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent {
                    Themed {
                        var number by remember { mutableStateOf<Double?>(1.0) }
                        NumberInput(
                            value = number,
                            onValueChange = { next ->
                                number = next
                                log(next)
                            },
                            scale = NumberScale(range = 0.0..2.0),
                        )
                    }
                }

                onNodeWithContentDescription(INCREASE).performClick()
                onNode(hasSetTextAction()).assertTextEquals("2")
                onNodeWithContentDescription(INCREASE).assertIsNotEnabled()
                onNodeWithContentDescription(DECREASE).performClick()
                onNodeWithContentDescription(DECREASE).performClick()
                onNodeWithContentDescription(DECREASE).assertIsNotEnabled()
                onNodeWithContentDescription(INCREASE).assertIsEnabled()
            }

            numbers shouldBe listOf(2.0, 1.0, 0.0)
        }

        test("changes the number with the keys and takes what is typed on Enter, brought onto a step") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent {
                    Themed {
                        var number by remember { mutableStateOf<Double?>(10.0) }
                        NumberInput(
                            value = number,
                            onValueChange = { next ->
                                number = next
                                log(next)
                            },
                            scale = NumberScale(range = 0.0..100.0, step = 5.0),
                        )
                    }
                }

                val field = onNode(hasSetTextAction())
                field.performClick()
                field.performKeyInput {
                    pressKey(Key.DirectionUp)
                    pressKey(Key.DirectionDown)
                    pressKey(Key.PageUp)
                    pressKey(Key.PageDown)
                }
                field.performTextReplacement("42")
                field.performKeyInput { pressKey(Key.Enter) }
                field.assertTextEquals("40")
                field.performTextReplacement("many")
                field.performKeyInput { pressKey(Key.Enter) }
            }

            numbers.joinToString(separator = " ") shouldBe "15.0 10.0 60.0 10.0 40.0 null"
        }

        test("steps from what is typed and starts an empty field at zero") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent {
                    Themed {
                        var number by remember { mutableStateOf<Double?>(null) }
                        NumberInput(
                            value = number,
                            onValueChange = { next ->
                                number = next
                                log(next)
                            },
                            placeholder = "Amount",
                        )
                    }
                }

                onNodeWithContentDescription(INCREASE).performClick()
                onNode(hasSetTextAction()).performTextReplacement("7")
                onNodeWithContentDescription(INCREASE).performClick()
                onNode(hasSetTextAction()).assertTextEquals("8")
            }

            numbers.first().shouldBe(expected = 1.0)
            numbers.last().shouldBe(expected = 8.0)
        }

        test("steps from what is typed when the button takes the focus from the field") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent { Themed { Subject(log = log) } }
                val field = onNode(hasSetTextAction())
                field.performMouseInput { click() }
                field.performTextReplacement("6")

                onNodeWithContentDescription(INCREASE).performMouseInput {
                    moveTo(center)
                    press()
                    release()
                }

                field.assertTextEquals("7")
            }

            numbers.last().shouldBe(expected = SEVEN)
        }

        test("changes nothing while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { NumberInput(value = 3.0, onValueChange = {}, enabled = false) }
                }

                onNodeWithContentDescription(INCREASE).assertIsNotEnabled()
                onNodeWithContentDescription(DECREASE).assertIsNotEnabled()
                onNodeWithText("3").assertIsNotEnabled()
            }
        }

        test("shows a changed style: icons, labels and the number format") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = numberInputStyle().copy(
                            decrementIcon = Lucide.ChevronDown,
                            decrementLabel = "Less",
                            format = { number -> "$number €" },
                        )
                        NumberInput(value = 2.0, onValueChange = {}, style = changed)
                    }
                }

                onNodeWithContentDescription("Less").assertExists()
                onNodeWithContentDescription(DECREASE).assertDoesNotExist()
                onNode(hasSetTextAction()).assertTextEquals("2.0 €")
            }
        }

        test("keeps a text that is no number of the language, says so and reports no number") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent { Themed(theme = german) { Subject(log = log, scale = NumberScale(step = 0.1)) } }

                val field = onNode(hasSetTextAction())
                field.performTextReplacement("1.5")
                field.assert(hasNoError)
                field.performKeyInput { pressKey(Key.Enter) }
                field.assertTextEquals("1.5")
                field.assert(hasError)
                field.performKeyInput { pressKey(Key.DirectionUp) }
                field.assertTextEquals("1.5")
                field.performTextReplacement("1,5")
                field.assert(hasNoError)
                field.performKeyInput { pressKey(Key.Enter) }
                field.assertTextEquals("1,5")
            }

            numbers shouldBe listOf(null, FRACTION)
        }

        test("rests its buttons while its text is no number") {
            runComposeUiTest {
                setContent { Themed(theme = german) { Subject() } }

                onNode(hasSetTextAction()).performTextReplacement("0.125")

                onNodeWithContentDescription("Erh\u00f6hen").assertIsNotEnabled()
                onNodeWithContentDescription("Verringern").assertIsNotEnabled()
            }
        }

        test("shows the number of the caller and drops what was typed for another one") {
            val records = mutableStateMapOf("A" to 40.0, "B" to 7.0)
            var chosen by mutableStateOf("A")
            runComposeUiTest {
                setContent {
                    Themed {
                        NumberInput(value = records[chosen], onValueChange = { next -> records[chosen] = next ?: 0.0 })
                    }
                }
                val field = onNode(hasSetTextAction())
                field.performClick()
                field.performTextReplacement("55")

                chosen = "B"
                waitForIdle()

                field.assertTextEquals("7")
                field.performKeyInput { pressKey(Key.Enter) }
                chosen = "A"
                waitForIdle()
                field.assertTextEquals("40")
            }

            records.toMap() shouldBe mapOf("A" to FORTY, "B" to SEVEN)
        }

        test("keeps what is typed when the caller answers with the number the field reported") {
            var number by mutableStateOf<Double?>(null)
            runComposeUiTest {
                setContent { Themed { NumberInput(value = number, onValueChange = {}) } }
                val field = onNode(hasSetTextAction())
                field.performTextReplacement("5")
                field.performKeyInput { pressKey(Key.Enter) }
                field.performTextReplacement("6")

                number = FIVE
                waitForIdle()

                field.assertTextEquals("6")
            }
        }

        test("takes what is typed with either Enter key and leaves both to the form around it") {
            val passed = mutableListOf<Key>()
            val counting = Modifier.onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) passed += event.key
                false
            }
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent { Themed { Box(counting) { Subject(log = log) } } }
                val field = onNode(hasSetTextAction())
                field.performTextReplacement("55")
                field.performKeyInput { pressKey(Key.NumPadEnter) }
                field.performTextReplacement("56")
                field.performKeyInput { pressKey(Key.Enter) }
            }

            numbers.joinToString(separator = " ") shouldBe "55.0 56.0"
            passed shouldContainExactly listOf(Key.NumPadEnter, Key.Enter)
        }

        test("drops what is typed when it is locked and does not bring it back") {
            var isEnabled by mutableStateOf(true)
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent { Themed { Subject(log = log, enabled = isEnabled) } }
                val field = onNode(hasSetTextAction())
                field.performClick()
                field.performTextReplacement("5")

                isEnabled = false
                onNodeWithText("40").assertIsNotEnabled()
                isEnabled = true
                waitForIdle()
                field.assertTextEquals("40")
            }

            numbers.shouldBeEmpty()
        }

        test("leaves the arrow keys with Control, Alt and Meta to the application") {
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent { Themed { Subject(log = log) } }
                val field = onNode(hasSetTextAction())
                field.performClick()
                listOf(Key.CtrlLeft, Key.AltLeft, Key.MetaLeft).forEach { modifier ->
                    field.performKeyInput { withKeyDown(modifier) { pressKey(Key.DirectionUp) } }
                }
            }

            numbers.shouldBeEmpty()
        }

        test("shows its value and rests while there is no number to choose") {
            var scale by mutableStateOf(NumberScale(range = 0.0..10.0))
            val numbers = runLoggingComposeUiTest<Double?> { log ->
                setContent {
                    Themed {
                        Column {
                            NumberInput(value = 5.0, onValueChange = log, scale = scale)
                            NumberInput(value = null, onValueChange = log, scale = scale)
                        }
                    }
                }

                scale = NumberScale(range = 0.0..-1.0)
                onNodeWithText("5").assertIsNotEnabled()
                onAllNodes(hasContentDescription("Increase"))[1].assertIsNotEnabled()
            }

            numbers.shouldBeEmpty()
        }
    }
})
