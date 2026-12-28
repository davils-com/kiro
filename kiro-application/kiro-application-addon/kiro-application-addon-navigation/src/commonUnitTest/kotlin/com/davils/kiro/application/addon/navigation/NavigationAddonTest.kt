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

package com.davils.kiro.application.addon.navigation

import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.fixture.Contributor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.Reports
import com.davils.kiro.application.addon.navigation.fixture.ReportsKind
import com.davils.kiro.application.addon.navigation.fixture.ReportsRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.Sidebar
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.knot.shutdown.ShutdownState
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private val Main = windowKind<NoController>(id = "main") {
    start(Home)
    onLastClosed = LastWindowPolicy.KeepRunning
}

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

class NavigationAddonTest : FunSpec({
    context("the navigation addon") {
        test("opens a window of the first kind once the host started and closes it when the host stops") {
            hosted { scope ->
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home, ServerPage)
                    }
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.routes() shouldBe listOf(HomeRoute)
                window.pages.navigate(ServerPage, ServerRoute(id = 2)).isSuccess shouldBe true
                router.links.linkOf(window)?.text shouldBe "/servers/2"
                host.health().status shouldBe HealthStatus.Up
                router.toString() shouldBe "Router(windows=1)"
                val _ = host.stop()
                router.windows.windows.value shouldBe emptyList()
                window.state.value shouldBe WindowState.Closed
            }
        }

        test("shuts the host down when the last window of a kind that exits closes") {
            hosted { scope ->
                val exiting = windowKind<NoController>(id = "main") { start(Home) }
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(exiting)
                        destinations(Home)
                    }
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                router.windows.close(window)
                host.shutdown.isStarted shouldBe true
                host.state.awaiting { state -> state == HostState.Stopped }
                host.shutdown.state.awaiting { state -> state is ShutdownState.Terminated }
            }
        }

        test("withdraws the destinations, entries, windows and menus of an addon that unloads") {
            hosted { scope ->
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home)
                        fallback(Lock, FilesRoute)
                        destinations(Lock)
                    }
                    install(Contributor)
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val main = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                main.pages.navigate(Reports, ReportsRoute).isSuccess shouldBe true
                val reports = router.windows
                    .open(ReportsKind)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                router.destinations.value shouldBe listOf(Reports, Home, Lock)
                val tree = checkNotNull(router.menuOf(main, Sidebar))
                router.menuOf(main, Sidebar) shouldBe tree
                tree.nodes.value
                    .single()
                    .shouldBeInstanceOf<MenuNode.Item>()
                    .isEnabled shouldBe true
                host.unload(Contributor.id).failureOrNull() shouldBe null
                router.windows.windows.awaiting { found -> reports !in found }
                main.pages.stack.awaiting { stack -> stack.top?.destination == Lock }
                main.routes() shouldBe listOf(HomeRoute, FilesRoute)
                tree.nodes.awaiting { nodes -> nodes.isEmpty() }
                router.destinations.value shouldBe listOf(Home, Lock)
                reports.state.value shouldBe WindowState.Closed
                val _ = host.stop()
            }
        }

        test("is down while a window kind refers to a destination that is not there") {
            hosted { scope ->
                val lost = windowKind<NoController>(id = "lost") {
                    start(Home)
                    destinations(Home, Reports)
                }
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main, lost)
                        destinations(Home)
                    }
                }
                host.start().failureOrNull() shouldBe null
                host.health().status shouldBe HealthStatus.Down
                val _ = host.stop()
            }
        }

        test("gives no menu for a window that is closed or whose kind does not show it") {
            hosted { scope ->
                val other = menuKey("other")
                val limited = windowKind<NoController>(id = "main") {
                    start(Home)
                    menus(Sidebar)
                    onLastClosed = LastWindowPolicy.KeepRunning
                }
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(limited)
                        destinations(Home)
                        menu(Sidebar) { item(Home) }
                    }
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                router.menuOf(window, other) shouldBe null
                checkNotNull(router.menuOf(window, Sidebar)).nodes.value.size shouldBe 1
                router.windows.close(window)
                router.menuOf(window, Sidebar) shouldBe null
                val _ = host.stop()
            }
        }

        test("redirects every window while a condition of the navigation holds") {
            hosted { scope ->
                val locked = MutableStateFlow(false)
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home, Lock)
                        redirectWhen(locked, FilesRoute)
                    }
                }
                host.start().failureOrNull() shouldBe null
                val window = host.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                locked.value = true
                window.pages.stack.awaiting { stack -> stack.top?.route == FilesRoute }
                locked.value = false
                window.pages.stack.awaiting { stack -> stack.top?.route == HomeRoute }
                val _ = host.stop()
            }
        }
    }
})
