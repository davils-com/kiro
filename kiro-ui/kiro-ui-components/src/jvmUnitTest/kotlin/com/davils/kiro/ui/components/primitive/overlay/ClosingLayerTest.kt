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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.command.CommandDialog
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.drawer.Drawer
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OPEN: String = "Open"
private const val DELETE: String = "Delete"
private const val BELOW: String = "Below"
private const val DOUBLE: Int = 2

private val panes: Map<String, @Composable (open: Boolean, change: (Boolean) -> Unit, act: () -> Unit) -> Unit> = mapOf(
    "a dialog" to { open, change, act ->
        Dialog(open = open, onOpenChange = change) { Button(onClick = act) { Text(DELETE) } }
    },
    "an alert dialog" to { open, change, act ->
        AlertDialog(open = open, onOpenChange = change) { Button(onClick = act) { Text(DELETE) } }
    },
    "a sheet" to { open, change, act ->
        Sheet(open = open, onOpenChange = change) { Button(onClick = act) { Text(DELETE) } }
    },
    "a drawer" to { open, change, act ->
        Drawer(open = open, onOpenChange = change) { Button(onClick = act) { Text(DELETE) } }
    },
    "a popover" to { open, change, act ->
        Popover(expanded = open, onExpandedChange = change, trigger = { Text(OPEN) }) {
            Button(onClick = act) { Text(DELETE) }
        }
    },
    "an action bar" to { open, change, act ->
        ActionBar(open = open, onClose = { change(false) }) {
            action { Button(onClick = act) { Text(DELETE) } }
        }
    },
)

private val menus: Map<String, @Composable (open: Boolean, change: (Boolean) -> Unit, act: () -> Unit) -> Unit> = mapOf(
    "a dropdown menu" to { open, change, act ->
        DropdownMenu(expanded = open, onExpandedChange = change, trigger = { Text(OPEN) }) {
            item(label = DELETE, onClick = act)
        }
    },
    "a command dialog" to { open, change, act ->
        CommandDialog(open = open, onOpenChange = change) { group { item(label = DELETE, onSelect = act) } }
    },
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(
    layer: @Composable (open: Boolean, change: (Boolean) -> Unit, act: () -> Unit) -> Unit,
    isClosing: Boolean = true,
    onBelow: () -> Unit = {},
): () -> Int {
    var isOpen by mutableStateOf(true)
    var acted = 0
    setContent {
        Themed {
            Box(modifier = Modifier.fillMaxSize().clickable(onClick = onBelow))
            layer(isOpen, { next -> isOpen = next }) {
                acted += 1
                if (isClosing) isOpen = false
            }
        }
    }
    waitForIdle()
    return { acted }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.clickDelete(at: Offset = deletePlace()) {
    val roots = onAllNodes(isRoot())
    roots.onLast().performMouseInput { click(at) }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.deletePlace(): Offset {
    val action = onNodeWithText(DELETE, useUnmergedTree = true).fetchSemanticsNode()
    return action.boundsInRoot.center
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pressLast(key: Key) {
    val roots = onAllNodes(isRoot())
    roots.onLast().performKeyInput { pressKey(key) }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.twice(press: () -> Unit) {
    mainClock.autoAdvance = false
    press()
    mainClock.advanceTimeByFrame()
    press()
    mainClock.autoAdvance = true
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.dialogs(stacked: Int = 1): () -> List<Boolean> {
    val open = List(stacked) { true }.toMutableStateList()
    setContent {
        Themed {
            open.forEachIndexed { index, isOpen ->
                Dialog(open = isOpen, onOpenChange = { next -> open[index] = next }) { Text("$BELOW $index") }
            }
        }
    }
    waitForIdle()
    return open::toList
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.escape() {
    pressLast(Key.Escape)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class ClosingLayerTest : FunSpec({
    context("a layer that is closing") {
        (panes + menus).forEach { [name, layer] ->
            test("runs the action of $name once for a double click") {
                runComposeUiTest {
                    val acted = show(layer)
                    val place = deletePlace()

                    twice { clickDelete(at = place) }

                    acted() shouldBe 1
                }
            }
        }

        panes.forEach { [name, layer] ->
            test("runs the action of $name once for two presses of Enter") {
                runComposeUiTest {
                    val acted = show(layer)
                    onNodeWithText(DELETE).requestFocus()

                    twice { pressLast(Key.Enter) }

                    acted() shouldBe 1
                }
            }
        }

        test("runs an entry chosen with the keyboard once for two presses of Enter") {
            runComposeUiTest {
                val acted = show(menus.values.first())
                pressLast(Key.DirectionDown)

                twice { pressLast(Key.Enter) }

                acted() shouldBe 1
            }
        }
    }

    context("what is below a layer that is closing") {
        (panes + menus).forEach { [name, layer] ->
            test("gets no second click from $name") {
                var below by mutableIntStateOf(0)
                runComposeUiTest {
                    val _ = show(layer = layer, onBelow = { below += 1 })
                    val place = deletePlace()

                    twice { clickDelete(at = place) }
                }

                below shouldBe 0
            }
        }
    }

    context("a layer that opens again while it closes") {
        (panes + menus).forEach { [name, layer] ->
            test("runs the action of $name for the next click") {
                var acted by mutableIntStateOf(0)
                runComposeUiTest {
                    var isOpen by mutableStateOf(true)
                    setContent { Themed { layer(isOpen, { next -> isOpen = next }) { acted += 1 } } }
                    waitForIdle()

                    mainClock.autoAdvance = false
                    clickDelete()
                    isOpen = false
                    mainClock.advanceTimeByFrame()
                    isOpen = true
                    mainClock.advanceTimeByFrame()
                    clickDelete()
                    mainClock.autoAdvance = true
                    waitForIdle()
                }

                acted shouldBe DOUBLE
            }
        }
    }

    context("a layer that the application keeps open") {
        (panes + menus).forEach { [name, layer] ->
            test("runs the action of $name for every click") {
                runComposeUiTest {
                    val acted = show(layer = { open, _, act -> layer(open, {}, act) }, isClosing = false)

                    repeat(DOUBLE) {
                        onNodeWithText(DELETE).performClick()
                        waitForIdle()
                    }

                    acted() shouldBe DOUBLE
                }
            }
        }
    }

    context("the Escape key") {
        test("closes a dialog without anything to focus") {
            runComposeUiTest {
                val open = dialogs()
                onNode(isFocused()).assertExists()

                escape()

                open() shouldBe listOf(false)
            }
        }

        test("closes one of two dialogs at a time") {
            runComposeUiTest {
                val open = dialogs(stacked = 2)

                escape()
                open() shouldBe listOf(true, false)
                escape()
                open() shouldBe listOf(false, false)
            }
        }
    }
})
