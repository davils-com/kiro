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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INCREASE: String = "Increase"
private const val DECREASE: String = "Decrease"
private const val FRACTION: Double = 1.5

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
    }
})
