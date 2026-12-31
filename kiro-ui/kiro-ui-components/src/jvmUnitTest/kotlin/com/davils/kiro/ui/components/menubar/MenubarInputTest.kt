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

package com.davils.kiro.ui.components.menubar

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.KeyInjectionScope
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menubar.fixture.BarStage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PAGE: String = "page"
private const val FILE: String = "File"
private const val EDIT: String = "Edit"
private const val NEW_TAB: String = "New Tab"
private const val UNDO: String = "Undo"
private const val WRAP: String = "Wrap"

@Composable
private fun Page(onShortcut: () -> Unit) {
    val shortcut = Modifier.onKeyEvent { event ->
        val isShortcut = event.isAltPressed && event.key == Key.One
        if (isShortcut && event.type == KeyEventType.KeyDown) onShortcut()
        isShortcut
    }
    val shown = Modifier.testTag(PAGE).size(300.dp)
    Box(modifier = shortcut.then(shown).focusable())
}

@OptIn(ExperimentalTestApi::class)
private fun staged(block: ComposeUiTest.(BarStage) -> Unit) {
    val stage = BarStage()
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                Column(modifier = Modifier.menubarKeys(stage.state)) {
                    Menubar(state = stage.state, options = stage.options, onLeave = { stage.log += "left" }) {
                        menu(label = "Off", enabled = false) {}
                        menu(label = FILE) { item(label = NEW_TAB, onClick = { stage.log += NEW_TAB }) }
                        menu(label = EDIT) {
                            item(label = UNDO, onClick = { stage.log += UNDO })
                            checkbox(label = WRAP, checked = false, onCheckedChange = { _ -> stage.log += WRAP })
                        }
                    }
                    Page(onShortcut = { stage.log += "shortcut" })
                }
            }
        }
        onNodeWithTag(PAGE).requestFocus()
        block(stage)
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(tag: String = PAGE, keys: KeyInjectionScope.() -> Unit) {
    onNodeWithTag(tag).performKeyInput(keys)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pressOn(label: String, keys: KeyInjectionScope.() -> Unit) {
    onNodeWithText(label).performKeyInput(keys)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class MenubarInputTest : FunSpec({
    context("Alt on its own") {
        test("moves into the first menu that can be opened, and out again") {
            staged { stage ->
                press { pressKey(Key.AltLeft) }
                onNodeWithText(FILE).assertIsFocused()
                stage.state.isActive shouldBe true
                "${stage.state}" shouldBe "MenubarState(isActive=true)"
                onNodeWithText(NEW_TAB).assertDoesNotExist()
                pressOn(FILE) { pressKey(Key.AltLeft) }
                stage.state.isActive shouldBe false
                stage.log shouldBe listOf("left")
            }
        }

        test("does not count when another key or a button of the mouse was pressed with it") {
            staged { stage ->
                press { withKeyDown(Key.AltLeft) { pressKey(Key.One) } }
                press { withKeyDown(Key.CtrlLeft) { pressKey(Key.AltLeft) } }
                press { withKeyDown(Key.AltLeft) { pressKey(Key.CtrlLeft) } }
                press { keyDown(Key.AltLeft) }
                onNodeWithTag(PAGE).performMouseInput { click() }
                press { keyUp(Key.AltLeft) }
                stage.state.isActive shouldBe false
                stage.log shouldBe listOf("shortcut")
            }
        }

        test("shows the letters while it is held") {
            staged { stage ->
                press { keyDown(Key.AltLeft) }
                stage.state.areLettersShown shouldBe true
                press { pressKey(Key.One) }
                stage.state.areLettersShown shouldBe true
                press { keyUp(Key.AltLeft) }
                stage.state.areLettersShown shouldBe false
            }
        }

        test("shows no letters for the mouse until a key is pressed") {
            staged { stage ->
                onNodeWithText(FILE).performClick()
                waitForIdle()
                stage.state.isActive shouldBe true
                stage.state.areLettersShown shouldBe false
                onNodeWithText(FILE).performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                stage.state.areLettersShown shouldBe true
                onNodeWithText(EDIT).performClick()
                waitForIdle()
                onNodeWithText(FILE).performClick()
                waitForIdle()
                stage.state.areLettersShown shouldBe false
            }
        }

        test("does nothing when the menubar does not want it") {
            staged { stage ->
                stage.options = MenubarOptions(isOpenedByAlt = false, isOpenedByF10 = false, hasLetters = false)
                waitForIdle()
                press { pressKey(Key.AltLeft) }
                press { pressKey(Key.F10) }
                press { withKeyDown(Key.AltLeft) { pressKey(Key.F) } }
                stage.state.isActive shouldBe false
            }
        }
    }

    context("the other keys") {
        test("open a menu by its letter and run its first entry") {
            staged { stage ->
                press { withKeyDown(Key.AltLeft) { pressKey(Key.E) } }
                onNodeWithText(UNDO).assertExists()
                pressOn(EDIT) { pressKey(Key.Enter) }
                stage.log shouldBe listOf(UNDO, "left")
                onNodeWithText(UNDO).assertDoesNotExist()
            }
        }

        test("open a menu by its letter alone once the menubar has the focus") {
            staged { stage ->
                press { pressKey(Key.F10) }
                pressOn(FILE) { pressKey(Key.X) }
                onNodeWithText(UNDO).assertDoesNotExist()
                pressOn(FILE) { pressKey(Key.E) }
                onNodeWithText(UNDO).assertExists()
                pressOn(EDIT) { pressKey(Key.Escape) }
                onNodeWithText(UNDO).assertDoesNotExist()
                stage.state.isActive shouldBe true
                pressOn(EDIT) { pressKey(Key.Escape) }
                stage.state.isActive shouldBe false
                stage.log shouldBe listOf("left")
            }
        }

        test("leave alone what nothing answers") {
            staged { stage ->
                press { withKeyDown(Key.ShiftLeft) { pressKey(Key.F10) } }
                press { withKeyDown(Key.AltLeft) { pressKey(Key.X) } }
                press { withKeyDown(Key.AltLeft) { withKeyDown(Key.CtrlLeft) { pressKey(Key.F) } } }
                stage.state.isActive shouldBe false
            }
        }

        test("do not open a menu of a reserved letter") {
            staged { stage ->
                stage.options = MenubarOptions(reservedLetters = setOf('f'))
                waitForIdle()
                press { withKeyDown(Key.AltLeft) { pressKey(Key.F) } }
                stage.state.isActive shouldBe false
                press { withKeyDown(Key.AltLeft) { pressKey(Key.I) } }
                onNodeWithText(NEW_TAB).assertExists()
            }
        }
    }

    context("the end of the work in the menubar") {
        test("comes with a press on the trigger or outside, and with an entry") {
            staged { stage ->
                onNodeWithText(FILE).performClick()
                waitForIdle()
                stage.state.isActive shouldBe true
                onNodeWithText(FILE).performClick()
                waitForIdle()
                stage.log shouldBe listOf("left")
                onNodeWithText(FILE).performClick()
                waitForIdle()
                onNodeWithTag(PAGE).performMouseInput { moveTo(bottomRight) }
                waitForIdle()
                onNodeWithTag(PAGE).performMouseInput { click(bottomRight) }
                waitForIdle()
                stage.log shouldBe listOf("left", "left")
                onNodeWithText(FILE).performClick()
                waitForIdle()
                onNodeWithText(NEW_TAB).performClick()
                waitForIdle()
                stage.log shouldBe listOf("left", "left", NEW_TAB, "left")
            }
        }

        test("comes with a mark only where the menubar says so") {
            staged { stage ->
                onNodeWithText(EDIT).performClick()
                waitForIdle()
                onNodeWithText(WRAP).performClick()
                waitForIdle()
                stage.log shouldBe listOf(WRAP)
                stage.options = MenubarOptions(isClosedByMarks = true)
                waitForIdle()
                onNodeWithText(WRAP).performClick()
                waitForIdle()
                stage.log shouldBe listOf(WRAP, WRAP, "left")
            }
        }

        test("comes when the focus goes elsewhere on its own") {
            staged { stage ->
                stage.state.enter() shouldBe true
                waitForIdle()
                onNodeWithTag(PAGE).requestFocus()
                waitForIdle()
                stage.state.isActive shouldBe false
                stage.log shouldBe emptyList()
            }
        }
    }

    context("a state without a menubar") {
        test("does nothing") {
            val state = MenubarState()
            state.enter() shouldBe false
            state.leave()
            state.isActive shouldBe false
        }
    }
})
