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

import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.HomeRoute
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.ServerPage
import com.davils.kiro.application.testing.fixture.ServerRoute
import com.davils.kiro.application.testing.fixture.ServerWindow
import com.davils.kiro.application.testing.fixture.hosted
import com.davils.kiro.application.testing.fixture.routes
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.TimeoutCancellationException
import kotlin.time.Duration.Companion.milliseconds

private val Broken = createAddon<Unit>(id = "com.davils.kiro.broken") {
    start { error("broken") }
}

class TestNavigationTest : FunSpec({
    context("a test navigation") {
        test("starts a host whose navigation opens the first window") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, ServerPage)
                }
                val window = navigation.awaitWindow(MainWindow)
                navigation.awaitWindows(count = 1) shouldBe listOf(window)
                navigation.windows shouldBe listOf(window)
                navigation.host.state.value shouldBe HostState.Running
                window.routes() shouldBe listOf(HomeRoute)
                val result = window.pages.navigate(ServerPage, ServerRoute(id = 3)) {}
                result.isSuccess shouldBe true
                val link = navigation.router.links.linkOf(window)
                link?.text shouldBe "/servers/3"
                navigation.toString() shouldBe "TestNavigation(state=Running)"
                val _ = navigation.stop()
                window.state.value shouldBe WindowState.Closed
                shouldThrow<IllegalStateException> { navigation.router }
            }
        }

        test("waits for a window of a kind among others") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow, ServerWindow)
                    destinations(Home, ServerPage)
                }
                val _ = navigation.awaitWindow(MainWindow)
                val opened = navigation.router.windows
                    .open(ServerWindow)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                navigation.awaitWindow(ServerWindow) shouldBe opened.window
                val _ = navigation.stop()
            }
        }

        test("gives up waiting once the timeout passes") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home)
                }
                val _ = navigation.awaitWindow(MainWindow)
                shouldThrow<TimeoutCancellationException> {
                    navigation.awaitWindows(count = 2, timeout = 50.milliseconds)
                }
                shouldThrow<TimeoutCancellationException> {
                    navigation.awaitWindow(ServerWindow, timeout = 50.milliseconds)
                }
                val _ = navigation.stop()
            }
        }

        test("hands the fake platform to the navigation, which opens a second window outside in a browser") {
            hosted { scope ->
                val platform = FakeWindowPlatform(isMultiWindow = false)
                val navigation = testNavigation(scope, platform = platform) {
                    windows(MainWindow, ServerWindow)
                    destinations(Home, ServerPage)
                }
                val _ = navigation.awaitWindow(MainWindow)
                navigation.platform shouldBe platform
                navigation.router.windows
                    .open(ServerWindow, ServerRoute(id = 9))
                    .shouldBeInstanceOf<WindowOpenResult.External>()
                platform.links.value.map { link -> link.text } shouldBe listOf("/servers/9")
                val _ = navigation.stop()
            }
        }

        test("installs the other addons of the host and fails when the host does not start") {
            hosted { scope ->
                val failure = shouldThrow<IllegalStateException> {
                    testNavigation(scope, host = { install(Broken) }) {
                        windows(MainWindow)
                        destinations(Home)
                    }
                }
                failure.message shouldContain "The host did not start: AddonFailed"
            }
        }
    }
})
