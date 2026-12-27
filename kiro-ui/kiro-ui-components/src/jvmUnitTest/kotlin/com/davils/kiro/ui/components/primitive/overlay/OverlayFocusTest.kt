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

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.command.CommandDialog
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.drawer.Drawer
import com.davils.kiro.ui.components.drawer.drawerStyle
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.initialFocus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HALF: Float = 0.5f
private const val TRIGGER: String = "trigger"

private const val FIRST: String = "first"

private const val LAST: String = "last"

private const val ROUNDS: Int = 6

private val overlays: Map<String, @Composable (Boolean, (Boolean) -> Unit, @Composable () -> Unit) -> Unit> = mapOf(
    "dialog" to { isOpen, onOpen, content -> Dialog(open = isOpen, onOpenChange = onOpen) { content() } },
    "sheet" to { isOpen, onOpen, content -> Sheet(open = isOpen, onOpenChange = onOpen) { content() } },
    "drawer" to { isOpen, onOpen, content ->
        val style = drawerStyle().copy(snapPoints = listOf(HALF))
        Drawer(open = isOpen, onOpenChange = onOpen, style = style) { content() }
    },
    "popover" to { isOpen, onOpen, content ->
        Popover(expanded = isOpen, onExpandedChange = onOpen, trigger = {}) { content() }
    },
)

@OptIn(ExperimentalTestApi::class)
private fun overlayTest(
    overlay: @Composable (Boolean, (Boolean) -> Unit, @Composable () -> Unit) -> Unit,
    block: ComposeUiTest.(Overlaid) -> Unit,
) {
    val shown = Overlaid(FocusScopeState())
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                shown.modality = LocalInputModality.current
                Column(Modifier.focusScope(shown.scope)) {
                    if (shown.isTriggerShown) {
                        Button(onClick = { shown.isOpen = true }, Modifier.testTag(TRIGGER)) { Text("Open") }
                    }
                    overlay(shown.isOpen, { isOpen -> shown.isOpen = isOpen }) {
                        Button(onClick = {}, Modifier.testTag(FIRST)) { Text("First") }
                        val field = Modifier.testTag(LAST)
                        Input(
                            value = "",
                            onValueChange = {},
                            modifier = field.initialFocus().takeIf { shown.isFieldInitial } ?: field,
                        )
                    }
                }
            }
        }
        onNodeWithTag(TRIGGER).requestFocus()
        block(shown)
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    val focused = onAllNodes(isFocused())
    val last = focused[focused.fetchSemanticsNodes().lastIndex]
    last.performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class OverlayFocusTest : FunSpec({
    overlays.forEach { [name, overlay] ->
        context(name) {
            test("takes the focus, keeps it inside and gives it back to its trigger") {
                overlayTest(overlay) { shown ->
                    press(Key.Enter)
                    shown.isOpen shouldBe true
                    press(Key.Tab)
                    onNodeWithTag(FIRST).assertIsFocused()
                    repeat(ROUNDS) { press(Key.Tab) }
                    shown.isOpen shouldBe true
                    press(Key.Escape)
                    shown.isOpen shouldBe false
                    onNodeWithTag(TRIGGER).assertIsFocused()
                }
            }

            test("shows the focus to the keyboard again after a pointer opened it") {
                overlayTest(overlay) { shown ->
                    val modality = checkNotNull(shown.modality)
                    onNodeWithTag(TRIGGER).performMouseInput { click() }
                    waitForIdle()
                    modality.isKeyboard shouldBe false
                    press(Key.Tab)
                    modality.isKeyboard shouldBe true
                    onNodeWithTag(LAST).performMouseInput { click() }
                    modality.isKeyboard shouldBe false
                }
            }

            test("starts at the element with the initial focus") {
                overlayTest(overlay) { shown ->
                    shown.isFieldInitial = true
                    shown.isOpen = true
                    waitForIdle()
                    onNodeWithTag(LAST).assertIsFocused()
                }
            }

            test("leaves the focus to the scope when its trigger is gone") {
                overlayTest(overlay) { shown ->
                    shown.isOpen = true
                    waitForIdle()
                    shown.isTriggerShown = false
                    waitForIdle()
                    press(Key.Escape)
                    shown.isOpen shouldBe false
                    shown.scope.hasFocus shouldBe true
                }
            }
        }
    }

    test("the command dialog gives the focus back to its trigger") {
        val command: @Composable (Boolean, (Boolean) -> Unit, @Composable () -> Unit) -> Unit = { isOpen, onOpen, _ ->
            CommandDialog(open = isOpen, onOpenChange = onOpen) {}
        }
        overlayTest(command) { shown ->
            press(Key.Enter)
            shown.isOpen shouldBe true
            press(Key.Escape)
            shown.isOpen shouldBe false
            onNodeWithTag(TRIGGER).assertIsFocused()
        }
    }
})
