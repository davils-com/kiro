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
import com.davils.kiro.application.addon.navigation.fixture.Bench
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ALICE: String = "alice"

private const val ADMIN: String = "servers.admin"

private val CLOSED: Denial = Denial("servers.closed")

private val ADMINS: Destination<ProjectRoute, NoController> = screen(id = "admin", sample = PROJECT) { requires(ADMIN) }

private fun PageRouter.routes(): List<Route> = stack.value.entries.map { entry -> entry.route }

private fun Bench.pages(): PageRouter {
    val sections = checkNotNull(top.sections)
    return sections.pages(sections.sections.single())
}

class StartGuardTest : FunSpec({
    coroutineTestScope = true

    context("the guards of the first page of a section") {
        test("are asked, and a page they deny is not created") {
            val starts = Starts(Gate(GuardDecision.Deny(CLOSED)))
            bench(starts.tabs) {
                router.setStack(HomeRoute, TabsRoute).isSuccess shouldBe true
                pages().routes() shouldBe emptyList()
                starts.created.value shouldBe 0
                starts.gate.requests.value.size shouldBe 1
                journal.settled.value shouldContain NavigationResult.Denied(CLOSED)
            }
        }

        test("lead the section to another page") {
            val starts = Starts(Gate(GuardDecision.Redirect(ServerRoute(id = 1))))
            bench(starts.tabs) {
                router.setStack(HomeRoute, TabsRoute).isSuccess shouldBe true
                pages().routes() shouldBe listOf(ServerRoute(id = 1))
                starts.created.value shouldBe 0
            }
        }

        test("keep the section empty when they throw") {
            val starts = Starts()
            starts.gate.failure.value = IllegalStateException("unreachable")
            bench(starts.tabs) {
                router.navigate(starts.tabs, TabsRoute).isSuccess shouldBe true
                pages().routes() shouldBe emptyList()
                starts.created.value shouldBe 0
                journal.settled.value
                    .first()
                    .shouldBeInstanceOf<NavigationResult.Failed>()
            }
        }

        test("are asked again for an empty section once somebody signs in") {
            val starts = Starts(Gate(GuardDecision.Deny(CLOSED)))
            val access = Access()
            bench(starts.tabs, access = access) {
                router.setStack(TabsRoute).isSuccess shouldBe true
                starts.gate.decision.value = GuardDecision.Allow
                access.principal.value = principal(ALICE)
                testCoroutineScheduler.runCurrent()
                pages().routes() shouldBe listOf(OverviewRoute)
            }
        }
    }

    context("the guards of the page a router falls back to") {
        test("are asked, and a page they deny is not created") {
            val starts = Starts(Gate(GuardDecision.Deny(CLOSED)))
            val overview = starts.overview.targetOf(OverviewRoute)
            val access = Access(principal = principal(ALICE, ADMIN), fallback = overview)
            bench(starts.overview, ADMINS, access = access) {
                router.setStack(HomeRoute, PROJECT)
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                routes() shouldBe listOf(HomeRoute)
                starts.created.value shouldBe 0
            }
        }

        test("lead to another page") {
            val gate = Gate(GuardDecision.Redirect(ServerRoute(id = 1)))
            val home = screen<HomeRoute, NoController>(id = "start", sample = HomeRoute) { guard(gate) }
            val kind = windowKind<NoController>(id = "main") { start(home) }
            val access = Access(principal = principal(ALICE, ADMIN))
            desk(home, ADMINS, options = DeskOptions(access = access)) {
                gate.decision.value = GuardDecision.Allow
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.pages.setStack(PROJECT).isSuccess shouldBe true
                gate.decision.value = GuardDecision.Redirect(ServerRoute(id = 1))
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                window.pages.routes() shouldBe listOf(ServerRoute(id = 1))
            }
        }

        test("leave the stack empty when they throw, until somebody signs in") {
            val gate = Gate()
            val home = screen<HomeRoute, NoController>(id = "start", sample = HomeRoute) { guard(gate) }
            val kind = windowKind<NoController>(id = "main") { start(home) }
            val access = Access(principal = principal(ALICE, ADMIN))
            desk(home, ADMINS, options = DeskOptions(access = access)) {
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.pages.setStack(PROJECT).isSuccess shouldBe true
                gate.failure.value = IllegalStateException("unreachable")
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                window.pages.routes() shouldBe emptyList()
                gate.failure.value = null
                access.principal.value = principal("bob")
                testCoroutineScheduler.runCurrent()
                window.pages.routes() shouldBe listOf(HomeRoute)
            }
        }
    }
})
