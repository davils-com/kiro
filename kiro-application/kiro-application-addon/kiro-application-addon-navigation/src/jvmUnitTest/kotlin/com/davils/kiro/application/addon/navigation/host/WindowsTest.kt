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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val HOME: String = "Home"

private const val CLOSE: String = "Close this window?"

@OptIn(ExperimentalTestApi::class)
class WindowsTest : FunSpec({
    context("the windows of a router") {
        test("show a window the router opens and drop it once the router closed it") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                setContent { desk.Show() }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                val opened = bench.real { router.windows.open(MainWindow, ServerRoute(id = 2)) }
                val second = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, "Server 2") }
                runOnIdle { desk.close(second) }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                bench.router.windows.windows.value shouldBe listOf(bench.window)
                desk.exits shouldBe 0
            }
        }

        test("keep a window open while a leave guard refuses to close it, and close it once it agrees") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                setContent { desk.Show() }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                runOnIdle { desk.close(bench.window) }
                waitFor(CLOSE)
                onNodeWithText("Stay").performClick()
                waitForGone(CLOSE)
                bench.router.windows.windows.value shouldBe listOf(bench.window)
                runOnIdle { desk.close(bench.window) }
                waitFor(CLOSE)
                onNodeWithText("Leave").performClick()
                val open = bench.router.windows.windows
                waitUntil(timeoutMillis = WAIT) { open.value.isEmpty() }
                waitUntil(timeoutMillis = WAIT) { desk.exits == 1 }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles.isEmpty() }
            }
        }

        test("title a window after its top page through the title parameter") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            title = { _, text -> "$text - Desk" },
                            state = { window -> stateOf(window) },
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf("Home - Desk") }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 3)) {} }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf("Server 3 - Desk") }
                val _ = bench.real { pages.back() }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf("Home - Desk") }
            }
        }

        test("bring a window to the front on a focus request and report the focus without a loop") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                setContent { desk.Show() }
                val opened = bench.real { router.windows.open(MainWindow, ServerRoute(id = 4)) }
                val second = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                waitUntil(timeoutMillis = WAIT) { desk.host.titles.size == 2 }
                waitForIdle()
                val first = bench.window
                val before = desk.frameOf(first).focusRequests
                val _ = bench.router.windows.focus(first)
                waitUntil(timeoutMillis = WAIT) { desk.frameOf(first).focusRequests == before + 1 }
                runOnIdle { desk.infoOf(first).isFocused = true }
                waitForIdle()
                desk.chromeOf(first).isFocused shouldBe true
                desk.frameOf(first).focusRequests shouldBe before + 1
                val secondBefore = desk.frameOf(second).focusRequests
                runOnIdle {
                    desk.infoOf(first).isFocused = false
                    desk.infoOf(second).isFocused = true
                }
                waitUntil(timeoutMillis = WAIT) { bench.router.windows.focused.value === second }
                waitForIdle()
                desk.frameOf(second).focusRequests shouldBe secondBefore
                desk.frameOf(first).focusRequests shouldBe before + 1
            }
        }

        test("take the style of the frame and fill the title bar through its slot") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val minimum = DpSize(width = 321.dp, height = 123.dp)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            style = chromeWindowStyle(DesktopPlatform.Linux).copy(minimumSize = minimum),
                            state = { window -> stateOf(window) },
                            titleBar = { _, text -> center { Text("Bar $text") } },
                        )
                    }
                }
                waitFor("Bar Home")
                waitForIdle()
                desk.frameOf(bench.window).limited shouldBe minimum
            }
        }
    }
})
