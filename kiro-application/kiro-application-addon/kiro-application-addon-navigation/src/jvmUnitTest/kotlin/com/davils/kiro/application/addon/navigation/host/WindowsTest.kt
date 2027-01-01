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
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.standardNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.fixture.MemoryPlace
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRescue
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.MemorySnapshotStore
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.testing.ScreenMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.seconds

private const val HOME: String = "Home"

private const val SEVENTH: String = "Server 7"

private const val SECOND_HEADER: String = "kiro-navigation 2"

private const val FOCUS: String = "focus 0"

private const val MAIN: String = "window main"

private const val ROOT: String = "link /"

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
                val open = bench.router.windows.windows
                runOnIdle { desk.close(bench.window) }
                waitFor(CLOSE)
                onNodeWithText("Leave").performClick()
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

        test("open a restored window where it was, keep it on the screens and report where the user moves it") {
            val store = MemorySnapshotStore(
                listOf(
                    SECOND_HEADER,
                    FOCUS,
                    MAIN,
                    "geometry floating 140 90 900 700",
                    ROOT,
                    MAIN,
                    "geometry maximized 5000 3000 800 600",
                    ROOT,
                    "link /servers/2",
                ).joinToString(separator = "\n"),
            )
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                snapshots(store)
            }
            benchUiTest(navigation = navigation) { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            screens = ScreenMock(),
                            minimumVisible = DpSize(width = 100.dp, height = 100.dp),
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, "Server 2") }
                val first = desk.host.stateTitled(HOME)
                first.position shouldBe WindowPosition(x = 140.dp, y = 90.dp)
                first.size shouldBe DpSize(width = 900.dp, height = 700.dp)
                val second = bench.router.windows.windows.value
                    .last()
                    .geometry
                val centered = WindowGeometry(x = 560, y = 232, width = 800, height = 600, mode = WindowMode.Maximized)
                waitUntil(timeoutMillis = WAIT) { second.value == centered }
                val moved = WindowGeometry(x = 140, y = 90, width = 1000, height = 720)
                runOnIdle { first.size = DpSize(width = 1000.dp, height = 720.dp) }
                waitUntil(timeoutMillis = WAIT) { bench.window.geometry.value == moved }
                mainClock.advanceTimeBy(1.seconds.inWholeMilliseconds)
                runOnIdle { first.placement = WindowPlacement.Fullscreen }
                waitUntil(timeoutMillis = WAIT) {
                    bench.window.geometry.value == moved.copy(mode = WindowMode.Fullscreen)
                }
                val captured = bench.router.snapshot()
                captured.windows.map { window -> window.geometry?.mode } shouldBe listOf(
                    WindowMode.Fullscreen,
                    WindowMode.Maximized,
                )
            }
        }

        test("open a child in the middle of the window it was opened from, each time and wherever that is") {
            val child = windowKind<NoController>(id = "child") {
                start(ServerPage, ServerRoute(id = 7))
            }
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                windows(child)
            }
            benchUiTest(navigation = navigation) { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            screens = ScreenMock(),
                            state = { _ ->
                                rememberChromeWindowState(rememberWindowState(width = 400.dp, height = 300.dp))
                            },
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                val main = desk.host.stateTitled(HOME)
                val places = listOf(100.dp to 200.dp, 900.dp to 400.dp).map { [x, y] ->
                    runOnIdle {
                        main.position = WindowPosition(x = x, y = y)
                        main.size = DpSize(width = 800.dp, height = 600.dp)
                    }
                    val opened = bench.real { router.windows.open(child) }
                    val window = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                    waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, SEVENTH) }
                    val state = desk.host.stateTitled(SEVENTH)
                    val place = state.position
                    runOnIdle { state.position = WindowPosition(x = 5.dp, y = 40.dp) }
                    waitForIdle()
                    val _ = bench.real { router.windows.close(window) }
                    waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                    place
                }
                places shouldBe listOf(
                    WindowPosition(x = 300.dp, y = 350.dp),
                    WindowPosition(x = 1100.dp, y = 550.dp),
                )
            }
        }

        test("open with the size a store kept, in the middle of the window they belong to") {
            val sized = windowKind<NoController>(id = "sized") {
                memory = WindowMemory.Size
                start(ServerPage, ServerRoute(id = 7))
                store { _ -> MemoryPlace(WindowGeometry(x = 5, y = 5, width = 600, height = 500)) }
            }
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                windows(sized)
            }
            benchUiTest(navigation = navigation) { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            screens = ScreenMock(),
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                val main = desk.host.stateTitled(HOME)
                runOnIdle {
                    main.position = WindowPosition(x = 100.dp, y = 200.dp)
                    main.size = DpSize(width = 800.dp, height = 600.dp)
                }
                bench.real { router.windows.open(sized) }.shouldBeInstanceOf<WindowOpenResult.Opened>()
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, SEVENTH) }
                val state = desk.host.stateTitled(SEVENTH)
                state.size shouldBe DpSize(width = 600.dp, height = 500.dp)
                state.position shouldBe WindowPosition(x = 200.dp, y = 250.dp)
            }
        }

        test("open a child at the place a snapshot kept when its kind keeps it") {
            val child = windowKind<NoController>(id = "child") {
                memory = WindowMemory.Keep
                start(ServerPage, ServerRoute(id = 7))
            }
            val store = MemorySnapshotStore(
                listOf(
                    SECOND_HEADER,
                    FOCUS,
                    MAIN,
                    "geometry floating 140 90 900 700",
                    ROOT,
                    "window child",
                    "geometry floating 60 70 400 300",
                    "link /servers/7",
                ).joinToString(separator = "\n"),
            )
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                windows(child)
                snapshots(store)
            }
            benchUiTest(navigation = navigation) { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            screens = ScreenMock(),
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, SEVENTH) }
                desk.host.stateTitled(SEVENTH).position shouldBe WindowPosition(x = 60.dp, y = 70.dp)
            }
        }

        test("open a kept place that is out of reach where the kind says, and shrink it to the screen") {
            val nearest = windowKind<NoController>(id = "nearest") {
                memory = WindowMemory.Keep
                rescue = WindowRescue.Nearest
                start(ServerPage, ServerRoute(id = 7))
            }
            val fresh = windowKind<NoController>(id = "fresh") {
                memory = WindowMemory.Keep
                rescue = WindowRescue.Origin
                start(ServerPage, ServerRoute(id = 8))
            }
            val large = windowKind<NoController>(id = "large") {
                memory = WindowMemory.Keep
                isFitted = false
                start(ServerPage, ServerRoute(id = 9))
            }
            val store = MemorySnapshotStore(
                listOf(
                    "kiro-navigation 3",
                    FOCUS,
                    "place nearest floating 5000 3000 800 600",
                    "place fresh floating 5000 3000 800 600",
                    "place large floating 0 32 3000 2000",
                    MAIN,
                    "geometry floating 0 32 3000 2000",
                    ROOT,
                ).joinToString(separator = "\n"),
            )
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                windows(nearest, fresh, large)
                snapshots(store)
            }
            benchUiTest(navigation = navigation) { bench ->
                val desk = Desk(bench.router)
                setContent {
                    desk.Show {
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            screens = ScreenMock(),
                            minimumVisible = DpSize(width = 100.dp, height = 100.dp),
                            state = { _ ->
                                rememberChromeWindowState(rememberWindowState(width = 400.dp, height = 300.dp))
                            },
                        )
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME) }
                val kinds = listOf(nearest, fresh, large)
                kinds.forEach { kind ->
                    bench.real { router.windows.open(kind) }.shouldBeInstanceOf<WindowOpenResult.Opened>()
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles.size == kinds.size + 1 }
                desk.host.stateTitled(HOME).size shouldBe DpSize(width = 1920.dp, height = 1000.dp)
                desk.host.stateTitled(SEVENTH).position shouldBe WindowPosition(x = 1120.dp, y = 432.dp)
                desk.host.stateTitled("Server 8").size shouldBe DpSize(width = 400.dp, height = 300.dp)
                desk.host.stateTitled("Server 9").size shouldBe DpSize(width = 3000.dp, height = 2000.dp)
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
