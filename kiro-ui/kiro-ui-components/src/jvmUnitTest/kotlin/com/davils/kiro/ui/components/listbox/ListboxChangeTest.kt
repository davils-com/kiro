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

package com.davils.kiro.ui.components.listbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private const val NEW: String = "Pump 0"
private const val FIRST: String = "Pump 1"
private const val SECOND: String = "Pump 2"
private const val THIRD: String = "Pump 3"
private const val FOURTH: String = "Pump 4"
private const val RELOAD: String = "Reload"
private val pumps = listOf(FIRST, SECOND, THIRD, FOURTH)

@Composable
private fun Pumps(
    shown: List<String>,
    log: (Set<String>) -> Unit,
    initial: Set<String> = emptySet(),
    locked: String? = null,
) {
    var selected by remember { mutableStateOf(initial) }
    Listbox(
        selected = selected,
        onSelectedChange = { next ->
            selected = next
            log(next)
        },
        isMultiple = true,
    ) {
        shown.forEach { pump -> option(value = pump, label = pump, enabled = pump != locked) }
        empty { Button(onClick = {}) { Text(RELOAD) } }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.walkTo(pump: String) {
    onNodeWithText(FIRST).requestFocus()
    repeat(pumps.indexOf(pump)) { press(Key.DirectionDown) }
    onNodeWithText(pump).assertIsFocused()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(modifier: Key, key: Key) {
    onNode(isFocused()).performKeyInput { withKeyDown(modifier) { pressKey(key) } }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun changed(act: ComposeUiTest.(SnapshotStateList<String>) -> Unit): List<Set<String>> {
    val chosen = mutableListOf<Set<String>>()
    val shown = pumps.toMutableStateList()
    runComposeUiTest {
        setContent { Themed { Pumps(shown = shown, log = { next -> chosen += next }) } }

        act(shown)
        waitForIdle()
    }
    return chosen
}

@OptIn(ExperimentalTestApi::class)
class ListboxChangeTest : FunSpec({
    context("the option that has the focus") {
        test("keeps it when another comes before it") {
            val chosen = changed { shown ->
                walkTo(SECOND)
                shown.add(index = 0, element = NEW)
                waitForIdle()
                onNodeWithText(SECOND).assertIsFocused()
                press(Key.Enter)
            }

            chosen shouldContainExactly listOf(setOf(SECOND))
        }

        test("keeps it when one before it goes") {
            val chosen = changed { shown ->
                walkTo(SECOND)
                shown.remove(FIRST)
                waitForIdle()
                press(Key.Enter)
                press(Key.DirectionDown)
                onNodeWithText(THIRD).assertIsFocused()
            }

            chosen shouldContainExactly listOf(setOf(SECOND))
        }

        test("hands it to the option at its place when it goes") {
            changed { shown ->
                walkTo(SECOND)
                shown.remove(SECOND)
                waitForIdle()
                onNodeWithText(THIRD).assertIsFocused()
                shown.removeAll(listOf(THIRD, FOURTH))
                waitForIdle()
                onNodeWithText(FIRST).assertIsFocused()
            }.shouldBeEmpty()
        }
    }

    context("a range") {
        test("goes on with the options that are left when the list gets shorter") {
            val chosen = changed { shown ->
                walkTo(FOURTH)
                press(Key.DirectionUp)
                press(modifier = Key.ShiftLeft, key = Key.DirectionUp)
                shown.removeAll(listOf(THIRD, FOURTH))
                waitForIdle()
                press(modifier = Key.ShiftLeft, key = Key.DirectionUp)
            }

            chosen shouldContainExactly listOf(setOf(SECOND, THIRD), setOf(FIRST, SECOND))
        }

        test("starts at the option that has the focus when its first option is gone") {
            val chosen = changed { shown ->
                onNodeWithText(FOURTH).performClick()
                shown.removeAll(listOf(THIRD, FOURTH))
                waitForIdle()
                onNodeWithText(SECOND).assertIsFocused()
                press(modifier = Key.ShiftLeft, key = Key.DirectionUp)
            }

            chosen shouldContainExactly listOf(setOf(FOURTH), setOf(FIRST, SECOND))
        }

        test("starts at the same option when others before it are gone") {
            val chosen = changed { shown ->
                walkTo(THIRD)
                shown.remove(FIRST)
                waitForIdle()
                press(modifier = Key.ShiftLeft, key = Key.DirectionDown)
            }

            chosen shouldContainExactly listOf(setOf(THIRD, FOURTH))
        }
    }

    context("an empty listbox") {
        test("takes the keys that choose everything and chooses nothing") {
            val chosen = changed { shown ->
                shown.clear()
                waitForIdle()
                onNodeWithText(RELOAD).requestFocus()
                press(modifier = Key.CtrlLeft, key = Key.A)
                press(modifier = Key.ShiftLeft, key = Key.DirectionDown)
            }

            chosen.shouldBeEmpty()
        }
    }

    context("an option that is chosen and disabled") {
        listOf(Key.CtrlLeft to Key.A, Key.ShiftLeft to Key.DirectionDown).forEach { (modifier, key) ->
            test("stays chosen with $modifier and $key") {
                val chosen = mutableListOf<Set<String>>()
                runComposeUiTest {
                    setContent {
                        Themed {
                            Pumps(
                                shown = pumps.take(2) + FOURTH,
                                log = { next -> chosen += next },
                                initial = setOf(FOURTH),
                                locked = FOURTH,
                            )
                        }
                    }

                    onNodeWithText(FIRST).requestFocus()
                    press(modifier = modifier, key = key)
                }

                chosen shouldContainExactly listOf(setOf(FIRST, SECOND, FOURTH))
            }
        }
    }
})
