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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.Menu
import com.davils.kiro.ui.components.menu.fixture.MenuHost
import com.davils.kiro.ui.components.menu.fixture.open
import com.davils.kiro.ui.components.menu.fixture.pointAt
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private const val OPEN: String = "Open valve"
private const val VENT: String = "Vent valve"
private const val CLOSE: String = "Close valve"
private const val FLUSH: String = "Flush valve"
private const val FIRST: String = "Pump 1"
private const val SECOND: String = "Pump 2"
private const val NEW: String = "Pump 0"
private const val STOP: String = "Stop"
private val valves = listOf(OPEN, VENT, CLOSE)
private val pumps = listOf(FIRST, SECOND)

private fun MenuScope.valves(labels: List<String>, onRun: (String) -> Unit) {
    labels.forEach { label -> item(label = label, onClick = { onRun(label) }) }
}

private fun MenuScope.pumps(labels: List<String>, onRun: (String) -> Unit) {
    labels.forEach { label -> sub(label = label) { item(label = STOP, onClick = { onRun(label) }) } }
}

@OptIn(ExperimentalTestApi::class)
private fun changed(host: MenuHost, change: MutableList<String>.() -> Unit): List<String> {
    val ran = mutableListOf<String>()
    val shown = mutableStateListOf<String>().apply { addAll(valves) }
    runComposeUiTest {
        setContent { Themed(theme = reducedMotion) { host.Menu { valves(labels = shown) { label -> ran += label } } } }

        open(host)
        press(key = Key.DirectionDown, times = 2)
        shown.change()
        waitForIdle()
        press(Key.Enter)
        settle()
    }
    return ran
}

@OptIn(ExperimentalTestApi::class)
private fun nested(host: MenuHost, change: MutableList<String>.() -> Unit): List<String> {
    val ran = mutableListOf<String>()
    val shown = mutableStateListOf<String>().apply { addAll(pumps) }
    runComposeUiTest {
        setContent { Themed(theme = reducedMotion) { host.Menu { pumps(labels = shown) { label -> ran += label } } } }

        open(host)
        pointAt(SECOND)
        onNodeWithText(STOP).assertExists()
        shown.change()
        settle()
        val stops = onAllNodesWithText(STOP).fetchSemanticsNodes()
        repeat(stops.size) { onNodeWithText(STOP).performClick() }
        settle()
    }
    return ran
}

@OptIn(ExperimentalTestApi::class)
class MenuChangeTest : FunSpec({
    MenuHost.entries.forEach { host ->
        context("a menu of the kind $host whose entries change while it is open") {
            test("runs the highlighted entry when another comes before it") {
                changed(host) { add(index = 0, element = FLUSH) } shouldContainExactly listOf(VENT)
            }

            test("runs the highlighted entry when one before it goes") {
                changed(host) { remove(OPEN) } shouldContainExactly listOf(VENT)
            }

            test("runs the highlighted entry when the entries are sorted") {
                changed(host) { reverse() } shouldContainExactly listOf(VENT)
            }

            test("runs nothing when the highlighted entry goes") {
                changed(host) { remove(VENT) }.shouldBeEmpty()
            }

            test("keeps a submenu open for its entry") {
                nested(host) { add(index = 0, element = NEW) } shouldContainExactly listOf(SECOND)
                nested(host) { remove(FIRST) } shouldContainExactly listOf(SECOND)
            }

            test("closes the submenu of an entry that goes") {
                nested(host) { remove(SECOND) }.shouldBeEmpty()
            }

            test("runs only the entry that was pressed when the entries change before the release") {
                val ran = mutableListOf<String>()
                val shown = mutableStateListOf<String>().apply { addAll(valves) }
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) { host.Menu { valves(labels = shown) { label -> ran += label } } }
                    }

                    open(host)
                    onNodeWithText(VENT).performMouseInput {
                        moveTo(center)
                        press()
                    }
                    shown.add(index = 0, element = FLUSH)
                    waitForIdle()
                    onNodeWithText(OPEN).performMouseInput { release() }
                    settle()
                }

                ran.filterNot { label -> label == VENT }.shouldBeEmpty()
            }
        }
    }

    context("an entry that comes back") {
        test("shows its submenu only when it is asked for") {
            val shown = mutableStateListOf<String>().apply { addAll(pumps) }
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { MenuHost.Dropdown.Menu { pumps(labels = shown) {} } } }

                open(MenuHost.Dropdown)
                onNodeWithText(SECOND).performClick()
                settle()
                shown.remove(SECOND)
                settle()
                shown.add(SECOND)
                settle()
                onNodeWithText(STOP).assertDoesNotExist()
            }
        }
    }

    context("a submenu whose entry is disabled while it is open") {
        MenuHost.entries.forEach { host ->
            test("closes in a menu of the kind $host") {
                var isEnabled by mutableStateOf(true)
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            host.Menu { sub(label = FIRST, enabled = isEnabled) { item(label = STOP, onClick = {}) } }
                        }
                    }

                    open(host)
                    onNodeWithText(FIRST).performClick()
                    settle()
                    onNodeWithText(STOP).assertExists()
                    isEnabled = false
                    settle()
                    onNodeWithText(STOP).assertDoesNotExist()
                    isEnabled = true
                    settle()
                    onNodeWithText(STOP).assertDoesNotExist()
                }
            }
        }
    }
})
