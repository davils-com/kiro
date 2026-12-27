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

import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.addon.navigation.stack.resultKey
import com.davils.kiro.application.addon.navigation.stack.setStack
import com.davils.kiro.application.testing.fixture.EditorRoute
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.HomeRoute
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.Picker
import com.davils.kiro.application.testing.fixture.PickerRoute
import com.davils.kiro.application.testing.fixture.ServerPage
import com.davils.kiro.application.testing.fixture.ServerRoute
import com.davils.kiro.application.testing.fixture.awaiting
import com.davils.kiro.application.testing.fixture.editor
import com.davils.kiro.application.testing.fixture.hosted
import com.davils.kiro.application.testing.fixture.routes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

private const val CALLS: Int = 7

private val Picked = resultKey<String>("picked")

private val Other = resultKey<String>("other")

private fun forResultOf(key: ResultKey<String>): PageCall.NavigateForResult = PageCall.NavigateForResult(
    destination = Picker,
    route = PickerRoute,
    key = key,
    options = NavigationOptions.DEFAULT,
)

class RecordingPageRouterTest : FunSpec({
    context("an idle recording page router") {
        test("keeps an empty stack and answers every request without a page") {
            val pages = RecordingPageRouter()

            pages.stack.value shouldBe BackStack.EMPTY
            pages.confirmation.pending.value shouldBe null
            pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe NavigationResult.NotFound
            pages.navigate(HomeRoute) shouldBe NavigationResult.NotFound
            pages.back() shouldBe NavigationResult.NoHistory
            pages.forward() shouldBe NavigationResult.NoHistory
            pages.setStack(HomeRoute) shouldBe NavigationResult.NotFound
            pages.navigateForResult(Picker, PickerRoute, Picked) shouldBe PageResult.Dismissed
            pages.toString() shouldBe "RecordingPageRouter(calls=6, delegate=PageRouter(idle))"
            pages.confirmation.toString() shouldBe "LeaveConfirmation(idle)"
            pages.confirmation.confirm()
            pages.confirmation.cancel()
            pages.confirmation.pending.value shouldBe null
        }

        test("records every request in order and forgets them when cleared") {
            val pages = RecordingPageRouter()
            val replace = NavigationOptions(launch = Launch.Replace)
            val _ = pages.navigate(ServerPage, ServerRoute(id = 1), replace)
            val _ = pages.navigate(HomeRoute)
            val _ = pages.back()
            val _ = pages.forward()
            val _ = pages.setStack(HomeRoute, ServerRoute(id = 2))
            val _ = pages.navigateForResult(Picker, PickerRoute, Picked)

            pages.calls.value shouldBe listOf(
                PageCall.Navigate(destination = ServerPage, route = ServerRoute(id = 1), options = replace),
                PageCall.Navigate(destination = null, route = HomeRoute, options = NavigationOptions.DEFAULT),
                PageCall.Back,
                PageCall.Forward,
                PageCall.SetStack(listOf(HomeRoute, ServerRoute(id = 2))),
                forResultOf(Picked),
            )
            pages.clear()
            pages.calls.value shouldBe emptyList()
        }

        test("tells what its delegate leaves open while a condition holds the window") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, ServerPage)
                    redirectWhen(condition = MutableStateFlow(true), to = HomeRoute)
                }
                val pages = RecordingPageRouter(navigation.awaitWindow(MainWindow).pages)
                val hold = pages.hold.first { found -> found != null }
                hold?.allows(Home) shouldBe true
                hold?.allows(ServerPage) shouldBe false
                RecordingPageRouter().hold.value shouldBe null
                val _ = navigation.stop()
            }
        }

        test("asks no one, stays and finds no entry of a real router") {
            hosted { scope ->
                val guard = ScriptedLeaveGuard()
                val editor = editor(guard)
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, editor)
                }
                val window = navigation.awaitWindow(MainWindow)
                val _ = window.pages.navigate(editor, EditorRoute)
                val _ = window.pages.back()
                val request = guard.requests.value.single()
                val idle = RecordingPageRouter()

                idle.confirmation.ask(request) shouldBe LeaveDecision.Stay
                idle.backTo(request.entry.id) shouldBe NavigationResult.NotFound
                val _ = navigation.stop()
            }
        }
    }

    context("a recording page router with a delegate") {
        test("records the requests while the real router answers them") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, ServerPage, Picker)
                }
                val window = navigation.awaitWindow(MainWindow)
                val pages = RecordingPageRouter(window.pages)

                pages.stack shouldBe window.pages.stack
                pages.confirmation shouldBe window.pages.confirmation
                pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
                pages.navigate(ServerRoute(id = 2)).isSuccess shouldBe true
                pages.back().isSuccess shouldBe true
                pages.forward().isSuccess shouldBe true
                val entries = pages.stack.value.entries
                val home = entries.first()
                pages.backTo(home.id).isSuccess shouldBe true
                pages.setStack(HomeRoute, ServerRoute(id = 5)).isSuccess shouldBe true
                pages.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 5))
                val result = scope.async { pages.navigateForResult(Picker, PickerRoute, Picked) }
                pages.stack.awaiting { stack -> stack.top?.destination == Picker }
                window.pages.back().isSuccess shouldBe true
                result.await() shouldBe PageResult.Dismissed

                pages.calls.value shouldHaveSize CALLS
                pages.calls.value shouldContain PageCall.BackTo(home.id)
                pages.toString() shouldNotBe ""
                val _ = navigation.stop()
            }
        }
    }

    context("page calls") {
        test("are equal by their values and show no route values") {
            val navigate = PageCall.Navigate(ServerPage, ServerRoute(id = 7), NavigationOptions.DEFAULT)
            val byRoute = PageCall.Navigate(null, ServerRoute(id = 7), NavigationOptions.DEFAULT)
            val forResult = forResultOf(Picked)
            val stack = PageCall.SetStack(listOf(HomeRoute))

            navigate shouldBe PageCall.Navigate(ServerPage, ServerRoute(id = 7), NavigationOptions.DEFAULT)
            navigate shouldNotBe byRoute
            navigate shouldNotBe PageCall.Navigate(ServerPage, ServerRoute(id = 8), NavigationOptions.DEFAULT)
            navigate.hashCode() shouldBe
                PageCall.Navigate(ServerPage, ServerRoute(id = 7), NavigationOptions.DEFAULT).hashCode()
            navigate.toString() shouldBe "Navigate(servers.detail, ServerRoute, Push)"
            byRoute.toString() shouldBe "Navigate(route, ServerRoute, Push)"
            forResult shouldBe forResultOf(Picked)
            forResult shouldNotBe forResultOf(Other)
            forResult.hashCode() shouldBe
                forResultOf(Picked).hashCode()
            forResult.toString() shouldBe "NavigateForResult(picker, PickerRoute, picked)"
            stack shouldBe PageCall.SetStack(listOf(HomeRoute))
            stack shouldNotBe PageCall.SetStack(emptyList())
            stack.hashCode() shouldBe listOf(HomeRoute).hashCode()
            stack.toString() shouldBe "SetStack(routes=1)"
            PageCall.Back.toString() shouldBe "Back"
            PageCall.Forward.toString() shouldBe "Forward"
        }

        test("name the entry they go back to") {
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home)
                }
                val window = navigation.awaitWindow(MainWindow)
                val entry = checkNotNull(window.pages.stack.value.top)
                val call = PageCall.BackTo(entry.id)

                call shouldBe PageCall.BackTo(entry.id)
                call shouldNotBe PageCall.Back
                call.hashCode() shouldBe entry.id.hashCode()
                call.toString() shouldBe "BackTo(${entry.id})"
                call.id shouldBe entry.id
                val _ = navigation.stop()
            }
        }
    }
})
