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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.SidebarShell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.initialFocus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "first"

private const val SECOND: String = "second"

private const val CHOSEN: String = "chosen"

private val Side = menuKey("side")

private val List: Destination<HomeRoute, NoController> = destination(id = "list", path = "") {
    content { _ ->
        Column {
            Button(onClick = {}, Modifier.testTag(FIRST)) { Text("First") }
            Button(onClick = {}, Modifier.testTag(SECOND)) { Text("Second") }
        }
    }
    decode { HomeRoute }
    title { _ -> "List" }
}

private val Detail: Destination<ServerRoute, NoController> = destination(id = "detail", path = "detail/{id}") {
    content { _ ->
        Column {
            Button(onClick = {}) { Text("Other") }
            Button(onClick = {}, Modifier.testTag(CHOSEN).initialFocus()) { Text("Chosen") }
        }
    }
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { server -> set(id, server.id) }
    decode { ServerRoute(id = get(id)) }
    title { _ -> "Detail" }
}

private val Focused: WindowKind<NoController> = windowKind(id = "focused") {
    start(List)
    menus(Side)
}

private val focusNavigation: NavigationBuilder.() -> Unit = {
    windows(Focused)
    destinations(List, Detail)
    menu(Side) { item(List, label = "Entry") }
}

private const val BESIDE: String = "beside"

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class OutletFocusTest : FunSpec({
    test("a new page takes the focus and a back gives it to the element that had it") {
        benchUiTest(navigation = focusNavigation, kind = Focused) { bench ->
            setContent { Themed { NavigationInput(pages = bench.pages) { Outlet(pages = bench.pages) } } }
            waitForIdle()
            onNode(isFocused()).assertExists()
            press(Key.Tab)
            onNodeWithTag(FIRST).assertIsFocused()
            onNodeWithTag(SECOND).requestFocus()
            val _ = bench.real { pages.navigate(Detail, ServerRoute(id = 1)) {} }
            waitUntil(timeoutMillis = WAIT) { bench.routes().size == 2 }
            waitForIdle()
            onNodeWithTag(CHOSEN).assertIsFocused()
            val _ = bench.real { pages.back() }
            waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
            waitForIdle()
            onNodeWithTag(SECOND).assertIsFocused()
        }
    }

    test("a new page leaves the focus where it is while the outlet does not move it") {
        benchUiTest(navigation = focusNavigation, kind = Focused) { bench ->
            setContent {
                Themed {
                    Column {
                        Box(modifier = Modifier.testTag(BESIDE).size(8.dp).focusable())
                        Outlet(pages = bench.pages, isFocusMoved = false)
                    }
                }
            }
            onNodeWithTag(BESIDE).requestFocus()
            val _ = bench.real { pages.navigate(Detail, ServerRoute(id = 1)) {} }
            waitUntil(timeoutMillis = WAIT) { bench.routes().size == 2 }
            waitForIdle()
            onNodeWithTag(CHOSEN).assertExists()
            onNodeWithTag(BESIDE).assertIsFocused()
        }
    }

    test("F6 moves between the sidebar, the toolbar and the page") {
        benchUiTest(navigation = focusNavigation, kind = Focused) { bench ->
            setContent {
                Themed { WindowContent(router = bench.router, window = bench.window, shell = SidebarShell(Side)) }
            }
            waitForIdle()
            onNodeWithTag(SECOND).requestFocus()
            press(Key.F6)
            press(Key.Tab)
            onNodeWithText("Entry").assertExists()
            press(Key.F6)
            press(Key.F6)
            onNodeWithTag(SECOND).assertIsFocused()
            bench.routes() shouldBe listOf(HomeRoute)
        }
    }
})
