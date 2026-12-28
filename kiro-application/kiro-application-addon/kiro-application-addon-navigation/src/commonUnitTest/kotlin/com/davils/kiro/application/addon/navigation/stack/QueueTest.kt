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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val CALLERS: Int = 3

class QueueTest : FunSpec({
    coroutineTestScope = true

    context("the queue") {
        test("handles requests one after another in the order they came") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                val blocking = scope.async {
                    router.navigate(ServerPage, ServerRoute(id = 0)) { launch = Launch.Replace }
                }
                asked()
                val callers = (1..CALLERS).map { id ->
                    val route = ServerRoute(id = id.toLong())
                    scope.async { router.navigate(ServerPage, route) }
                }
                testCoroutineScheduler.runCurrent()
                depth shouldBe 2
                router.confirmation.confirm()
                blocking.await().isSuccess shouldBe true
                callers.awaitAll().all { result -> result.isSuccess } shouldBe true
                stack.entries.map { entry -> entry.route } shouldBe
                    listOf(HomeRoute) + (0..CALLERS).map { id -> ServerRoute(id = id.toLong()) }
            }
        }

        test("answers busy only when it is full") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                val blocking = scope.async { router.back() }
                asked()
                val waiting = (1..Limits.MAX_PENDING).map { scope.async { router.navigate(HomeRoute) } }
                testCoroutineScheduler.runCurrent()
                router.navigate(HomeRoute) shouldBe NavigationResult.Busy
                router.confirmation.confirm()
                blocking.await().isSuccess shouldBe true
                waiting.awaitAll().count { result -> result.isSuccess } shouldBe Limits.MAX_PENDING
                depth shouldBe Limits.MAX_PENDING + 1
            }
        }

        test("lets a caller withdraw its request while a confirmation is pending") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                val caller = scope.launch { router.back() }
                asked()
                caller.cancelAndJoin()
                pending shouldBe null
                depth shouldBe 2
                door.confirmation.value = null
                router.back().isSuccess shouldBe true
            }
        }

        test("answers busy to a guard that navigates the router asking it") {
            val inner = MutableStateFlow<NavigationResult?>(null)
            val routers = MutableStateFlow<PageRouter?>(null)
            val guard = RouteGuard { _ ->
                inner.value = routers.value?.navigate(HomeRoute)
                GuardDecision.Allow
            }
            val projects = screen<ProjectRoute, NoController>(id = "projects", sample = PROJECT) { guard(guard) }
            bench(projects) {
                routers.value = router
                router.navigate(projects, PROJECT).isSuccess shouldBe true
                inner.value shouldBe NavigationResult.Busy
            }
        }

        test("cancels the running request and those queued when it is closed by force") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                val running = scope.async { router.back() }
                asked()
                val queued = scope.async { router.navigate(HomeRoute) }
                testCoroutineScheduler.runCurrent()
                router.closeAll(LeaveReason.CloseWindow)
                running.await() shouldBe NavigationResult.Cancelled
                queued.await() shouldBe NavigationResult.Cancelled
                stack.entries shouldBe emptyList()
                journal.closed.value.map { [_, reason] -> reason } shouldBe
                    listOf(LeaveReason.CloseWindow, LeaveReason.CloseWindow)
                router.navigate(HomeRoute) shouldBe NavigationResult.Cancelled
            }
        }
    }
})
