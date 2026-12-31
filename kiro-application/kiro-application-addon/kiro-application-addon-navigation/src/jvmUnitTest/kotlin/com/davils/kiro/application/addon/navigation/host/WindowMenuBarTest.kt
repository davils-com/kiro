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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.host.internal.MenuBarHost
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.CopyOnWriteArrayList

private const val FILE: String = "File"
private const val SYNC: String = "sync"
private const val PRINT: String = "print"
private const val OTHER: String = "other"
private val narrow: Dp = 240.dp

private val Print: ShortcutAction = shortcutAction(PRINT, title = PRINT)

private fun navigation(log: MutableList<String>): NavigationBuilder.() -> Unit = {
    windows(BarWindow)
    destinations(Home)
    menu(Primary) { item(destination = Home, label = "Home") }
    menu(Bar) {
        group(label = FILE) {
            action(id = SYNC, label = SYNC, shortcut = shortcut("Y", KeyModifier.Primary)) { _ -> log += SYNC }
            command(Save)
            command(Print)
        }
        group(label = "Alternatives") { action(id = OTHER, label = OTHER) { _ -> log += OTHER } }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun barred(block: BarStage.() -> Unit) {
    val log = CopyOnWriteArrayList<String>()
    benchUiTest(navigation = navigation(log), kind = BarWindow) { bench ->
        BarStage(test = this, bench = bench, log = log).block()
    }
}

@OptIn(ExperimentalTestApi::class)
class WindowMenuBarTest : FunSpec({
    context("the menu bar of the windows") {
        test("stands in the title bar, starts what the window handles and gives the focus back") {
            barred {
                show()
                onNodeWithText(FILE).performClick()
                waitFor(Save.id)
                onNodeWithText(PRINT).assertIsNotEnabled()
                onNodeWithText(Save.id).performClick()
                logged(Save.id)
                onNodeWithTag(STAGE_PAGE).assertIsFocused()
            }
        }

        test("opens with Alt from the content, and Escape gives the focus back") {
            barred {
                show()
                onNodeWithTag(STAGE_PAGE).performKeyInput { pressKey(Key.AltLeft) }
                waitForIdle()
                onNodeWithText(FILE).assertIsFocused()
                onNodeWithText(FILE).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithTag(STAGE_PAGE).assertIsFocused()
            }
        }

        test("binds the shortcuts of its menu once, also in a window that does not show it") {
            barred {
                show { _ -> false }
                onNodeWithText(FILE).assertDoesNotExist()
                onNodeWithTag(STAGE_PAGE).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.Y) } }
                logged(SYNC)
                onNodeWithTag(STAGE_PAGE).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.S) } }
                logged(SYNC, Save.id)
            }
        }

        test("becomes one button where the title bar has no room for its menus") {
            barred {
                show(width = narrow)
                onNodeWithText(FILE).assertDoesNotExist()
                onNodeWithTag(STAGE_PAGE).performKeyInput { pressKey(Key.F10) }
                waitForIdle()
                log shouldBe emptyList()
            }
        }

        test("is not drawn on macOS, where the content of every window hands it to the system") {
            val log = CopyOnWriteArrayList<String>()
            benchUiTest(navigation = navigation(log), kind = BarWindow) { bench ->
                val bar = WindowMenuBar(key = Bar, isShown = { _ -> false })
                val shell = shellOf(log)
                val mac = DesktopPlatform.MacOs
                val host = MenuBarHost(bar = bar, router = bench.router, shell = shell, platform = mac)
                val none = MenuBarHost(bar = null, router = bench.router, shell = shell, platform = mac)
                (none.shell === shell) shouldBe true
                listOf(host, none).map { found -> found.isDrawnIn(bench.window) } shouldBe listOf(false, false)
                setContent {
                    Themed {
                        WindowContent(router = bench.router, window = bench.window, shell = host.shell)
                    }
                }
                waitFor(STAGE_PAGE)
                onNodeWithText(FILE).assertExists()
                "$bar $host" shouldBe "WindowMenuBar(bar) MenuBarHost(bar)"
            }
        }
    }
})
