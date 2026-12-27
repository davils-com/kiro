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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.command.CommandDialog
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.Menu
import com.davils.kiro.ui.components.menu.fixture.MenuHost
import com.davils.kiro.ui.components.menu.fixture.open
import com.davils.kiro.ui.components.menu.fixture.pointAt
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.nativeselect.NativeSelect
import com.davils.kiro.ui.components.select.Select
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe

private const val COUNT: Int = 60
private const val STEPS: Int = 21
private const val NEAR: String = "Pump 2"
private const val FAR: String = "Pump 21"
private const val CHOSEN: String = "Pump 45"
private const val LAST: String = "Pump 60"
private const val MORE: String = "More"
private const val SCREEN: Float = 768f
private const val SELECT: String = "select"
private const val NATIVE: String = "native select"
private const val COMBOBOX: String = "combobox"
private val pumps = List(COUNT) { index -> "Pump ${index + 1}" }
private val field = Modifier.width(200.dp)

@Composable
private fun Field(kind: String, selected: String?, onPick: (String) -> Unit): Unit = Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
) {
    if (kind == SELECT) {
        Select(selected = selected, onSelectedChange = onPick, modifier = field) {
            placeholder(HOST)
            pumps.forEach { pump -> option(value = pump, label = pump) }
        }
    }
    if (kind == NATIVE) {
        NativeSelect(selected = selected, onSelectedChange = onPick, modifier = field) {
            placeholder(HOST)
            pumps.forEach { pump -> option(value = pump, label = pump) }
        }
    }
    if (kind == COMBOBOX) {
        Combobox(
            items = pumps,
            selected = selected,
            onSelectedChange = onPick,
            label = { pump -> pump },
            options = ComboboxOptions(placeholder = HOST),
        )
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.lastOf(text: String): SemanticsNodeInteraction = onAllNodesWithText(text).onLast()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.assertWhole(text: String) {
    val rows = onAllNodesWithText(text)
    rows.onLast().assertIsDisplayed()
    val row = rows.fetchSemanticsNodes().last()
    val label = row.boundsInRoot
    label.height shouldBeGreaterThanOrEqual row.size.height.toFloat()
}

@OptIn(ExperimentalTestApi::class)
class MenuScrollTest : FunSpec({
    listOf(SELECT, NATIVE).forEach { kind ->
        context("a $kind with more options than fit") {
            test("scrolls to the last option, which can be clicked") {
                val picked = mutableListOf<String>()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { Field(kind, null) { pump -> picked += pump } } }

                    onNodeWithText(HOST).performClick()
                    settle()
                    lastOf(LAST).performScrollTo()
                    settle()
                    assertWhole(LAST)
                    lastOf(LAST).performClick()
                    settle()
                }

                picked shouldContainExactly listOf(LAST)
            }
        }
    }

    listOf(SELECT, NATIVE, COMBOBOX).forEach { kind ->
        context("the options of a $kind") {
            test("open at the chosen one") {
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { Field(kind, CHOSEN) {} } }

                    lastOf(CHOSEN).performClick()
                    settle()
                    assertWhole(CHOSEN)
                }
            }

            test("follow the highlight that the arrow keys move") {
                val picked = mutableListOf<String>()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { Field(kind, NEAR) { pump -> picked += pump } } }

                    lastOf(NEAR).performClick()
                    settle()
                    press(key = Key.DirectionDown, times = STEPS - 2)
                    settle()
                    assertWhole(FAR)
                    press(Key.Enter)
                    settle()
                }

                picked shouldContainExactly listOf(FAR)
            }
        }
    }

    MenuHost.entries.forEach { host ->
        context("a menu of the kind $host with more entries than fit") {
            test("stays in the window and shows the entry that End highlights") {
                val ran = mutableListOf<String>()
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            host.Menu { pumps.forEach { pump -> item(label = pump, onClick = { ran += pump }) } }
                        }
                    }

                    open(host)
                    press(Key.DirectionDown)
                    press(Key.MoveEnd)
                    settle()
                    assertWhole(LAST)
                    val row = onNodeWithText(LAST).fetchSemanticsNode()
                    row.boundsInWindow.bottom shouldBeLessThanOrEqual SCREEN
                    onNodeWithText(LAST).performClick()
                    settle()
                }

                ran shouldContainExactly listOf(LAST)
            }

            test("does the same in a submenu") {
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            host.Menu {
                                sub(label = MORE) { pumps.forEach { pump -> item(label = pump, onClick = {}) } }
                            }
                        }
                    }

                    open(host)
                    onNodeWithText(MORE).performClick()
                    settle()
                    press(Key.DirectionDown)
                    press(Key.MoveEnd)
                    settle()
                    assertWhole(LAST)
                }
            }
        }
    }

    context("a command menu") {
        test("follows the highlight in the page and in a dialog") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Command { group { pumps.forEach { pump -> item(label = pump, onSelect = {}) } } }
                    }
                }

                onNode(hasSetTextAction()).performClick()
                press(key = Key.DirectionDown, times = STEPS - 1)
                settle()
                assertWhole(FAR)
            }
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        CommandDialog(open = true, onOpenChange = {}) {
                            group { pumps.forEach { pump -> item(label = pump, onSelect = {}) } }
                        }
                    }
                }

                settle()
                press(key = Key.DirectionDown, times = STEPS - 1)
                settle()
                assertWhole(FAR)
            }
        }
    }

    context("an autocomplete") {
        test("follows the highlight") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Autocomplete(value = "", onValueChange = {}, suggestions = pumps) }
                }

                onNode(hasSetTextAction()).performClick()
                press(key = Key.DirectionDown, times = STEPS + 1)
                settle()
                assertWhole(FAR)
            }
        }
    }

    context("a pointer over a list") {
        test("scrolls nothing, and a key that scrolls does not hand the highlight to it") {
            val picked = mutableListOf<String>()
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Field(COMBOBOX, null) { pump -> picked += pump } } }

                onNodeWithText(HOST).performClick()
                settle()
                pointAt(NEAR)
                val place = onNodeWithText(NEAR).fetchSemanticsNode().positionInWindow
                onNodeWithText(pumps.first()).performMouseInput { moveTo(center) }
                settle()
                onNodeWithText(NEAR).fetchSemanticsNode().positionInWindow shouldBe place
                press(key = Key.DirectionDown, times = STEPS - 1)
                settle()
                assertWhole(FAR)
                press(Key.Enter)
                settle()
            }

            picked shouldContainExactly listOf(FAR)
        }
    }
})
