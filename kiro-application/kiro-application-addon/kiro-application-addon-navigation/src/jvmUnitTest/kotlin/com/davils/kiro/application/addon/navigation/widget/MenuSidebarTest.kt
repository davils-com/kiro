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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Charts
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.SERVER_ONE
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.entries
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SERVER: String = "server"

private const val COUNT: Int = 4

private const val CHARTS: String = "Charts"

private const val SERVER_TWO: String = "Server two"

private const val SERVERS: String = "Servers"

private const val NOTHING: String = "Nothing found"

private const val MENU: String = "menu"

private const val HOME: String = "Home"

private const val TOGGLE: String = "Toggle"

private const val EDGE: String = "Resize the sidebar"

private fun labelOf(node: MenuNode): String = when (node) {
    is MenuNode.Item -> node.label.literal.orEmpty()
    is MenuNode.Action -> node.label.literal.orEmpty()
    is MenuNode.Command -> node.label.literal.orEmpty()
    is MenuNode.Group -> node.label.literal.orEmpty()
    is MenuNode.Separator -> ""
}

private val disabledNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home, ServerPage)
    menu(Primary) {
        group(label = "Reports") {
            item(destination = Charts, label = CHARTS)
            separator()
            group(label = SERVERS) {
                item(ServerRoute(id = 1), label = SERVER_ONE)
                separator()
                item(ServerRoute(id = 2), label = SERVER_TWO)
            }
        }
    }
}

private val actionNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home)
    menu(Primary) {
        action(id = "toggle", label = TOGGLE, onSelect = {})
    }
}

@OptIn(ExperimentalTestApi::class)
class MenuSidebarTest : FunSpec({
    context("an icon resolver") {
        test("finds Lucide icons by name and nothing else") {
            IconResolver.Lucide.resolve(IconKey(SERVER))?.name shouldBe SERVER
            IconResolver.Lucide.resolve(IconKey("no-such-icon")) shouldBe null
            IconResolver.None.resolve(IconKey(SERVER)) shouldBe null
            Lucide.entries.size shouldNotBe 0
        }
    }

    context("a badge") {
        test("reads as its number, a dot or its text") {
            badgeText(Badge.Count(COUNT)) shouldBe "$COUNT"
            badgeText(Badge.Dot) shouldBe "\u2022"
            badgeText(Badge.Text("new")) shouldBe "new"
        }
    }

    context("a menu sidebar") {
        test("has an edge to resize it only when it is asked for one") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                var isResizable by mutableStateOf(false)
                setContent { Themed { MenuSidebar(menu = menu, isResizable = isResizable) } }
                onNodeWithContentDescription(EDGE).assertDoesNotExist()
                isResizable = true
                waitForIdle()
                onNodeWithContentDescription(EDGE).assertExists()
            }
        }

        test("shows the menu with groups, badges and the active item and navigates on select") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuSidebar(menu = menu) } }
                onNodeWithText(SERVERS).assertExists()
                onNodeWithText("3").assertExists()
                onNodeWithText(HOME).assertIsSelected()
                onNodeWithText(SERVER_ONE).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithText(SERVER_ONE).assertIsSelected() }
                        .isSuccess
                }
                onNodeWithText("More").performClick()
                waitFor(SERVER_TWO)
                onNodeWithText("Pick").performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == PickerRoute }
            }
        }

        test("selects nothing while a page is shown that is not in the menu") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuSidebar(menu = menu) } }
                onNodeWithText(HOME).assertIsSelected()
                val _ = bench.real { pages.setStack(listOf(ServerRoute(id = 99))) }
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithText(HOME).assertIsNotSelected() }.isSuccess
                }
            }
        }

        test("selects no entry on a click while the page that is shown is not in the menu") {
            benchUiTest(navigation = actionNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuSidebar(menu = menu) } }
                onNodeWithText(TOGGLE).performClick()
                waitForIdle()
                onNodeWithText(TOGGLE).assertIsNotSelected()
            }
        }

        test("draws an item whose destination the window cannot show as disabled and leaves it alone") {
            benchUiTest(navigation = disabledNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuSidebar(menu = menu) } }
                onNodeWithText(CHARTS).assertIsNotEnabled()
                onNodeWithText(CHARTS).performClick()
                waitForIdle()
                bench.routes() shouldBe listOf(HomeRoute)
                onNodeWithText(SERVERS).performClick()
                waitFor(SERVER_TWO)
                onNodeWithText(SERVER_TWO).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 2)) }
            }
        }

        test("narrows the menu through its filter, opens what it shows and fills an empty menu from its slot") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                var query: String? by mutableStateOf("two")
                setContent {
                    Themed {
                        MenuSidebar(
                            menu = menu,
                            filter = query?.let { needle -> { node -> labelOf(node).contains(needle) } },
                            empty = { Text(NOTHING) },
                        )
                    }
                }
                waitFor(SERVER_TWO)
                onNodeWithText(SERVERS).assertExists()
                onNodeWithText(HOME).assertDoesNotExist()
                onNodeWithText(SERVER_ONE).assertDoesNotExist()
                onNodeWithText("Open drawer").assertDoesNotExist()
                query = SERVERS
                waitFor(SERVER_ONE)
                onNodeWithText(HOME).assertDoesNotExist()
                query = "no such entry"
                waitFor(NOTHING)
                onNodeWithText(SERVERS).assertDoesNotExist()
                query = null
                waitFor(HOME)
                onNodeWithText(NOTHING).assertDoesNotExist()
                onNodeWithText(SERVER_ONE).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
            }
        }

        test("shows its groups as branches that collapse, open at first and opened again by a filter") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                var query: String? by mutableStateOf(null)
                setContent {
                    Themed {
                        MenuSidebar(
                            menu = menu,
                            groups = MenuSidebarGroups.Collapsible,
                            filter = query?.let { needle -> { node -> labelOf(node).contains(needle) } },
                            groupBadge = { group, count -> "${group.label.literal.orEmpty()} has $count" },
                            empty = { Text(NOTHING) },
                        )
                    }
                }
                waitFor(SERVER_TWO)
                onNodeWithText("Servers has 4").assertExists()
                onNodeWithText("More has 2").assertExists()
                onNodeWithText(HOME).assertIsSelected()
                onNodeWithText(SERVERS).performClick()
                waitForGone(SERVER_ONE)
                query = "one"
                waitFor(SERVER_ONE)
                onNodeWithText("Servers has 1").assertExists()
                onNodeWithText(SERVER_ONE).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                query = "no such entry"
                waitFor(NOTHING)
            }
        }

        test("opens its groups as they say and keeps what the user chose while a menu comes and goes") {
            val navigation: NavigationBuilder.() -> Unit = {
                windows(MainWindow)
                destinations(Home, ServerPage)
                menu(Primary) {
                    item(Home, label = "Home")
                    group(label = SERVERS, id = "servers", isInitiallyOpen = false) {
                        item(ServerRoute(id = 1), label = SERVER_ONE)
                    }
                }
            }
            benchUiTest(navigation = navigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                var isLimited by mutableStateOf(false)
                setContent {
                    Themed {
                        MenuSidebar(
                            menu = menu,
                            groups = MenuSidebarGroups.Collapsible,
                            filter = { node: MenuNode -> labelOf(node) == "Home" }.takeIf { isLimited },
                        )
                    }
                }
                onNodeWithText(SERVER_ONE).assertDoesNotExist()
                onNodeWithText(SERVERS).performClick()
                waitFor(SERVER_ONE)
                isLimited = true
                waitForGone(SERVERS)
                isLimited = false
                waitFor(SERVER_ONE)
            }
        }

        test("takes its header, footer and badge text from its slots") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        MenuSidebar(
                            menu = menu,
                            modifier = Modifier.testTag(MENU),
                            collapsible = SidebarCollapsible.None,
                            groups = MenuSidebarGroups.Labelled,
                            filter = { _ -> true },
                            icons = IconResolver.None,
                            badge = { badge -> "Badge ${badgeText(badge)}" },
                            groupBadge = { _, count -> "$count inside" },
                            style = menuSidebarStyle(),
                            header = { Text("Top") },
                            empty = { Text(NOTHING) },
                            footer = { Text("Bottom") },
                        )
                    }
                }
                onNodeWithTag(MENU).assertExists()
                onNodeWithText("Top").assertExists()
                onNodeWithText("Bottom").assertExists()
                onNodeWithText("Badge 3").assertExists()
            }
        }
    }
})
