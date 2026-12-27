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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.Menu
import com.davils.kiro.ui.components.menu.fixture.MenuHost
import com.davils.kiro.ui.components.menu.fixture.hold
import com.davils.kiro.ui.components.menu.fixture.open
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.initialFocus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private const val STOP: String = "Stop pump"
private const val START: String = "Start pump"
private const val VENT: String = "Vent pump"
private const val DELETE: String = "Delete"
private const val CONFIRM: String = "Confirm"
private const val REPEATS: Int = 30
private const val STEPS: Int = 2
private val pumps = listOf(START, STOP, VENT)

@OptIn(ExperimentalTestApi::class)
class MenuHoldTest : FunSpec({
    listOf(Key.Enter, Key.Spacebar).forEach { key ->
        context("the key $key that is held") {
            test("opens a menu of a menubar once and runs none of its entries") {
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            MenuHost.Bar.Menu { item(label = STOP, onClick = { ran += STOP }) }
                        }
                    }

                    onNodeWithText(HOST).requestFocus()
                    hold(key = key, repeats = REPEATS)
                    settle()
                    onNodeWithText(STOP).assertExists()
                    ran.shouldBeEmpty()
                    press(key)
                    settle()
                }

                ran shouldContainExactly listOf(STOP)
            }

            test("toggles a checkbox of a menu once") {
                val toggles = mutableListOf<Boolean>()
                var isChecked by mutableStateOf(false)
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            MenuHost.Dropdown.Menu {
                                checkbox(
                                    label = STOP,
                                    checked = isChecked,
                                    onCheckedChange = { isNow ->
                                        isChecked = isNow
                                        toggles += isNow
                                    },
                                )
                            }
                        }
                    }

                    open(MenuHost.Dropdown)
                    press(Key.DirectionDown)
                    hold(key = key, repeats = REPEATS)
                    settle()
                }

                toggles shouldContainExactly listOf(true)
            }

            test("does not confirm the dialog that an entry opens") {
                val deleted = mutableListOf<String>()
                var isAsking by mutableStateOf(false)
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            MenuHost.Dropdown.Menu { item(label = DELETE, onClick = { isAsking = true }) }
                            AlertDialog(open = isAsking, onOpenChange = { isWanted -> isAsking = isWanted }) {
                                Button(onClick = { deleted += DELETE }, modifier = Modifier.initialFocus()) {
                                    Text(CONFIRM)
                                }
                            }
                        }
                    }

                    open(MenuHost.Dropdown)
                    press(Key.DirectionDown)
                    hold(key = key, repeats = REPEATS)
                    settle()
                    onNodeWithText(CONFIRM).assertExists()
                }

                deleted.shouldBeEmpty()
            }

            test("opens a combobox and picks nothing") {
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

                    onNodeWithText(HOST).requestFocus()
                    hold(key = key, repeats = REPEATS)
                    settle()
                    onNode(hasSetTextAction()).assertExists()
                }

                picked.shouldBeEmpty()
            }
        }
    }

    context("Enter in a command menu") {
        test("runs the command once however long it is held") {
            val ran = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command { group { item(label = STOP, onSelect = { ran += STOP }) } }
                    }
                }

                onNode(hasSetTextAction()).performClick()
                hold(key = Key.Enter, repeats = REPEATS)
                settle()
            }

            ran shouldContainExactly listOf(STOP)
        }

        test("opens a page and runs none of its commands") {
            val ran = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command {
                            group {
                                page(label = HOST) { group { item(label = DELETE, onSelect = { ran += DELETE }) } }
                            }
                        }
                    }
                }

                onNode(hasSetTextAction()).performClick()
                hold(key = Key.Enter, repeats = REPEATS)
                settle()
                onNodeWithText(DELETE).assertExists()
            }

            ran.shouldBeEmpty()
        }
    }

    context("an arrow key that is held") {
        test("moves the highlight on and on") {
            val ran = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        MenuHost.Dropdown.Menu {
                            pumps.forEach { pump -> item(label = pump, onClick = { ran += pump }) }
                        }
                    }
                }

                open(MenuHost.Dropdown)
                hold(key = Key.DirectionDown, repeats = STEPS)
                press(Key.Enter)
                settle()
            }

            ran shouldContainExactly listOf(STOP)
        }
    }
})
