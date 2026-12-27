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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LOW: String = "low"
private const val MIDDLE: String = "middle"
private const val HIGH: String = "high"
private const val OUTSIDE: String = "outside"

@Composable
private fun Levels(shown: List<String>, selected: String?, locked: Set<String>, change: (String) -> Unit) {
    Column {
        Button(onClick = {}) { Text(OUTSIDE) }
        RadioGroup(selected = selected, onSelectedChange = change) {
            shown.forEach { level ->
                key(level) {
                    RadioGroupItem(value = level, enabled = level !in locked, modifier = Modifier.testTag(level))
                }
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun reached(selected: String?, locked: Set<String>, target: String) {
    runComposeUiTest {
        setContent {
            Themed { Levels(shown = listOf(LOW, MIDDLE, HIGH), selected = selected, locked = locked, change = {}) }
        }
        onNodeWithText(OUTSIDE).requestFocus()

        press(Key.Tab)

        onNodeWithTag(target).assertIsFocused()
    }
}

@OptIn(ExperimentalTestApi::class)
class RadioGroupReachTest : FunSpec({
    context("the Tab key") {
        test("reaches a group whose selected item is disabled") {
            reached(selected = HIGH, locked = setOf(HIGH), target = LOW)
        }

        test("reaches a group whose first item is disabled") {
            reached(selected = null, locked = setOf(LOW), target = MIDDLE)
        }

        test("reaches a group whose value has no item") {
            reached(selected = OUTSIDE, locked = emptySet(), target = LOW)
        }

        test("reaches tabs whose selected tab is disabled") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            Button(onClick = {}) { Text(OUTSIDE) }
                            Tabs(selected = LOW, onSelectedChange = {}) {
                                tab(value = LOW, enabled = false) { Text(LOW) }
                                tab(value = HIGH) { Text(HIGH) }
                            }
                        }
                    }
                }
                onNodeWithText(OUTSIDE).requestFocus()

                press(Key.Tab)

                onNodeWithText(HIGH).assertIsFocused()
            }
        }
    }

    context("the arrow keys") {
        test("follow the order on the screen after an item was added and one was enabled") {
            runComposeUiTest {
                val shown = mutableStateListOf(LOW, HIGH)
                var locked by mutableStateOf(setOf(LOW))
                var selected by mutableStateOf<String?>(HIGH)
                setContent {
                    Themed { Levels(shown = shown, selected = selected, locked = locked, change = { selected = it }) }
                }
                waitForIdle()
                shown.add(index = 1, element = MIDDLE)
                locked = emptySet()
                waitForIdle()
                onNodeWithTag(HIGH).requestFocus()

                press(Key.DirectionUp)
                selected shouldBe MIDDLE
                press(Key.DirectionUp)
                selected shouldBe LOW
            }
        }

        test("stay with a text field in the group") {
            runComposeUiTest {
                var selected by mutableStateOf<String?>(LOW)
                setContent {
                    Themed {
                        RadioGroup(selected = selected, onSelectedChange = { selected = it }) {
                            listOf(LOW, HIGH).forEach { level -> RadioGroupItem(value = level) }
                            Input(value = "48", onValueChange = {}, modifier = Modifier.testTag(TAG))
                        }
                    }
                }
                onNodeWithTag(TAG).requestFocus()

                listOf(Key.MoveEnd, Key.MoveHome, Key.DirectionDown, Key.DirectionUp).forEach { key -> press(key) }

                onNodeWithTag(TAG).assertIsFocused()
                selected shouldBe LOW
            }
        }
    }
})
