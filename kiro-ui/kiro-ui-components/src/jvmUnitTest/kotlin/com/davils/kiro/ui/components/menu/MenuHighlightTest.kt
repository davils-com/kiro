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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.Menu
import com.davils.kiro.ui.components.menu.fixture.MenuHost
import com.davils.kiro.ui.components.menu.fixture.open
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.nativeselect.NativeSelect
import com.davils.kiro.ui.components.select.Select
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

private const val INTERLOCK: String = "Interlock"
private const val START: String = "Start pump"
private const val STOP: String = "Stop pump"
private const val MORE: String = "More"
private val field = Modifier.width(200.dp)

private fun MenuScope.pump(checks: MutableList<Boolean>, ran: MutableList<String>) {
    checkbox(label = INTERLOCK, checked = checks.last(), onCheckedChange = { isChecked -> checks += isChecked })
    item(label = START, onClick = { ran += START })
    item(label = STOP, onClick = { ran += STOP })
}

@OptIn(ExperimentalTestApi::class)
class MenuHighlightTest : FunSpec({
    MenuHost.entries.forEach { host ->
        context("the highlighted entry of a menu of the kind $host") {
            test("is the one that Enter runs after a click on a checkbox") {
                val checks = mutableStateListOf(false)
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { host.Menu { pump(checks = checks, ran = ran) } } }

                    open(host)
                    onNodeWithText(INTERLOCK).performClick()
                    settle()
                    press(key = Key.DirectionDown, times = 2)
                    press(Key.Enter)
                    settle()
                }

                checks shouldContainExactly listOf(false, true)
                ran shouldContainExactly listOf(STOP)
            }

            test("is the one that Enter runs in a submenu") {
                val checks = mutableStateListOf(false)
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            host.Menu { sub(label = MORE) { pump(checks = checks, ran = ran) } }
                        }
                    }

                    open(host)
                    onNodeWithText(MORE).performClick()
                    settle()
                    onNodeWithText(INTERLOCK).performClick()
                    settle()
                    press(key = Key.DirectionDown, times = 2)
                    press(Key.Enter)
                    settle()
                }

                ran shouldContainExactly listOf(STOP)
            }
        }
    }

    listOf(MenuHost.Dropdown, MenuHost.Context).forEach { host ->
        context("the Tab key in a menu of the kind $host") {
            test("does not come between the arrow keys and Enter") {
                val checks = mutableStateListOf(false)
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { host.Menu { pump(checks = checks, ran = ran) } } }

                    open(host)
                    press(Key.DirectionDown)
                    press(Key.Tab)
                    press(key = Key.DirectionDown, times = 2)
                    press(Key.Enter)
                    settle()
                }

                ran shouldContainExactly listOf(STOP)
            }
        }
    }

    context("the Tab key in the menu of a select") {
        test("does not come between the arrow keys and Enter") {
            val picked = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Select<String>(selected = null, onSelectedChange = { picked += it }, modifier = field) {
                            placeholder(HOST)
                            listOf(INTERLOCK, START, STOP).forEach { pump -> option(value = pump, label = pump) }
                        }
                    }
                }

                onNodeWithText(HOST).performClick()
                settle()
                press(Key.Tab)
                press(key = Key.DirectionDown, times = 2)
                press(Key.Enter)
                settle()
            }

            picked shouldContainExactly listOf(START)
        }

        test("does not come between them in a native select") {
            val picked = mutableListOf<String>()
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        NativeSelect<String>(
                            selected = null,
                            onSelectedChange = { pump -> picked += pump },
                            modifier = field,
                        ) {
                            placeholder(HOST)
                            listOf(INTERLOCK, START, STOP).forEach { pump -> option(value = pump, label = pump) }
                        }
                    }
                }

                onNodeWithText(HOST).performClick()
                settle()
                press(Key.Tab)
                press(key = Key.DirectionDown, times = 2)
                press(Key.Enter)
                settle()
            }

            picked shouldContainExactly listOf(START)
        }
    }
})
