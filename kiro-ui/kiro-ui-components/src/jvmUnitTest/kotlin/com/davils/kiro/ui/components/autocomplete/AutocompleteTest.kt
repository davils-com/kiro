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

package com.davils.kiro.ui.components.autocomplete

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonStyles
import com.davils.kiro.ui.components.inputgroup.InputGroupStyles
import com.davils.kiro.ui.components.menu.MenuStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val BE: String = "be"
private const val HAM: String = "ham"
private const val BER: String = "ber"
private const val PLACEHOLDER: String = "City"
private const val CLEAR: String = "Clear"
private const val EMPTY: String = "No city found"
private const val BERLIN: String = "Berlin"
private const val BERN: String = "Bern"
private const val HAMBURG: String = "Hamburg"

private const val MANY: Int = 40

private val cities: List<String> = listOf(BERLIN, BERN, "Bremen", HAMBURG)

@Composable
private fun Subject(
    log: (String) -> Unit = {},
    options: AutocompleteOptions = AutocompleteOptions(placeholder = PLACEHOLDER),
    enabled: Boolean = true,
    initial: String = "",
    suggestions: List<String> = cities,
) {
    var city by remember { mutableStateOf(initial) }
    Autocomplete(
        value = city,
        onValueChange = { next ->
            city = next
            log(next)
        },
        suggestions = suggestions,
        options = options,
        enabled = enabled,
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.type(text: String) {
    onNode(hasSetTextAction()).performTextInput(text)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(keys: List<Key>) {
    keys.forEach { key ->
        onNode(hasSetTextAction()).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
class AutocompleteTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take the input group, the menu and a ghost button with a cross from the theme") {
            val style = AutocompleteStyles.Default.resolve(light)
            val buttons = InputGroupButtonStyles.Default

            style.group shouldBe InputGroupStyles.Default.resolve(light)
            style.menu shouldBe MenuStyles.Default.resolve(light)
            style.clearButton shouldBe buttons.resolve(light, ButtonVariant.Ghost, InputGroupButtonSize.IconXs)
            style.clearIcon shouldBe Lucide.X
            style.clearLabel shouldBe CLEAR
            style.emptyColor shouldBe light.colors.content.subtle
        }
    }

    context("autocomplete") {
        test("offers what matches the typed text and fills in the highlighted suggestion on Enter") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                onNodeWithText(BERLIN).assertDoesNotExist()
                type(BE)
                onNodeWithText(BERLIN).assertExists()
                onNodeWithText(BERN).assertExists()
                onNodeWithText(HAMBURG).assertDoesNotExist()
                press(listOf(Key.DirectionDown, Key.DirectionDown, Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals(BERN)
                onNode(hasSetTextAction()).assertIsFocused()
                onNodeWithText(BERLIN).assertDoesNotExist()
            }

            texts shouldContainExactly listOf(BE, BERN)
        }

        test("keeps a text that matches nothing, and Enter without a highlight changes nothing") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                type(HAM)
                press(listOf(Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals(HAM)
                type("let")
                onNodeWithText(HAMBURG).assertDoesNotExist()
                onNode(hasSetTextAction()).assertTextEquals("hamlet")
            }

            texts shouldContainExactly listOf(HAM, "hamlet")
        }

        test("closes on Escape and keeps the text, and the arrow keys show the suggestions again") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                type(BER)
                press(listOf(Key.Escape))
                onNodeWithText(BERLIN).assertDoesNotExist()
                onNode(hasSetTextAction()).assertTextEquals(BER)
                press(listOf(Key.DirectionDown))
                onNodeWithText(BERLIN).assertExists()
                press(listOf(Key.Escape))
            }

            texts shouldContainExactly listOf(BER)
        }

        test("highlights the first match when the options say so, so that Enter takes it") {
            val options = AutocompleteOptions(isFirstHighlighted = true, filter = AutocompleteFilter.StartsWith)

            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        Field {
                            FieldLabel(PLACEHOLDER)
                            Subject(log = log, options = options)
                        }
                    }
                }

                type("b")
                onNodeWithText(HAMBURG).assertDoesNotExist()
                press(listOf(Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals(BERLIN)
            }

            texts shouldContainExactly listOf("b", BERLIN)
        }

        test("fills in a suggestion that is clicked") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                onNode(hasSetTextAction()).performClick()
                press(listOf(Key.DirectionDown))
                onNodeWithText(HAMBURG).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assertTextEquals(HAMBURG)
                onNodeWithText(BERLIN).assertDoesNotExist()
            }

            texts shouldContainExactly listOf(HAMBURG)
        }

        test("says which suggestion the keys highlight") {
            announcing(content = { Subject() }) { announcer ->
                type(BE)
                press(listOf(Key.DirectionDown, Key.DirectionDown, Key.DirectionUp))

                announcer.announcements.map { said -> said.first } shouldContainExactly listOf(
                    "2 results",
                    BERLIN,
                    BERN,
                    BERLIN,
                )
            }
        }

        test("empties the field with its button and keeps the focus in it") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        Subject(
                            log = log,
                            options = AutocompleteOptions(placeholder = PLACEHOLDER, isClearable = true),
                            initial = HAMBURG,
                        )
                    }
                }

                onNodeWithContentDescription(CLEAR).performClick()
                waitForIdle()
                val input = onNode(hasSetTextAction()).fetchSemanticsNode()
                input.config[SemanticsProperties.EditableText].text shouldBe ""
                onNode(hasSetTextAction()).assertIsFocused()
                onNodeWithContentDescription(CLEAR).assertDoesNotExist()
            }

            texts shouldContainExactly listOf("")
        }

        test("shows the text for no match only when the options hold one") {
            runComposeUiTest {
                setContent {
                    Themed { Subject(options = AutocompleteOptions(placeholder = PLACEHOLDER, emptyText = EMPTY)) }
                }

                type("xyz")
                onNodeWithText(EMPTY).assertExists()
                press(listOf(Key.Escape))
                onNodeWithText(EMPTY).assertDoesNotExist()
            }
        }

        test("opens below a narrow field with a scrollbar beside more suggestions than fit") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field(modifier = Modifier.width(280.dp)) {
                            Subject(suggestions = List(MANY) { number -> "$BERLIN $number" })
                        }
                    }
                }

                type(BE)
                onNodeWithText("$BERLIN 0").assertIsDisplayed()
                onNodeWithText("$BERLIN ${MANY - 1}").assertIsNotDisplayed()
            }
        }

        test("is named by its placeholder and offers nothing while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { Subject(enabled = false, initial = BE) }
                }

                onNodeWithText(BE).assertIsNotEnabled()
                onNodeWithText(BERLIN).assertDoesNotExist()
            }
        }

        test("offers a suggestion that is added to the list it was given") {
            runComposeUiTest {
                val offered = mutableStateListOf(BERLIN)
                setContent {
                    Themed {
                        var city by remember { mutableStateOf("") }
                        Autocomplete(value = city, onValueChange = { next -> city = next }, suggestions = offered)
                    }
                }
                type(BER)
                onNodeWithText(BERN).assertDoesNotExist()

                offered += BERN
                waitForIdle()

                onNodeWithText(BERN).assertExists()
            }
        }

        test("shows the label of a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Autocomplete(
                            value = HAMBURG,
                            onValueChange = {},
                            suggestions = cities,
                            options = AutocompleteOptions(placeholder = PLACEHOLDER, isClearable = true),
                            style = autocompleteStyle().copy(clearLabel = "Empty"),
                        )
                    }
                }

                onNodeWithContentDescription("Empty").assertExists()
                onNode(hasSetTextAction()).fetchSemanticsNode().spoken shouldBe PLACEHOLDER
            }
        }
    }

    context("clear button") {
        test("empties the field with Enter although a suggestion is highlighted") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        Subject(
                            log = log,
                            options = AutocompleteOptions(
                                placeholder = PLACEHOLDER,
                                isClearable = true,
                                isFirstHighlighted = true,
                            ),
                        )
                    }
                }

                onNode(hasSetTextAction()).performTextInput(BE)
                waitForIdle()
                onNodeWithContentDescription(CLEAR).requestFocus()
                onNodeWithContentDescription(CLEAR).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            texts shouldContainExactly listOf(BE, "")
        }
    }
})
