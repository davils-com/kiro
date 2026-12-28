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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val PAUSE: Duration = 20.milliseconds

private val STEP: Duration = 1.milliseconds

private val RESULT: ResultKey<String> = resultKey("result")

class ClosedRouterTest : FunSpec({
    coroutineTestScope = true

    context("a closed router") {
        test("opens nothing any more") {
            val created = MutableStateFlow(0)
            val editors = screen<ProjectRoute, Editor>(id = "editors", sample = PROJECT) {
                controller { _ ->
                    created.update { count -> count + 1 }
                    Editor(Door())
                }
            }
            bench(editors) {
                router.setStack(HomeRoute)
                router.closeAll(LeaveReason.CloseWindow)
                router.navigate(editors, PROJECT) shouldBe NavigationResult.Cancelled
                router.setStack(PROJECT) shouldBe NavigationResult.Cancelled
                router.forward() shouldBe NavigationResult.Cancelled
                router
                    .navigateForResult(editors, PROJECT, RESULT)
                    .shouldBeInstanceOf<PageResult.NotOpened>()
                    .result shouldBe NavigationResult.Cancelled
                created.value shouldBe 0
                stack.entries shouldBe emptyList()
            }
        }

        test("does not open the page of a condition") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val lock = screen<FilesRoute, NoController>(id = "lock", sample = FilesRoute) { guard(gate) }
            val locked = MutableStateFlow(false)
            val condition = conditionOf(locked) { isForced = true }
            desk(lock, options = DeskOptions(conditions = listOf(condition))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                locked.value = true
                testCoroutineScheduler.advanceTimeBy(STEP)
                router.close(window) shouldBe WindowCloseResult.Closed
                testCoroutineScheduler.advanceTimeBy(PAUSE + PAUSE)
                window.pages.stack.value.entries shouldBe emptyList()
            }
        }
    }

    context("a destination that was withdrawn") {
        test("is no longer opened by going forward") {
            val gone = MutableStateFlow<Set<Destination<*, *>>>(emptySet())
            bench(gone = gone) {
                router.setStack(HomeRoute, ServerRoute(id = 1))
                router.back().isSuccess shouldBe true
                gone.value = setOf(ServerPage)
                router.withdraw()
                stack.hasForward shouldBe false
                router.forward() shouldBe NavigationResult.NoHistory
            }
        }

        test("is not opened by a request that was admitted before") {
            val gone = MutableStateFlow<Set<Destination<*, *>>>(emptySet())
            val gate = Gate()
            gate.pause.value = PAUSE
            val projects = projectsGuardedBy(gate)
            bench(projects, gone = gone) {
                router.setStack(HomeRoute)
                val asked = scope.async { router.navigate(projects, PROJECT) }
                testCoroutineScheduler.advanceTimeBy(STEP)
                gone.value = setOf(projects)
                testCoroutineScheduler.advanceTimeBy(PAUSE)
                asked.await() shouldBe NavigationResult.NotFound
                routes() shouldBe listOf(HomeRoute)
            }
        }
    }

    context("code that navigates while its router closes an entry by force") {
        test("gets busy at once") {
            val answers = MutableStateFlow<List<NavigationResult>>(emptyList())
            val panels = panelsOf { panel ->
                panel.context.onClose { _ ->
                    val answer = panel.context.pages.navigate(HomeRoute)
                    answers.update { found -> found + answer }
                }
            }
            val gone = MutableStateFlow<Set<Destination<*, *>>>(emptySet())
            bench(panels, gone = gone) {
                router.setStack(HomeRoute, PROJECT)
                gone.value = setOf(panels)
                val before = testCoroutineScheduler.currentTime
                router.withdraw()
                answers.value shouldBe listOf(NavigationResult.Busy)
                testCoroutineScheduler.currentTime shouldBe before
            }
        }

        test("gets busy from the router around its section") {
            val answers = MutableStateFlow<List<NavigationResult>>(emptyList())
            val routers = MutableStateFlow<PageRouter?>(null)
            val panels = panelsOf { panel ->
                panel.context.onClose { _ ->
                    val answer = routers.value?.navigate(HomeRoute)
                    answers.update { found -> found + listOfNotNull(answer) }
                }
            }
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections { section(panels, PROJECT) }
            }
            bench(tabs) {
                routers.value = router
                router.setStack(HomeRoute, TabsRoute)
                val before = testCoroutineScheduler.currentTime
                router.back().isSuccess shouldBe true
                answers.value shouldBe listOf(NavigationResult.Busy)
                testCoroutineScheduler.currentTime shouldBe before
            }
        }
    }
})
