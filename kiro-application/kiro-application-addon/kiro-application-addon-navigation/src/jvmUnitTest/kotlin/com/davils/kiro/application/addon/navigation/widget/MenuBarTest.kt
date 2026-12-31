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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.MenuProbe
import com.davils.kiro.application.addon.navigation.bench.NoFrame
import com.davils.kiro.application.addon.navigation.bench.PICKER_PAGE
import com.davils.kiro.application.addon.navigation.bench.Picker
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
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.widget.internal.FrameWindow
import com.davils.kiro.application.addon.navigation.widget.internal.MenuEntries
import com.davils.kiro.application.addon.navigation.widget.internal.looseOf
import com.davils.kiro.application.addon.navigation.widget.internal.rememberBindings
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.core.translation.LocalFormats
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow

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

private const val SYNC: String = "sync"

private const val HELP: String = "help"

private val Help: ShortcutAction = shortcutAction(HELP, title = HELP) {
    binding(shortcut("H", KeyModifier.Primary))
    isAvailableInDialogs = true
}

private val coveredNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home, Picker, Editor)
    menu(Primary) {
        item(destination = Home, label = "Home")
        action(id = SYNC, label = SYNC, shortcut = shortcut("Y", KeyModifier.Primary)) { _ -> }
        action(Help) { _ -> }
    }
}

@Composable
private fun boundIn(menu: MenuTree): Set<String> {
    val nodes by menu.nodes.collectAsState()
    val bindingOf = rememberBindings(isNative = true)
    val actions = nodes.filterIsInstance<MenuNode.Action>()
    val bound = actions.filter { node -> node.shortcut?.let(bindingOf) != null }
    return bound.map { node -> node.name }.toSet()
}

@Composable
private fun enabledIn(menu: MenuTree): Set<String> {
    val nodes by menu.nodes.collectAsState()
    val entries = MenuEntries(
        menu = menu,
        scope = rememberCoroutineScope(),
        icons = IconResolver.None,
        formats = LocalFormats.current,
        shortcut = { _ -> null },
        isCovered = isWindowCovered(),
        runner = rememberShortcutRunner(),
    )
    val probe = MenuProbe()
    nodes.forEach { node -> entries.add(scope = probe, node = node) }
    return probe.enabled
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

        test("finishes an action whose entry disappears while it runs") {
            val gate = CompletableDeferred<Unit>()
            val steps = MutableStateFlow(0)
            val navigation: NavigationBuilder.() -> Unit = {
                windows(MainWindow)
                destinations(Home)
                menu(Primary) {
                    action(id = SYNC, label = SYNC) { _ ->
                        steps.value = 1
                        gate.await()
                        steps.value = 2
                    }
                }
            }
            benchUiTest(navigation = navigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val shown = MutableStateFlow(true)
                setContent {
                    val isShown by shown.collectAsState()
                    Themed { if (isShown) MenuBar(menu = menu) }
                }
                onNodeWithText("Go").performClick()
                waitFor(SYNC)
                onNodeWithText(SYNC).performClick()
                waitUntil(timeoutMillis = WAIT) { steps.value == 1 }
                shown.value = false
                waitForGone("Go")
                gate.complete(Unit) shouldBe true
                waitUntil(timeoutMillis = WAIT) { steps.value == 2 }
            }
        }

        test("in the menu bar of the system leaves the keys of a text field to the field") {
            val navigation: NavigationBuilder.() -> Unit = {
                windows(MainWindow)
                destinations(Home)
                menu(Primary) {
                    action(Help) { _ -> }
                    action(EditActions.Copy) { _ -> }
                }
            }
            benchUiTest(navigation = navigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val bound = MutableStateFlow(emptySet<String>())
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, menus = listOf(menu)) { bound.value = boundIn(menu) }
                    }
                }
                waitUntil(timeoutMillis = WAIT) { bound.value == setOf(HELP) }
            }
        }

        test("in the menu bar of the system rests while a dialog lies over the window") {
            benchUiTest(navigation = coveredNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val bound = MutableStateFlow(emptySet<String>())
                val enabled = MutableStateFlow(emptySet<String>())
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, menus = listOf(menu)) {
                            bound.value = boundIn(menu)
                            enabled.value = enabledIn(menu)
                            Outlet(pages = bench.pages)
                        }
                    }
                }
                waitForIdle()
                bound.value shouldBe setOf(SYNC, HELP)
                enabled.value shouldBe setOf("Home", SYNC, HELP)
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                waitFor(PICKER_PAGE)
                waitForIdle()
                bound.value shouldBe setOf(HELP)
                enabled.value shouldBe setOf(HELP)
                val _ = bench.real { pages.back() }
                waitForGone(PICKER_PAGE)
                waitForIdle()
                bound.value shouldBe setOf(SYNC, HELP)
                enabled.value shouldBe setOf("Home", SYNC, HELP)
            }
        }

        test("in the menu bar of the system rests while a dialog of the page itself is open, and not under a menu") {
            benchUiTest(navigation = coveredNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val enabled = MutableStateFlow(emptySet<String>())
                val asking = MutableStateFlow(false)
                val choosing = MutableStateFlow(false)
                setContent {
                    val isDialogOpen by asking.collectAsState()
                    val isMenuOpen by choosing.collectAsState()
                    Themed {
                        enabled.value = enabledIn(menu)
                        Dialog(open = isDialogOpen, onOpenChange = {}) {}
                        DropdownMenu(expanded = isMenuOpen, onExpandedChange = {}, trigger = {}) {
                            item(label = "Pick", onClick = {})
                        }
                    }
                }
                choosing.value = true
                waitForIdle()
                enabled.value shouldBe setOf("Home", SYNC, HELP)
                choosing.value = false
                asking.value = true
                waitUntil(timeoutMillis = WAIT) { enabled.value == setOf(HELP) }
                asking.value = false
                waitUntil(timeoutMillis = WAIT) { enabled.value == setOf("Home", SYNC, HELP) }
            }
        }

        test("in the menu bar of the system rests while a page asks whether it may be left") {
            benchUiTest(navigation = coveredNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val enabled = MutableStateFlow(emptySet<String>())
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, menus = listOf(menu)) {
                            enabled.value = enabledIn(menu)
                            Outlet(pages = bench.pages)
                        }
                    }
                }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                val asked = bench.async { pages.back() }
                waitUntil(timeoutMillis = WAIT) { enabled.value == setOf(HELP) }
                bench.pages.confirmation.cancel()
                val _ = bench.real { asked.await() }
                waitUntil(timeoutMillis = WAIT) { enabled.value == setOf("Home", SYNC, HELP) }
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
