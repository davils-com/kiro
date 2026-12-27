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

package com.davils.kiro.ui.components.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.autocomplete.AutocompleteOptions
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.send
import com.davils.kiro.ui.components.menu.fixture.settle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val TYPED: String = "PUMP-12"
private const val UNKNOWN: String = "PUMP-99"
private const val START: String = "PUMP"
private val pumps = listOf("PUMP-1", "PUMP-11", TYPED, "PUMP-2")

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.scan(text: String) {
    mainClock.autoAdvance = false
    onNode(hasSetTextAction()).performTextInput(text)
    send(key = Key.Enter, type = KeyEventType.KeyDown)
    send(key = Key.Enter, type = KeyEventType.KeyUp)
    mainClock.autoAdvance = true
    settle()
}

@Composable
private fun Suggesting(options: AutocompleteOptions, onText: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Autocomplete(
        value = text,
        onValueChange = { typed ->
            text = typed
            onText(typed)
        },
        suggestions = pumps,
        options = options,
    )
}

@OptIn(ExperimentalTestApi::class)
class FastTypingTest : FunSpec({
    context("Enter right after the last letter, before anything is drawn") {
        listOf(TYPED to listOf(TYPED), UNKNOWN to emptyList()).forEach { (text, expected) ->
            test("picks $expected for $text in a combobox") {
                val picked = mutableListOf<String>()
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            Combobox(
                                items = pumps,
                                selected = null,
                                onSelectedChange = { pump -> picked += pump },
                                label = { pump -> pump },
                                options = ComboboxOptions(placeholder = HOST),
                            )
                        }
                    }

                    onNodeWithText(HOST).performClick()
                    settle()
                    scan(text)
                }

                picked shouldContainExactly expected
            }

            test("runs $expected for $text in a command menu") {
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            Command {
                                group { pumps.forEach { pump -> item(label = pump, onSelect = { ran += pump }) } }
                            }
                        }
                    }

                    onNode(hasSetTextAction()).performClick()
                    settle()
                    scan(text)
                }

                ran shouldContainExactly expected
            }
        }

        test("keeps the typed text of an autocomplete, whose first match or last highlight is another one") {
            val shown = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Suggesting(AutocompleteOptions(isFirstHighlighted = true)) { text -> shown += text }
                    }
                }

                onNode(hasSetTextAction()).performClick()
                settle()
                scan(TYPED)
            }
            shown.last() shouldBe TYPED

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Suggesting(AutocompleteOptions()) { text -> shown += text } }
                }

                onNode(hasSetTextAction()).performTextInput(START)
                settle()
                press(Key.DirectionDown)
                scan(TYPED.removePrefix(START))
            }
            shown.last() shouldBe TYPED
        }
    }

    context("an empty command menu") {
        test("runs nothing") {
            val ran = mutableListOf<String>()
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Command { group { } } } }

                onNode(hasSetTextAction()).performClick()
                scan(TYPED)
            }

            ran.shouldBeEmpty()
        }
    }
})
