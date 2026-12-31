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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.bench.HOME_PAGE
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.workspace.fixture.ActionProbe
import com.davils.kiro.application.addon.navigation.workspace.fixture.PRESS
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioTest
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.components.docking.layout.DockSplit
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ONE: String = "Open one"
private const val TWO: String = "Open two"
private const val FIRST_PAGE: String = "Server page 1"
private const val SECOND_PAGE: String = "Server page 2"
private const val CONSOLE_PAGE: String = "Console page"

@OptIn(ExperimentalTestApi::class)
class WorkspaceActionsTest : FunSpec({
    context("the keys of the workspace") {
        test("close the tab in front and leave the keyboard in the next one") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.keys(key = Key.W, held = listOf(PrimaryKey))
                waitFor(FIRST_PAGE)
                waitForIdle()
                onNodeWithTag("$PRESS 1").assertIsFocused()
                scene.keys(key = Key.W, held = listOf(PrimaryKey))
                waitFor(HOME_PAGE)
                scene.layout.views shouldBe listOf("messages", "console")
            }
        }

        test("go through the tabs in a circle") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.keys(key = Key.Tab, held = listOf(Key.CtrlLeft))
                scene.tab("Server 1").assertIsSelected()
                onNodeWithTag("$PRESS 1").assertIsFocused()
                scene.keys(key = Key.Tab, held = listOf(Key.CtrlLeft, Key.ShiftLeft))
                scene.tab("Server 2").assertIsSelected()
                scene.keys(key = Key.PageDown, held = listOf(Key.CtrlLeft))
                scene.tab("Server 1").assertIsSelected()
                scene.keys(key = Key.PageUp, held = listOf(Key.CtrlLeft))
                scene.tab("Server 2").assertIsSelected()
            }
        }

        test("put the tab beside and below the others, but never one that is alone") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.chord(Key.DirectionRight)
                scene.groups shouldHaveSize 1
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.chord(Key.DirectionRight)
                scene.groups shouldBe listOf(listOf("#1"), listOf("#2"))
                val _ = scene.layout.root.shouldBeInstanceOf<DockSplit>()
                scene.open(entry = "Open editor", page = "Editor page")
                scene.keys(key = Key.Tab, held = listOf(Key.CtrlLeft))
                scene.chord(Key.DirectionDown)
                scene.groups shouldBe listOf(listOf("#1"), listOf("#3"), listOf("#2"))
            }
        }

        test("open the tab in a window of its own and bring it back") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.press(1)
                scene.chord(Key.O)
                val part = scene.parts.single().part
                scene.within(part = part, text = "Pressed 1 of 1").assertExists()
                scene.within(part = part, text = "Pressed 1 of 1").performClick()
                scene.chord(Key.O)
                scene.parts.single().part shouldBe part
                scene.chord(Key.I)
                scene.parts.shouldBeEmpty()
                scene.within(part = null, text = "Pressed 2 of 1").assertExists()
            }
        }

        test("can only be started while they have something to do") {
            val probe = ActionProbe()
            studioTest(shell = probe.shell) { scene, _ ->
                probe.able().shouldBeEmpty()
                scene.open(entry = ONE, page = FIRST_PAGE)
                probe.able() shouldBe listOf(WorkspaceActions.Close, WorkspaceActions.Detach)
                scene.open(entry = TWO, page = SECOND_PAGE)
                probe.able() shouldBe WorkspaceActions.ALL - WorkspaceActions.Attach - WorkspaceActions.HideTools
                scene.icon("Console").performClick()
                waitFor(CONSOLE_PAGE)
                probe.able() shouldBe WorkspaceActions.ALL - WorkspaceActions.Attach
            }
        }

        test("hide every tool window") {
            studioTest { scene, _ ->
                scene.icon("Messages").performClick()
                scene.icon("Console").performClick()
                waitFor(CONSOLE_PAGE)
                scene.keys(key = Key.F12, held = listOf(PrimaryKey, Key.ShiftLeft))
                waitForGone(CONSOLE_PAGE)
                onNodeWithText("Messages of 7").assertDoesNotExist()
            }
        }
    }
})
