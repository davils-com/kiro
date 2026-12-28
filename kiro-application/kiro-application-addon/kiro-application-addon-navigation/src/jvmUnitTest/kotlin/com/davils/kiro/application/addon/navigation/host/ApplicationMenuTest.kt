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

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.host.internal.isLastClosed
import com.davils.kiro.application.addon.navigation.host.internal.linkTextOf
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.FakeWindowHandle
import com.davils.kiro.ui.window.application.LocalDesktopHandlers
import com.davils.kiro.ui.window.testing.DesktopMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList

private const val QUIT: String = "Quit the application?"

@OptIn(ExperimentalTestApi::class)
private fun pathOf(text: String): FilePath = checkNotNull(FilePath.parseOrNull(text, PathStyle.Posix))

class ApplicationMenuTest : FunSpec({
    context("the link of the system") {
        test("loses its scheme, authority and fragment and keeps its encoded path and query") {
            linkTextOf(URI("kiro://app/servers/3?tab=logs#top")) shouldBe "/servers/3?tab=logs"
            linkTextOf(URI("kiro://app/a%20b")) shouldBe "/a%20b"
            linkTextOf(URI("kiro://app")) shouldBe "/"
            linkTextOf(URI("kiro:/servers/3")) shouldBe "/servers/3"
            linkTextOf(URI("kiro:servers")) shouldBe "servers"
        }
    }

    context("the last window") {
        test("ends the application only when the last kind exits on its last window") {
            val tray = windowKind<NoController>(id = "tray") {
                start(Home)
                onLastClosed = LastWindowPolicy.KeepRunning
            }
            val exiting = FakeWindowHandle(kind = MainWindow)
            val staying = FakeWindowHandle(kind = tray)
            isLastClosed(previous = listOf(exiting), current = emptyList()) shouldBe true
            isLastClosed(previous = listOf(staying), current = emptyList()) shouldBe false
            isLastClosed(previous = emptyList(), current = emptyList()) shouldBe false
            isLastClosed(previous = listOf(exiting, staying), current = listOf(exiting)) shouldBe false
        }
    }

    context("the application menu of a router") {
        test("opens a link the system opens with the application in the router") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val desktop = DesktopMock()
                val results = CopyOnWriteArrayList<LinkResult>()
                setContent {
                    CompositionLocalProvider(LocalDesktopHandlers provides desktop) {
                        desk.Show {
                            DefaultWindows()
                            ApplicationMenu(router = router, onLink = { result -> results += result })
                        }
                    }
                }
                waitForIdle()
                desktop.hasOpenUriHandler shouldBe true
                runOnIdle { desktop.open(URI("kiro://app/servers/3#details")) }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 3)) }
                waitUntil(timeoutMillis = WAIT) { results.size == 1 }
                results.single().isSuccess shouldBe true
                runOnIdle { desktop.open(URI("kiro:servers")) }
                waitUntil(timeoutMillis = WAIT) { results.size == 2 }
                results.last().shouldBeInstanceOf<LinkResult.Rejected>()
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 3))
            }
        }

        test("quits once every window closed and keeps running while a leave guard refuses") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val desktop = DesktopMock()
                setContent {
                    CompositionLocalProvider(LocalDesktopHandlers provides desktop) {
                        desk.Show {
                            DefaultWindows()
                            ApplicationMenu(router = router)
                        }
                    }
                }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                runOnIdle { desktop.requestQuit() }
                waitFor(QUIT)
                onNodeWithText("Stay").performClick()
                waitUntil(timeoutMillis = WAIT) { desktop.quitAnswers == listOf(false) }
                waitForGone(QUIT)
                val open = bench.router.windows.windows
                runOnIdle { desktop.requestQuit() }
                waitFor(QUIT)
                onNodeWithText("Leave").performClick()
                waitUntil(timeoutMillis = WAIT) { desktop.quitAnswers == listOf(false, true) }
                open.value shouldBe emptyList()
            }
        }

        test("passes About, Settings and the files of the system on and shows windows with their defaults") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val desktop = DesktopMock()
                val calls = CopyOnWriteArrayList<String>()
                setContent {
                    CompositionLocalProvider(LocalDesktopHandlers provides desktop) {
                        desk.Show {
                            Windows(router = router, shell = PageShell)
                            ApplicationMenu(
                                router = router,
                                onAbout = { calls += "about" },
                                onSettings = { calls += "settings" },
                                onOpenFiles = { files -> calls += "files ${files.size}" },
                                onReopen = null,
                            )
                        }
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf("Home") }
                runOnIdle {
                    desktop.showAbout()
                    desktop.showSettings()
                    desktop.open(listOf(pathOf("/a"), pathOf("/b")))
                }
                calls shouldBe listOf("about", "settings", "files 2")
                desktop.hasReopenHandler shouldBe false
            }
        }

        test("brings the focused window to the front when the application is activated again") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val desktop = DesktopMock()
                setContent {
                    CompositionLocalProvider(LocalDesktopHandlers provides desktop) {
                        desk.Show {
                            DefaultWindows()
                            ApplicationMenu(router = router)
                        }
                    }
                }
                waitForIdle()
                val before = desk.frameOf(bench.window).focusRequests
                runOnIdle { desktop.reopen() }
                waitUntil(timeoutMillis = WAIT) { desk.frameOf(bench.window).focusRequests == before + 1 }
            }
        }
    }
})
