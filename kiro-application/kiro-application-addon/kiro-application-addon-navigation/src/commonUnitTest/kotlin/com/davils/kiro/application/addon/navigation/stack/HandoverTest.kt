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

import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.async
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val READ: String = "servers.read"

private const val WRITE: String = "servers.write"

private const val ALICE: String = "alice"

private const val BOB: String = "bob"

private val PAUSE: Duration = 20.milliseconds

private val STEP: Duration = 1.milliseconds

private val READERS: Destination<ProjectRoute, NoController> = screen(id = "readers", sample = PROJECT) {
    requires(READ)
}

class HandoverTest : FunSpec({
    coroutineTestScope = true

    context("a change of the person") {
        test("clears what going forward would open") {
            val access = Access(principal(ALICE, READ))
            bench(READERS, access = access) {
                router.setStack(HomeRoute, PROJECT)
                router.back().isSuccess shouldBe true
                stack.hasForward shouldBe true
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                stack.hasForward shouldBe false
            }
        }

        test("clears it before a request of the next person runs") {
            val access = Access(principal(ALICE, READ))
            bench(READERS, access = access) {
                router.setStack(HomeRoute, PROJECT)
                router.back().isSuccess shouldBe true
                access.principal.value = principal(BOB, READ)
                router.forward() shouldBe NavigationResult.NoHistory
            }
        }

        test("clears it in the sections as well") {
            val overview = screen<OverviewRoute, NoController>(id = "overview", sample = OverviewRoute)
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections { section(overview, OverviewRoute) }
            }
            val access = Access(principal(ALICE, READ))
            bench(tabs, READERS, access = access) {
                router.setStack(TabsRoute)
                val sections = checkNotNull(top.sections)
                val pages = sections.pages(sections.sections.single())
                pages.navigate(READERS, PROJECT).isSuccess shouldBe true
                pages.back().isSuccess shouldBe true
                access.principal.value = principal(BOB, READ)
                testCoroutineScheduler.runCurrent()
                pages.stack.value.hasForward shouldBe false
            }
        }

        test("keeps it when only the roles of the same person change") {
            val access = Access(principal(ALICE, READ))
            bench(READERS, access = access) {
                router.setStack(HomeRoute, PROJECT)
                router.back().isSuccess shouldBe true
                access.principal.value = principal(ALICE, READ, WRITE)
                testCoroutineScheduler.runCurrent()
                router.forward().isSuccess shouldBe true
            }
        }

        test("cancels a request of the person before") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val projects = projectsGuardedBy(gate)
            val access = Access(principal(ALICE))
            bench(projects, access = access) {
                router.setStack(HomeRoute)
                val asked = scope.async { router.navigate(projects, PROJECT) }
                testCoroutineScheduler.advanceTimeBy(STEP)
                access.principal.value = principal(BOB)
                testCoroutineScheduler.runCurrent()
                asked.await() shouldBe NavigationResult.Cancelled
                routes() shouldBe listOf(HomeRoute)
            }
        }

        test("cancels a request of the person before that still waits") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val projects = projectsGuardedBy(gate)
            val access = Access(principal(ALICE))
            bench(projects, access = access) {
                router.setStack(HomeRoute)
                val running = scope.async { router.navigate(projects, PROJECT) }
                val waiting = scope.async { router.navigate(ServerPage, ServerRoute(id = 1)) }
                testCoroutineScheduler.advanceTimeBy(STEP)
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                running.await() shouldBe NavigationResult.Cancelled
                waiting.await() shouldBe NavigationResult.Cancelled
                router.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
            }
        }

        test("asks the guards again when somebody signs in while they decide") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val projects = projectsGuardedBy(gate)
            val access = Access()
            bench(projects, access = access) {
                router.setStack(HomeRoute)
                val asked = scope.async { router.navigate(projects, PROJECT) }
                testCoroutineScheduler.advanceTimeBy(STEP)
                access.principal.value = principal(ALICE)
                testCoroutineScheduler.advanceTimeBy(PAUSE + PAUSE)
                asked.await().isSuccess shouldBe true
                gate.requests.value.size shouldBe 2
            }
        }
    }
})
