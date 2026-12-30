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
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationPipeline
import com.davils.kiro.application.addon.navigation.stack.internal.RouterSettings
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import com.davils.kore.core.validation.validateOrThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async

private const val READ: String = "servers.read"

private const val ADMIN: String = "servers.admin"

private const val ALICE: String = "alice"

private const val SUBJECT: String = "navigation"

private val DENIED: NavigationResult = NavigationResult.Denied(Denial.ROLE_REQUIRED)

private val ADMINS: Destination<ProjectRoute, NoController> = screen(id = "admin", sample = PROJECT) {
    requires(READ, ADMIN)
}

private val FALLBACK: Destination<FilesRoute, NoController> = screen(id = "fallback", sample = FilesRoute)

private fun fallback(): Target = checkNotNull(FALLBACK.targetOf(FilesRoute))

class AccessTest : FunSpec({
    coroutineTestScope = true

    context("required roles") {
        test("deny a route without a principal or a role before any guard") {
            val gate = Gate()
            val guarded = screen<DialogRoute, NoController>(id = "guarded", sample = DialogRoute) {
                requires(READ)
                guard(gate)
            }
            val access = Access()
            bench(guarded, access = access) {
                router.setStack(HomeRoute)
                router.navigate(guarded, DialogRoute) shouldBe DENIED
                access.principal.value = principal(ALICE)
                router.navigate(guarded, DialogRoute) shouldBe DENIED
                gate.requests.value shouldBe emptyList()
                access.principal.value = principal(ALICE, READ)
                router.navigate(guarded, DialogRoute).isSuccess shouldBe true
                guarded.roles shouldBe setOf(READ)
            }
        }

        test("deny a redirect to a route that requires a role") {
            val gate = Gate(GuardDecision.Redirect(PROJECT))
            val redirecting = screen<DialogRoute, NoController>(id = "redirecting", sample = DialogRoute) {
                guard(gate)
            }
            bench(ADMINS, redirecting, access = Access(principal(ALICE, READ))) {
                router.setStack(HomeRoute)
                router.navigate(redirecting, DialogRoute) shouldBe DENIED
            }
        }

        test("are checked again when the entry is committed") {
            val access = Access(principal(ALICE, READ, ADMIN))
            val revoking = RouteGuard { _ ->
                access.principal.value = null
                GuardDecision.Allow
            }
            val admins = screen<ProjectRoute, NoController>(id = "admin", sample = PROJECT) {
                requires(ADMIN)
                guard(revoking)
            }
            bench(admins, access = access) {
                router.setStack(HomeRoute)
                router.navigate(admins, PROJECT) shouldBe DENIED
                routes() shouldBe listOf(HomeRoute)
            }
        }
    }

    context("revocation") {
        test("closes a page again whose role is gone by the time it is made") {
            val access = Access(principal = principal(ALICE, ADMIN))
            val editors = screen<ProjectRoute, Editor>(id = "late", sample = PROJECT) {
                requires(ADMIN)
                controller { _ ->
                    access.principal.value = principal(ALICE)
                    Editor(Door())
                }
            }
            bench(editors, access = access) {
                router.setStack(HomeRoute)
                router.navigate(editors, PROJECT) shouldBe DENIED
                routes() shouldBe listOf(HomeRoute)
            }
        }

        test("closes revoked entries by force and opens the fallback") {
            val door = Door(LeaveDecision.Stay)
            val editors = screen<ProjectRoute, Editor>(id = "editors", sample = PROJECT) {
                requires(ADMIN)
                controller { _ -> Editor(door) }
            }
            val access = Access(principal = principal(ALICE, ADMIN), fallback = fallback())
            bench(editors, FALLBACK, access = access) {
                router.setStack(HomeRoute, PROJECT, ServerRoute(id = 1))
                access.principal.value = principal(ALICE)
                testCoroutineScheduler.runCurrent()
                routes() shouldBe listOf(HomeRoute, FilesRoute)
                door.requests.value shouldBe emptyList()
                journal.revoked.value.map { entry -> entry.route } shouldBe listOf(ServerRoute(id = 1), PROJECT)
                journal.closed.value.map { [_, reason] -> reason } shouldBe
                    listOf(LeaveReason.Revoked, LeaveReason.Revoked)
                stack.hasForward shouldBe false
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("cancels a request that waits for the user") {
            val door = Door()
            val editors = screen<ProjectRoute, Editor>(id = "editors", sample = PROJECT) {
                requires(ADMIN)
                controller { _ -> Editor(door) }
            }
            val access = Access(principal = principal(ALICE, ADMIN))
            bench(editors, access = access) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                val leaving = scope.async { router.back() }
                asked()
                access.principal.value = null
                leaving.await() shouldBe NavigationResult.Cancelled
                routes() shouldBe listOf(HomeRoute)
                pending shouldBe null
            }
        }

        test("closes the entry whose section holds a revoked entry") {
            val overview = screen<OverviewRoute, NoController>(id = "overview", sample = OverviewRoute)
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections { section(overview, OverviewRoute) }
            }
            val access = Access(principal = principal(ALICE, READ, ADMIN), fallback = fallback())
            bench(tabs, overview, ADMINS, FALLBACK, access = access) {
                router.setStack(HomeRoute, TabsRoute)
                val sections = checkNotNull(top.sections)
                sections.pages(sections.sections.first()).navigate(ADMINS, PROJECT).isSuccess shouldBe true
                access.principal.value = principal(ALICE, READ)
                testCoroutineScheduler.runCurrent()
                routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("also closes an entry that was opened while the role was taken away") {
            val access = Access(principal = principal(ALICE, READ, ADMIN))
            val late = NavigationPipeline { request, proceed ->
                val result = proceed()
                if (request.destination === ADMINS) access.principal.value = null
                result
            }
            bench(ADMINS, access = access, pipeline = late) {
                router.setStack(HomeRoute)
                val _ = router.navigate(ADMINS, PROJECT)
                routes() shouldBe listOf(HomeRoute)
            }
        }

        test("leaves a window its start when no entry is left") {
            val access = Access(principal = principal(ALICE, READ, ADMIN))
            desk(ADMINS, options = DeskOptions(access = access)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.pages.setStack(listOf(PROJECT)).isSuccess shouldBe true
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                val entries = window.pages.stack.value.entries
                entries.map { entry -> entry.route } shouldBe listOf(HomeRoute)
            }
        }

        test("only cuts the stack without a fallback") {
            val access = Access(principal = principal(ALICE, READ, ADMIN))
            bench(ADMINS, access = access) {
                router.setStack(PROJECT)
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                stack.entries shouldBe emptyList()
            }
        }
    }

    context("validation") {
        test("refuses invalid roles and too many of them") {
            codesOf {
                screen<HomeRoute, NoController>(id = "home", sample = HomeRoute) { requires("", "a b") }
            } shouldBe setOf(ViolationCodes.INVALID_ROLE)
            codesOf {
                screen<HomeRoute, NoController>(id = "home", sample = HomeRoute) {
                    requires(*Array(Limits.MAX_ROLES + 1) { index -> "role$index" })
                    requires("x".repeat(Limits.MAX_ROLE_LENGTH + 1))
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY, ViolationCodes.INVALID_ROLE)
        }

        test("refuses a section that starts with a role") {
            codesOf {
                screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                    sections { section(ADMINS, PROJECT) }
                }
            } shouldBe setOf(ViolationCodes.START_REQUIRES_ROLE)
        }

        test("refuses a fallback or a start that needs a role and a fallback that is no page") {
            val dialogs = screen<DialogRoute, NoController>(id = "dialogs", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            val admin = checkNotNull(ADMINS.targetOf(PROJECT))
            codesOf { RouterSettings(fallback = admin, starts = listOf(admin)).validateOrThrow(SUBJECT) } shouldBe
                setOf(ViolationCodes.FALLBACK_REQUIRES_ROLE, ViolationCodes.START_REQUIRES_ROLE)
            codesOf {
                val settings = RouterSettings(fallback = dialogs.targetOf(DialogRoute), starts = emptyList())
                settings.validateOrThrow(SUBJECT)
            } shouldBe setOf(ViolationCodes.INVALID_PRESENTATION)
            val home = checkNotNull(Home.targetOf(HomeRoute))
            val settings = RouterSettings(fallback = fallback(), starts = listOf(home)).validateOrThrow(SUBJECT)
            settings.toString() shouldBe "RouterSettings(fallback=true, starts=1)"
            RouterSettings(fallback = null, starts = emptyList()).validateOrThrow(SUBJECT).fallback shouldBe null
        }
    }
})
