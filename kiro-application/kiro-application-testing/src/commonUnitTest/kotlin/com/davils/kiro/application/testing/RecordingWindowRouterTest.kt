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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.ServerPage
import com.davils.kiro.application.testing.fixture.ServerRoute
import com.davils.kiro.application.testing.fixture.ServerWindow
import com.davils.kiro.application.testing.fixture.hosted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

private val GEOMETRY: WindowGeometry = WindowGeometry(x = 10, y = 20, width = 800, height = 600)

class RecordingWindowRouterTest : FunSpec({
    context("an idle recording window router") {
        test("has no windows and answers every request as a platform without windows") {
            val windows = RecordingWindowRouter()
            val window = FakeWindowHandle(kind = MainWindow)

            windows.windows.value shouldBe emptyList()
            windows.focused.value shouldBe null
            windows.open(ServerWindow, ServerRoute(id = 2)) shouldBe WindowOpenResult.Unsupported
            windows.close(window) shouldBe WindowCloseResult.NotOpen
            windows.closeAll() shouldBe WindowCloseResult.Closed
            windows.focus(window) shouldBe false
            windows.reportGeometry(window, GEOMETRY) shouldBe false
            windows.calls.value shouldBe listOf(
                WindowCall.Open(kind = ServerWindow, route = ServerRoute(id = 2)),
                WindowCall.Close(window),
                WindowCall.CloseAll(LeaveReason.Exit),
                WindowCall.Focus(window),
                WindowCall.ReportGeometry(window = window, geometry = GEOMETRY),
            )
            windows.toString() shouldBe "RecordingWindowRouter(calls=5, delegate=WindowRouter(idle))"
            windows.clear()
            windows.calls.value shouldBe emptyList()
        }
    }

    context("a recording window router with a delegate") {
        test("records the requests while the real router answers them") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow, ServerWindow)
                    destinations(Home, ServerPage)
                }
                val main = navigation.awaitWindow(MainWindow)
                val windows = RecordingWindowRouter(navigation.router.windows)

                windows.windows shouldBe navigation.router.windows.windows
                windows.focused shouldBe navigation.router.windows.focused
                val server = windows
                    .open(ServerWindow)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                windows.focus(main) shouldBe true
                windows.focused.value shouldBe main
                windows.reportGeometry(main, GEOMETRY) shouldBe true
                main.geometry.value shouldBe GEOMETRY
                windows.close(server) shouldBe WindowCloseResult.Closed
                server.state.value shouldBe WindowState.Closed
                windows.closeAll(LeaveReason.Exit) shouldBe WindowCloseResult.Closed
                windows.calls.value shouldBe listOf(
                    WindowCall.Open(kind = ServerWindow, route = null),
                    WindowCall.Focus(main),
                    WindowCall.ReportGeometry(window = main, geometry = GEOMETRY),
                    WindowCall.Close(server),
                    WindowCall.CloseAll(LeaveReason.Exit),
                )
                val _ = navigation.stop()
            }
        }
    }

    context("window calls") {
        test("are equal by their values, windows by identity, and show no route values") {
            val main = FakeWindowHandle(kind = MainWindow)
            val other = FakeWindowHandle(kind = MainWindow)
            val open = WindowCall.Open(kind = ServerWindow, route = ServerRoute(id = 4))

            open shouldBe WindowCall.Open(kind = ServerWindow, route = ServerRoute(id = 4))
            open shouldNotBe WindowCall.Open(kind = ServerWindow, route = null)
            open.hashCode() shouldBe WindowCall.Open(kind = ServerWindow, route = ServerRoute(id = 4)).hashCode()
            open.toString() shouldBe "Open(server, ServerRoute)"
            WindowCall.Open(kind = MainWindow, route = null).toString() shouldBe "Open(main, start)"
            WindowCall.Close(main) shouldBe WindowCall.Close(main)
            WindowCall.Close(main) shouldNotBe WindowCall.Close(other)
            WindowCall.Close(main).hashCode() shouldBe main.hashCode()
            WindowCall.Close(main).toString() shouldBe "Close(${main.id})"
            WindowCall.Focus(main) shouldBe WindowCall.Focus(main)
            WindowCall.Focus(main) shouldNotBe WindowCall.Focus(other)
            WindowCall.Focus(main).hashCode() shouldBe main.hashCode()
            WindowCall.Focus(main).toString() shouldBe "Focus(${main.id})"
            WindowCall.CloseAll(LeaveReason.Exit) shouldBe WindowCall.CloseAll(LeaveReason.Exit)
            WindowCall.CloseAll(LeaveReason.Exit) shouldNotBe WindowCall.CloseAll(LeaveReason.Revoked)
            WindowCall.CloseAll(LeaveReason.Exit).hashCode() shouldBe LeaveReason.Exit.hashCode()
            WindowCall.CloseAll(LeaveReason.Exit).toString() shouldBe "CloseAll(Exit)"
            val report = WindowCall.ReportGeometry(window = main, geometry = GEOMETRY)
            report shouldBe WindowCall.ReportGeometry(window = main, geometry = GEOMETRY)
            report shouldNotBe WindowCall.ReportGeometry(window = other, geometry = GEOMETRY)
            report shouldNotBe WindowCall.ReportGeometry(window = main, geometry = GEOMETRY.copy(x = 1))
            report.hashCode() shouldBe WindowCall.ReportGeometry(window = main, geometry = GEOMETRY).hashCode()
            report.toString() shouldBe "ReportGeometry(${main.id}, $GEOMETRY)"
        }
    }
})
