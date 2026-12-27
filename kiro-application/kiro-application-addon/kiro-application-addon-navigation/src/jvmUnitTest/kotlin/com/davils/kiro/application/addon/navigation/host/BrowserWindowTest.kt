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

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.application.addon.navigation.bench.HOME_PAGE
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.fixture.FakeBrowser
import com.davils.kiro.application.addon.navigation.fixture.Visit
import com.davils.kiro.application.addon.navigation.host.internal.BrowserWindow
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.stack.navigate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class BrowserWindowTest : FunSpec({
    context("the window in the browser") {
        test("goes on drawing while the browser takes no changes, and writes the address later") {
            benchUiTest { bench ->
                val browser = FakeBrowser(url = "/")
                setContent {
                    Themed {
                        BrowserWindow(
                            router = bench.router,
                            shell = PageShell,
                            modifier = Modifier,
                            title = { _, text -> text },
                            shortcuts = emptySet(),
                            leaveDialog = { _, _ -> },
                            browser = browser,
                            basePath = "",
                        )
                    }
                }
                waitFor(HOME_PAGE)
                waitUntil(timeoutMillis = WAIT) { browser.visit == Visit(marker = 0, url = "/") }
                browser.capacity.value = 0
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 8)) {} }
                waitFor("Server page 8")
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 9)) {} }
                waitFor("Server page 9")
                browser.visits.value shouldBe listOf(Visit(marker = 0, url = "/"))
                browser.capacity.value = Int.MAX_VALUE
                waitUntil(timeoutMillis = WAIT) { browser.visit == Visit(marker = 2, url = "/servers/9") }
            }
        }

        test("shows the window, titles the document, writes the history and shows nothing once it closed") {
            benchUiTest { bench ->
                val browser = FakeBrowser(url = "/app/")
                setContent {
                    Themed {
                        BrowserWindow(
                            router = bench.router,
                            shell = PageShell,
                            modifier = Modifier,
                            title = { _, text -> "$text - Console" },
                            shortcuts = setOf(Primary),
                            leaveDialog = { request, confirmation ->
                                LeaveDialog(
                                    request = request,
                                    onLeave = confirmation::confirm,
                                    onStay = confirmation::cancel,
                                )
                            },
                            browser = browser,
                            basePath = "/app",
                        )
                    }
                }
                waitFor(HOME_PAGE)
                waitUntil(timeoutMillis = WAIT) { browser.visits.value == listOf(Visit(marker = 0, url = "/app/")) }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 8)) {} }
                waitUntil(timeoutMillis = WAIT) { browser.position.value == 1 }
                browser.visit shouldBe Visit(marker = 1, url = "/app/servers/8")
                waitUntil(timeoutMillis = WAIT) { browser.titles.value.lastOrNull() == "Server 8 - Console" }
                browser.titles.value.first() shouldBe "Home - Console"
                browser.focuses.value shouldBe 1
                val _ = bench.real { router.windows.close(window) }
                waitForGone("Server page 8")
                waitUntil(timeoutMillis = WAIT) { browser.listening == 0 }
            }
        }
    }
})
