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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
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

private const val BAR: String = "bar"
private const val FILE: String = "File"
private const val EDIT: String = "Edit"
private const val NEW_TAB: String = "New Tab"
private const val UNDO: String = "Undo"
private const val MENUS: String = "Menus"
private const val ALL: String = "All menus"

@OptIn(ExperimentalTestApi::class)
private fun staged(collapse: MenubarCollapse, block: ComposeUiTest.(BarStage) -> Unit) {
    val stage = BarStage(MenubarOptions(collapse = collapse))
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                Box(modifier = Modifier.menubarKeys(stage.state).width(stage.width)) {
                    Menubar(modifier = Modifier.testTag(BAR), state = stage.state, options = stage.options) {
                        menu(label = FILE) { item(label = NEW_TAB, onClick = { stage.log += NEW_TAB }) }
                        menu(label = EDIT) { item(label = UNDO, onClick = { stage.log += UNDO }) }
                    }
                }
            }
        }
        waitForIdle()
        block(stage)
    }
}

@OptIn(ExperimentalTestApi::class)
class MenubarCollapseTest : FunSpec({
    context("a menubar that collapses") {
        test("writes its menus out as long as they fit, and not one point less") {
            staged(MenubarCollapse.WhenNarrow) { stage ->
                onNodeWithText(FILE).assertExists()
                val bounds = onNodeWithTag(BAR).getUnclippedBoundsInRoot()
                val needed = bounds.right - bounds.left
                stage.width = needed
                waitForIdle()
                onNodeWithText(EDIT).assertExists()
                onNodeWithContentDescription(MENUS).assertDoesNotExist()
                stage.width = needed - 1.dp
                waitForIdle()
                onNodeWithText(EDIT).assertDoesNotExist()
                onNodeWithContentDescription(MENUS).assertExists()
                stage.width = needed
                waitForIdle()
                onNodeWithText(EDIT).assertExists()
            }
        }

        test("holds the menus as submenus of one button") {
            staged(MenubarCollapse.Always) { stage ->
                onNodeWithContentDescription(MENUS).performClick()
                waitForIdle()
                onNodeWithText(EDIT).performClick()
                waitForIdle()
                onNodeWithText(UNDO).performClick()
                waitForIdle()
                stage.log shouldBe listOf(UNDO)
                stage.state.isActive shouldBe false
                onNodeWithText(EDIT).assertDoesNotExist()
            }
        }

        test("opens the submenu of a letter") {
            staged(MenubarCollapse.Always) { stage ->
                stage.state.enter() shouldBe true
                waitForIdle()
                val button = onNodeWithContentDescription(MENUS)
                button.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.E) } }
                waitForIdle()
                onNodeWithText(UNDO).assertExists()
                onNodeWithText(NEW_TAB).assertDoesNotExist()
            }
        }

        test("goes through its submenus with the keyboard and back") {
            staged(MenubarCollapse.Always) { stage ->
                val button = onNodeWithContentDescription(MENUS)
                stage.state.enter() shouldBe true
                waitForIdle()
                button.assertIsFocused()
                button.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                onNodeWithText(FILE).assertExists()
                button.performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                onNodeWithText(NEW_TAB).assertExists()
            }
        }

        test("says what its options say") {
            staged(MenubarCollapse.Always) { stage ->
                stage.options = MenubarOptions(collapse = MenubarCollapse.Always, collapsedLabel = ALL)
                waitForIdle()
                onNodeWithContentDescription(ALL).requestFocus()
                onNodeWithContentDescription(ALL).assertIsFocused()
            }
        }
    }
})
