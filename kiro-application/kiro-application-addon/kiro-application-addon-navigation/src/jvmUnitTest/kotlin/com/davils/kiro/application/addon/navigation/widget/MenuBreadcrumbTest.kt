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

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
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
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.ui.components.breadcrumb.breadcrumbStyle
import io.kotest.core.spec.style.FunSpec

private const val SERVERS: String = "Servers"

private const val SERVER_TWO: String = "Server two"

private const val TRAIL: String = "trail"
private const val ROOT: String = "Everything"

@OptIn(ExperimentalTestApi::class)
class MenuBreadcrumbTest : FunSpec({
    context("a menu breadcrumb") {
        test("shows the groups above the active item and follows the page") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuBreadcrumb(menu = menu) } }
                onNodeWithText("Home").assertHasNoClickAction()
                onNodeWithText(SERVERS).assertDoesNotExist()
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 2)) {} }
                waitFor(SERVER_TWO)
                onNodeWithText(SERVERS).assertHasClickAction()
                onNodeWithText("More").assertHasClickAction()
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitForGone(SERVERS)
            }
        }

        test("opens the entries of a group and goes to the one chosen") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuBreadcrumb(menu = menu) } }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 2)) {} }
                waitFor(SERVERS)
                onNodeWithText(SERVERS).performClick()
                waitFor(SERVER_ONE)
                onNodeWithText(SERVER_ONE).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == ServerRoute(id = 1) }
                waitForGone("More")
            }
        }

        test("starts with its root, which opens the whole menu") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent { Themed { MenuBreadcrumb(menu = menu, root = ROOT) } }
                onNodeWithText(ROOT).performClick()
                waitFor("Pick")
                onNodeWithText("Pick").performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, PickerRoute) }
            }
        }

        test("shows plain steps when it does not branch") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        MenuBreadcrumb(
                            menu = menu,
                            modifier = Modifier.testTag(TRAIL),
                            root = ROOT,
                            isBranching = false,
                            icons = IconResolver.None,
                            style = breadcrumbStyle(),
                        )
                    }
                }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                waitFor(SERVER_ONE)
                onNodeWithTag(TRAIL).assertExists()
                onNodeWithText(ROOT).assertHasNoClickAction()
                onNodeWithText(SERVERS).assertHasNoClickAction()
            }
        }
    }
})
