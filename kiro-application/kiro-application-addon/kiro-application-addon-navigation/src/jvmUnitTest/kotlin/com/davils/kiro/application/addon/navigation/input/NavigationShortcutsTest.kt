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

package com.davils.kiro.application.addon.navigation.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.Picker
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.widget.MenuBar
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.addon.shortcut.keymap.RebindResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

private const val EDITOR: String = "navigation.open.editor"

private val Bar = Shell {
    menu(Secondary)?.let { menu -> MenuBar(menu) }
    Outlet(modifier = Modifier)
}

private val HoldPage: Destination<HoldRoute, NoController> = destination(id = "hold", path = "hold") {
    content { _ -> Text("Held") }
    decode { HoldRoute }
}

private fun routesOf(window: WindowHandle): List<Route> {
    val entries = window.pages.stack.value.entries
    return entries.map { entry -> entry.route }
}

private suspend fun <T> detached(dispatcher: CoroutineDispatcher = Dispatchers.Default, block: suspend () -> T): T =
    withContext(dispatcher) { block() }

private fun Keymap.action(id: String): ShortcutAction = actions.value.first { action -> action.id == id }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key, isPrimary: Boolean = false) {
    val focused = onAllNodes(isFocused())
    val last = focused[focused.fetchSemanticsNodes().lastIndex]
    last.performKeyInput {
        if (isPrimary) withKeyDown(PrimaryKey) { pressKey(key) }
        if (!isPrimary) pressKey(key)
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun withShortcuts(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    configure: NavigationBuilder.() -> Unit = menuNavigation,
    test: suspend ComposeUiTest.(TestNavigation, WindowHandle, Keymap) -> Unit,
) {
    runComposeUiTest {
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        try {
            val navigation = withContext(dispatcher) {
                testNavigation(scope = scope, host = { install(Shortcuts) }, configure = configure)
            }
            val window = withContext(dispatcher) { navigation.awaitWindow(MainWindow) }
            val keymap = checkNotNull(navigation.router.keymap)
            setContent {
                Themed {
                    WindowContent(
                        router = navigation.router,
                        window = window,
                        shell = Bar,
                        shortcuts = setOf(Primary, Secondary),
                    )
                }
            }
            waitForIdle()
            test(navigation, window, keymap)
            val _ = withContext(dispatcher) { navigation.stop() }
        } finally {
            scope.cancel()
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class NavigationShortcutsTest : FunSpec({
    test("the keymap knows the actions of the navigation and of its menus before a window needs them") {
        withShortcuts { _, _, keymap ->
            val actions = keymap.actions.value
            val ids = actions.map { action -> action.id }
            ids shouldContainAll NavigationActions.ALL.map { action -> action.id }
            ids shouldContainAll listOf(EDITOR, "open.picker", "navigation.menu.primary.servers.detail")
            val findings = keymap.findings.value
            findings.filter { finding -> finding.rival != null }.shouldBeEmpty()
        }
    }

    test("a changed binding starts the entry of the menu, and the old one does not") {
        withShortcuts { _, window, keymap ->
            val changed: KeySequence = sequence(shortcut("F9"))
            detached { keymap.rebind(keymap.action(EDITOR), listOf(changed)) } shouldBe RebindResult.Applied
            waitForIdle()
            press(Key.E, isPrimary = true)
            routesOf(window) shouldBe listOf(HomeRoute)
            press(Key.F9)
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() == EditorRoute }
        }
    }

    test("the keys work after the addon of the shortcuts was started anew") {
        withShortcuts { navigation, window, keymap ->
            val _ = detached { navigation.host.reload(Shortcuts) {} }
            waitUntil(timeoutMillis = WAIT) { navigation.router.keymap !== keymap }
            val fresh = checkNotNull(navigation.router.keymap)
            waitUntil(timeoutMillis = WAIT) {
                val ids = fresh.actions.value.map { action -> action.id }
                ids.containsAll(NavigationActions.ALL.map { action -> action.id } + EDITOR)
            }
            waitForIdle()
            press(Key.E, isPrimary = true)
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() == EditorRoute }
        }
    }

    test("the keys of the menus rest while a condition holds the window") {
        val locked = MutableStateFlow(false)
        val runs = MutableStateFlow(0)
        val navigation: NavigationBuilder.() -> Unit = {
            menuNavigation()
            destinations(HoldPage)
            menu(Primary) {
                action(id = "app.sync", label = "Sync", shortcut = shortcut("F8")) { _ -> runs.value += 1 }
            }
            redirectWhen(condition = locked, to = HoldRoute)
        }
        withShortcuts(configure = navigation) { _, window, _ ->
            press(Key.F8)
            waitUntil(timeoutMillis = WAIT) { runs.value == 1 }
            locked.value = true
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() == HoldRoute }
            waitForIdle()
            press(Key.F8)
            press(Key.E, isPrimary = true)
            routesOf(window).last() shouldBe HoldRoute
            runs.value shouldBe 1
            locked.value = false
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() != HoldRoute }
            waitUntil(timeoutMillis = WAIT) { window.pages.hold.value == null }
            waitForIdle()
            press(Key.F8)
            waitUntil(timeoutMillis = WAIT) { runs.value == 2 }
        }
    }

    test("an open dialog holds the shortcuts of the window") {
        withShortcuts { _, window, _ ->
            val _ = detached { window.pages.navigate(Picker, PickerRoute) {} }
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() == PickerRoute }
            waitForIdle()
            onNodeWithText("Picker page", substring = true).assertExists()
            press(Key.E, isPrimary = true)
            routesOf(window) shouldBe listOf(HomeRoute, PickerRoute)
            press(Key.Escape)
            waitUntil(timeoutMillis = WAIT) { routesOf(window) == listOf(HomeRoute) }
            waitForIdle()
            press(Key.E, isPrimary = true)
            waitUntil(timeoutMillis = WAIT) { routesOf(window).last() == EditorRoute }
        }
    }
})
