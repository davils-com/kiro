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

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.application.addon.navigation.bench.BACK
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.Picker
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

private const val FORWARD: String = "Forward"

@OptIn(ExperimentalTestApi::class)
class HistoryTest : FunSpec({
    context("a history breadcrumb") {
        test("shows the pages of the stack by title and goes back to the one selected") {
            benchUiTest { bench ->
                setContent { Themed { HistoryBreadcrumb(pages = bench.pages) } }
                onNodeWithText("Home").assertExists()
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                waitFor("Server 1")
                onNodeWithText("Home").performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
            }
        }

        test("folds the pages between the first and the last ones into an ellipsis") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        HistoryBreadcrumb(
                            pages = bench.pages,
                            style = historyBreadcrumbStyle().copy(maxItems = 2),
                        )
                    }
                }
                bench.openServers(count = 3L)
                waitFor("Server 3")
                onNodeWithContentDescription("Earlier pages").performClick()
                waitFor("Server 2")
                onNodeWithText("Server 1").performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
            }
        }

        test("takes the description of its ellipsis from its parameter") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        HistoryBreadcrumb(
                            pages = bench.pages,
                            ellipsisDescription = "Hidden",
                            style = historyBreadcrumbStyle().copy(maxItems = 1),
                        )
                    }
                }
                bench.openServers(count = 2L)
                waitFor("Server 2")
                onNodeWithContentDescription("Hidden").assertExists()
            }
        }
    }

    context("the history buttons") {
        test("are enabled while the stack can go back or forward and move through it") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        Row {
                            BackButton(pages = bench.pages)
                            ForwardButton(pages = bench.pages)
                        }
                    }
                }
                onNodeWithContentDescription(BACK).assertIsNotEnabled()
                onNodeWithContentDescription(FORWARD).assertIsNotEnabled()
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithContentDescription(BACK).assertIsEnabled() }
                        .isSuccess
                }
                onNodeWithContentDescription(BACK).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
                waitUntil(timeoutMillis = WAIT) {
                    runCatching { onNodeWithContentDescription(FORWARD).assertIsEnabled() }.isSuccess
                }
                onNodeWithContentDescription(FORWARD).performClick()
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
            }
        }

        test("take their content and description from their slots, also right to left") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            BackButton(pages = bench.pages, contentDescription = "Previous") { Text("Earlier") }
                            ForwardButton(pages = bench.pages, contentDescription = "Next")
                            BackButton(pages = bench.pages, contentDescription = "Return")
                        }
                    }
                }
                onNodeWithText("Earlier").assertExists()
                onNodeWithContentDescription("Previous").assertExists()
                onNodeWithContentDescription("Next").assertExists()
                onNodeWithContentDescription("Return").assertExists()
            }
        }
    }
})
