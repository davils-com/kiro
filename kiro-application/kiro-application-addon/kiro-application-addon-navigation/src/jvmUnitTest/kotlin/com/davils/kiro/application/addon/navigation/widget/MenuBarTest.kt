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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.NoFrame
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.SERVER_ONE
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.ServerShortcut
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.widget.internal.FrameWindow
import com.davils.kiro.application.addon.navigation.widget.internal.looseOf
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val looseNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home, ServerPage)
    menu(Primary) {
        separator()
        item(destination = Home, label = "Home")
        separator()
        group(label = "Servers") { item(ServerRoute(id = 2), label = "Two") }
        separator()
        item(ServerRoute(id = 1), label = SERVER_ONE, shortcut = ServerShortcut)
        separator()
    }
}

@OptIn(ExperimentalTestApi::class)
class MenuBarTest : FunSpec({
    context("a menu bar") {
        test("puts the loose items into a first menu and each group into a menu of its own") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuBar(menu = menu) } }
                onNodeWithText("Servers").performClick()
                waitFor(SERVER_ONE)
                onNodeWithText(shortcutText(ServerShortcut)).assertExists()
                onNodeWithText(SERVER_ONE).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                onNodeWithText("Go").performClick()
                waitFor("Pick")
                onNodeWithText(shortcutText(shortcut("P", KeyModifier.Alt))).assertExists()
                onNodeWithText("Pick").performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == PickerRoute }
            }
        }

        test("takes the name of the loose menu and the text of the shortcuts from its parameters") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        MenuBar(
                            menu = menu,
                            icons = IconResolver.None,
                            looseLabel = "Start",
                            shortcut = { found -> "Key ${found.shortcuts.first().key}" },
                        )
                    }
                }
                onNodeWithText("Start").performClick()
                waitFor("Key P")
            }
        }

        test("keeps the separators of the top that lie between two loose entries") {
            benchUiTest(navigation = looseNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val loose = looseOf(menu.nodes.value)
                loose.map { node -> node::class.simpleName } shouldBe listOf("Item", "Separator", "Item")
                setContent { Themed { MenuBar(menu = menu) } }
                onNodeWithText("Go").performClick()
                waitFor(SERVER_ONE)
                onNodeWithText(shortcutText(ServerShortcut)).assertExists()
            }
        }

        test("draws through the frame of the window when the host provides one") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Secondary))
                setContent { Themed { NoFrame.FrameWindow(platform = DesktopPlatform.Linux) { MenuBar(menu = menu) } } }
                onNodeWithText("Go").performClick()
                waitFor("Edit")
                onNodeWithText(shortcutText(shortcut("E", KeyModifier.Primary))).assertExists()
            }
        }
    }
})
