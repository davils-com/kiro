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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private const val START: String = "Start"
private const val STOP: String = "Stop"
private const val FIRST: String = "Pump 1"
private const val SECOND: String = "Pump 2"
private const val THIRD: String = "Pump 3"
private const val NEW: String = "Pump 0"
private const val STEPS: Int = 3

@OptIn(ExperimentalTestApi::class)
class SearchChangeTest : FunSpec({
    context("the highlighted command") {
        test("is found again in its group among others of the same name") {
            val ran = mutableListOf<String>()
            val groups = listOf(FIRST, SECOND).toMutableStateList()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command {
                            groups.forEach { pump ->
                                group(heading = pump) {
                                    item(label = START, onSelect = { ran += "$START $pump" })
                                    item(label = STOP, onSelect = { ran += "$STOP $pump" })
                                }
                            }
                        }
                    }
                }

                onNode(hasSetTextAction()).requestFocus()
                press(key = Key.DirectionDown, times = STEPS)
                groups.add(THIRD)
                groups.add(index = 0, element = NEW)
                waitForIdle()
                press(Key.Enter)
                groups.remove(SECOND)
                waitForIdle()
                press(Key.Enter)
            }

            ran shouldContainExactly listOf("$STOP $SECOND")
        }

        test("is found again by its key when its label shows a value") {
            val ran = mutableListOf<String>()
            var level by mutableIntStateOf(1)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command {
                            group {
                                listOf(FIRST, SECOND).forEach { pump ->
                                    item(label = "$pump at $level", onSelect = { ran += pump }, key = pump)
                                }
                            }
                        }
                    }
                }

                onNode(hasSetTextAction()).requestFocus()
                press(Key.DirectionDown)
                level = 2
                waitForIdle()
                press(Key.Enter)
            }

            ran shouldContainExactly listOf(SECOND)
        }
    }

    context("a page of a command menu") {
        test("opens its own entries among others of the same name") {
            val ran = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command {
                            listOf(FIRST, SECOND).forEach { pump ->
                                group(heading = pump) {
                                    page(label = HOST) { group { item(label = STOP, onSelect = { ran += pump }) } }
                                }
                            }
                        }
                    }
                }

                onNode(hasSetTextAction()).requestFocus()
                press(Key.DirectionDown)
                press(Key.Enter)
                settle()
                press(Key.Enter)
            }

            ran shouldContainExactly listOf(SECOND)
        }
    }

    context("the highlighted item of a combobox") {
        test("is found again among others of the same name") {
            val picked = mutableListOf<Int>()
            val items = listOf(1, 2).toMutableStateList()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = items,
                            selected = null,
                            onSelectedChange = { item -> picked += item },
                            label = { START },
                            options = ComboboxOptions(placeholder = HOST),
                        )
                    }
                }

                onNodeWithText(HOST).performClick()
                settle()
                press(Key.DirectionDown)
                items.add(index = 0, element = 0)
                waitForIdle()
                press(Key.Enter)
            }

            picked shouldContainExactly listOf(2)
        }

        test("runs nothing when the items change between press and release") {
            val picked = mutableListOf<String>()
            val items = listOf(FIRST, SECOND).toMutableStateList()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = items,
                            selected = null,
                            onSelectedChange = { item -> picked += item },
                            label = { pump -> pump },
                            options = ComboboxOptions(placeholder = HOST),
                        )
                    }
                }

                onNodeWithText(HOST).performClick()
                settle()
                onNodeWithText(SECOND).performMouseInput {
                    moveTo(center)
                    press()
                }
                items.add(index = 0, element = NEW)
                waitForIdle()
                onNodeWithText(FIRST).performMouseInput { release() }
                settle()
            }

            picked.filterNot { pump -> pump == SECOND }.shouldBeEmpty()
        }
    }

    context("the highlighted suggestion of an autocomplete") {
        test("stays highlighted when others arrive") {
            val offered = listOf(FIRST, SECOND).toMutableStateList()
            val typed = mutableListOf<String>()
            var text by mutableStateOf("")
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Autocomplete(
                            value = text,
                            onValueChange = { next ->
                                text = next
                                typed += next
                            },
                            suggestions = offered.toList(),
                        )
                    }
                }

                onNode(hasSetTextAction()).performTextInput("Pump")
                settle()
                press(key = Key.DirectionDown, times = 2)
                offered.add(index = 0, element = NEW)
                waitForIdle()
                press(Key.Enter)
            }

            typed.takeLast(1) shouldContainExactly listOf(SECOND)
        }
    }
})
