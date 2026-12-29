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

import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.ServerWindow
import com.davils.kiro.application.testing.fixture.hosted
import com.davils.kore.core.identity.UuidV7
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

class FakeWindowHandleTest : FunSpec({
    context("a fake window handle") {
        test("is an open window of its kind with idle pages and an id no router knows") {
            val window = FakeWindowHandle(kind = MainWindow)

            window.kind shouldBe MainWindow
            window.title.value.literal shouldBe ""
            window.state.value shouldBe WindowState.Open
            window.geometry.value shouldBe null
            window.parent shouldBe null
            window.pages.stack.value shouldBe BackStack.EMPTY
            window.id shouldNotBe FakeWindowHandle(kind = MainWindow).id
            window.toString() shouldBe "FakeWindowHandle(main, ${window.id}, Open)"
        }

        test("takes its title, state, geometry and id from the test") {
            val id = WindowId(UuidV7.random())
            val pages = RecordingPageRouter()
            val geometry = WindowGeometry(x = 0, y = 0, width = 640, height = 480)
            val window = FakeWindowHandle(
                kind = MainWindow,
                pages = pages,
                title = "Servers",
                id = id,
                geometry = geometry,
            )

            window.id shouldBe id
            window.pages shouldBe pages
            window.title.value.literal shouldBe "Servers"
            window.updateTitle("Server 3")
            window.title.value.literal shouldBe "Server 3"
            window.updateState(WindowState.Closing)
            window.state.value shouldBe WindowState.Closing
            window.geometry.value shouldBe geometry
            window.updateGeometry(geometry.copy(mode = WindowMode.Maximized))
            window.geometry.value?.mode shouldBe WindowMode.Maximized
            window.updateGeometry(null)
            window.geometry.value shouldBe null
        }

        test("has the controller the test gives it, found by its kind only") {
            val window = FakeWindowHandle(kind = MainWindow, controller = NoController)

            window.controllerOf(MainWindow) shouldBe NoController
            window.controllerOf(ServerWindow) shouldBe null
            FakeWindowHandle(kind = MainWindow).controllerOf(MainWindow) shouldBe null
        }

        test("passes a focus request to those who collect them") {
            hosted { scope ->
                val window = FakeWindowHandle(kind = MainWindow)
                val request = scope.async(start = CoroutineStart.UNDISPATCHED) { window.focusRequests.first() }

                window.requestFocus()

                request.await() shouldBe Unit
            }
        }

        test("shows the pages of a real window") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home)
                }
                val real = navigation.awaitWindow(MainWindow)
                val window = FakeWindowHandle(kind = MainWindow, pages = real.pages)

                val top = window.pages.stack.value.top
                top?.destination shouldBe Home
                navigation.router.windows.focus(window) shouldBe false
                val _ = navigation.stop()
            }
        }
    }
})
