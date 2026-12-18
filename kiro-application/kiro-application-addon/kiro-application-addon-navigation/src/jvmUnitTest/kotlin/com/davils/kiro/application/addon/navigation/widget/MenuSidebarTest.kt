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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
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
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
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
        test("shows the menu with groups, badges and the active item and navigates on select") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuSidebar(menu = menu) } }
                onNodeWithText(SERVERS).assertExists()
                onNodeWithText("3").assertExists()
                onNodeWithText("Home").assertIsSelected()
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

        test("takes its header, footer and badge text from its slots") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        MenuSidebar(
                            menu = menu,
                            icons = IconResolver.None,
                            badge = { badge -> "Badge ${badgeText(badge)}" },
                            header = { Text("Top") },
                            footer = { Text("Bottom") },
                        )
                    }
                }
                onNodeWithText("Top").assertExists()
                onNodeWithText("Bottom").assertExists()
                onNodeWithText("Badge 3").assertExists()
            }
        }
    }
})
