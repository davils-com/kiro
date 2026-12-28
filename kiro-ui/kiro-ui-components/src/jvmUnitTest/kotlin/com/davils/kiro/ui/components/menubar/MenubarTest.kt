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

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val VIEW: String = "View"
private const val ZOOM: String = "Zoom"

private const val FILE: String = "File"
private const val EDIT: String = "Edit"
private const val NEW_TAB: String = "New Tab"
private const val UNDO: String = "Undo"

@OptIn(ExperimentalTestApi::class)
class MenubarTest : FunSpec({
    context("styles") {
        test("are bordered bars of the medium control size with small rounded triggers") {
            val light = Theme.light()
            val style = MenubarStyles.Default.resolve(light, MenubarVariant.Default)

            style.height shouldBe light.sizes.md.height
            style.border.color shouldBe light.colors.stroke.default
            style.triggerShape shouldBe RoundedCornerShape(light.radii.sm)
            style.triggerActive shouldBe light.colors.fill.soft
            style.sideOffset shouldBe light.spacing(steps = 2f)
            style.alignOffset shouldBe -light.spacing(steps = 1f)
        }

        test("have neither a border nor the padding inside it as a plain bar") {
            val light = Theme.light()
            val framed = MenubarStyles.Default.resolve(light, MenubarVariant.Default)
            val plain = MenubarStyles.Default.resolve(light, MenubarVariant.Plain)

            plain.border shouldBe Border(width = Dp.Hairline, color = Color.Transparent)
            plain shouldBe framed.copy(padding = Dp.Hairline, border = plain.border)
        }

        test("follow the density of the theme") {
            val light = Theme.light()
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            MenubarStyles.Default.resolve(compact, MenubarVariant.Default).height shouldBe compact.sizes.md.height
        }
    }

    context("menubar") {
        test("opens a menu by click, switches by hover and runs an item") {
            val clicked = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar {
                            menu(label = FILE) { item(label = NEW_TAB, onClick = { record(NEW_TAB) }) }
                            menu(label = EDIT) { item(label = UNDO, onClick = { record(UNDO) }) }
                            menu(label = "Help", enabled = false) { item(label = "About", onClick = {}) }
                        }
                    }
                }

                onNodeWithText(FILE).performClick()
                waitForIdle()
                onNodeWithText(NEW_TAB).assertExists()
                onNodeWithText(EDIT).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(UNDO).performClick()
                waitForIdle()
            }

            clicked shouldBe UNDO
        }

        test("moves between menus and items with the keyboard") {
            val clicked = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar {
                            menu(label = FILE) { item(label = NEW_TAB, onClick = { record(NEW_TAB) }) }
                            menu(label = EDIT) { item(label = UNDO, onClick = { record(UNDO) }) }
                        }
                    }
                }

                val file = onNodeWithText(FILE)
                file.requestFocus()
                file.pressChord(Key.DirectionRight)
                waitForIdle()
                file.assertIsFocused()
                file.performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                val edit = onNodeWithText(EDIT)
                edit.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                edit.performKeyInput { pressKey(Key.DirectionLeft) }
                waitForIdle()
                onNodeWithText(NEW_TAB).assertExists()
                onNodeWithText(FILE).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(NEW_TAB).assertDoesNotExist()
                onNodeWithText(FILE).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNodeWithText(FILE).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            clicked shouldBe NEW_TAB
        }
    }

    context("keyboard") {
        test("goes on from the trigger that has the focus") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar {
                            menu(label = FILE) { item(label = NEW_TAB, onClick = {}) }
                            menu(label = EDIT) { item(label = UNDO, onClick = {}) }
                            menu(label = VIEW) { item(label = ZOOM, onClick = {}) }
                        }
                    }
                }

                onNodeWithText(EDIT).requestFocus()
                onNodeWithText(EDIT).performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                onNodeWithText(VIEW).assertIsFocused()
            }
        }

        test("survives the end of the menu that is open") {
            var isShown by mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar {
                            menu(label = FILE) { item(label = NEW_TAB, onClick = {}) }
                            if (isShown) menu(label = EDIT) { item(label = UNDO, onClick = {}) }
                        }
                    }
                }

                onNodeWithText(EDIT).performClick()
                waitForIdle()
                isShown = false
                waitForIdle()
                onNodeWithText(FILE).requestFocus()
                onNodeWithText(FILE).performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                onNodeWithText(NEW_TAB).assertExists()
            }
        }
    }
})
