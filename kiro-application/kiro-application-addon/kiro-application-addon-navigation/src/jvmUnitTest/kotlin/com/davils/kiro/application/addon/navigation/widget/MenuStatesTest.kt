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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NOTES: String = "Notes"
private val resting: List<String> = listOf(MenuStates.SAVE, MenuStates.EXPORT)
private val working: List<String> = listOf(MenuStates.PRINT, MenuStates.BY_NAME)

@OptIn(ExperimentalTestApi::class)
private fun shown(widget: @Composable (MenuTree) -> Unit, block: ComposeUiTest.(MenuStates) -> Unit) {
    val states = MenuStates()
    benchUiTest(navigation = states.navigation) { bench: Bench ->
        val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
        setContent {
            Themed {
                NavigationInput(pages = bench.pages, menus = listOf(menu)) {
                    ShortcutHandler(MenuStates.Print) { states.log += MenuStates.PRINT }
                    widget(menu)
                }
            }
        }
        waitFor(MenuStates.VIEW)
        block(states)
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.open(entry: String) {
    onNodeWithText(MenuStates.VIEW).performClick()
    waitFor(entry)
}

@OptIn(ExperimentalTestApi::class)
class MenuStatesTest : FunSpec({
    context("the states of a menu in a menu bar") {
        test("mark what is on, and disable what does nothing now") {
            shown(widget = { menu -> MenuBar(menu = menu) }) { states ->
                open(MenuStates.WRAP)
                onNodeWithText(MenuStates.WRAP).assertIsOff()
                resting.forEach { label -> onNodeWithText(label).assertIsNotEnabled() }
                working.forEach { label -> onNodeWithText(label).assertIsEnabled() }
                onNodeWithText(MenuStates.WRAP).performClick()
                waitUntil(timeoutMillis = WAIT) { states.wrapped.value }
                states.saved.value = true
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithText(MenuStates.SAVE).assertIsEnabled() }.isSuccess
                }
                onNodeWithText(MenuStates.WRAP).assertIsOn()
            }
        }

        test("start what handles a command in the window") {
            shown(widget = { menu -> MenuBar(menu = menu) }) { states ->
                open(MenuStates.PRINT)
                onNodeWithText(MenuStates.PRINT).performClick()
                waitUntil(timeoutMillis = WAIT) { states.log == listOf(MenuStates.PRINT) }
            }
        }

        test("follow a list while the menu is open") {
            shown(widget = { menu -> MenuBar(menu = menu) }) { states ->
                open(MenuStates.REPORT)
                states.recent.value = listOf(NOTES)
                waitFor(NOTES)
                waitForGone(MenuStates.REPORT)
                onNodeWithText(NOTES).performClick()
                waitUntil(timeoutMillis = WAIT) { states.log == listOf(NOTES) }
            }
        }
    }

    context("the states of a menu in a sidebar") {
        test("disable what does nothing now, and start the rest") {
            shown(widget = { menu -> MenuSidebar(menu = menu) }) { states ->
                resting.forEach { label -> onNodeWithText(label).assertIsNotEnabled() }
                onNodeWithText(MenuStates.PRINT).performClick()
                waitUntil(timeoutMillis = WAIT) { states.log == listOf(MenuStates.PRINT) }
                onNodeWithText(MenuStates.WRAP).performClick()
                waitUntil(timeoutMillis = WAIT) { states.wrapped.value }
                states.log shouldBe listOf(MenuStates.PRINT)
            }
        }
    }
})
