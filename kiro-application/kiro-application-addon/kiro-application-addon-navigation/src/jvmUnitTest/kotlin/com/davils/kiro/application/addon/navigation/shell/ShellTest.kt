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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.BACK
import com.davils.kiro.application.addon.navigation.bench.HOME_PAGE
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.SERVER_ONE
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.FakeWindowHandle
import com.davils.kiro.application.testing.RecordingPageRouter
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.MutableStateFlow

private const val LOCKED: String = "Locked"

private const val SERVER_SIX: String = "Server 6"

private const val PAGES: Long = 6L

private val LockPage: Destination<LockRoute, NoController> = destination(id = "lock", path = "lock") {
    content { _ -> Text("Lock page") }
    decode { LockRoute }
    title { _ -> LOCKED }
}

private val Labelled = Shell {
    Column {
        Text("Window ${window.kind.id}")
        Text("Menu ${menu(Primary) == null}")
        Text("Pages ${pages.stack.value.entries.size}")
        Outlet()
    }
}

@OptIn(ExperimentalTestApi::class)
class ShellTest : FunSpec({
    context("a window content") {
        test("draws a shell against a fake window without a router") {
            val window = FakeWindowHandle(kind = MainWindow)
            runComposeUiTest {
                setContent { Themed { WindowContent(window = window, shell = Labelled) } }
                onNodeWithText("Window main").assertExists()
                onNodeWithText("Menu true").assertExists()
                onNodeWithText("Pages 0").assertExists()
            }
        }

        test("draws the ready shells against a fake window") {
            val pages = RecordingPageRouter()
            val window = FakeWindowHandle(kind = MainWindow, pages = pages)
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            WindowContent(window = window, shell = SidebarShell(Primary))
                            WindowContent(window = window, shell = TabbedShell(Primary))
                            WindowContent(window = window, shell = PlainShell())
                        }
                    }
                }
                waitForIdle()
                pages.calls.value shouldBe emptyList()
            }
        }
    }

    context("a sidebar shell") {
        test("shows the menu, the history buttons and the breadcrumb and navigates from the menu") {
            benchUiTest(navigation = menuNavigation) { bench ->
                setContent {
                    Themed {
                        WindowContent(
                            router = bench.router,
                            window = bench.window,
                            shell = SidebarShell(Primary),
                        )
                    }
                }
                onNodeWithContentDescription(BACK).assertIsNotEnabled()
                onNodeWithText(HOME_PAGE).assertExists()
                onNodeWithText(SERVER_ONE).performClick()
                waitFor("Server page 1")
                waitFor("Server 1")
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
            }
        }
    }

    context("a shell of a window that a condition holds") {
        test("shows nothing of the pages under the page of the condition until it ends") {
            val locked = MutableStateFlow(false)
            val navigation: NavigationBuilder.() -> Unit = {
                menuNavigation()
                destinations(LockPage)
                redirectWhen(condition = locked, to = LockRoute)
            }
            benchUiTest(navigation = navigation) { bench ->
                setContent {
                    Themed {
                        WindowContent(router = bench.router, window = bench.window, shell = SidebarShell(Primary))
                    }
                }
                bench.openServers(count = PAGES)
                waitFor(SERVER_SIX)
                locked.value = true
                waitFor(LOCKED)
                waitForGone(SERVER_ONE)
                onNodeWithText(SERVER_SIX).assertDoesNotExist()
                onNodeWithText(HOME_PAGE).assertDoesNotExist()
                onNodeWithContentDescription("Earlier pages").assertDoesNotExist()
                locked.value = false
                waitFor(SERVER_SIX)
                waitFor(SERVER_ONE)
                onNodeWithContentDescription("Earlier pages").assertExists()
            }
        }
    }

    context("a tabbed shell") {
        test("shows the items of the menu as tabs with the active one selected") {
            benchUiTest(navigation = menuNavigation) { bench ->
                setContent {
                    Themed {
                        WindowContent(
                            router = bench.router,
                            window = bench.window,
                            shell = TabbedShell(Primary),
                            shortcuts = setOf(Secondary),
                        )
                    }
                }
                onNodeWithText("Home").assertIsSelected()
                onNodeWithText("Server two").performClick()
                waitFor("Server page 2")
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithText("Server two").assertIsSelected() }
                        .isSuccess
                }
            }
        }
    }

    context("the ready shells") {
        test("are equal by their menu and style") {
            val style = ShellStyles.Default.resolve(Theme.light())
            SidebarShell(Primary) shouldBe SidebarShell(Primary)
            SidebarShell(Primary) shouldNotBe SidebarShell(Secondary)
            SidebarShell(Primary).hashCode() shouldBe SidebarShell(Primary).hashCode()
            SidebarShell(Primary, style).toString() shouldBe "SidebarShell(primary, isStyled=true)"
            TabbedShell(Primary) shouldBe TabbedShell(Primary)
            TabbedShell(Primary) shouldNotBe TabbedShell(Primary, style)
            TabbedShell(Primary).hashCode() shouldBe TabbedShell(Primary).hashCode()
            TabbedShell(Primary).toString() shouldBe "TabbedShell(primary, isStyled=false)"
            PlainShell() shouldBe PlainShell()
            PlainShell(style) shouldNotBe PlainShell()
            PlainShell().hashCode() shouldBe PlainShell().hashCode()
            PlainShell().toString() shouldBe "PlainShell(isStyled=false)"
        }
    }
})
