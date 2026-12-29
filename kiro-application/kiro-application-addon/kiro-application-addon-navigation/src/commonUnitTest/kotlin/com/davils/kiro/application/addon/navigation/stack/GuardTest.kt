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
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Panel
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val LOCKED: Denial = Denial("projects.locked")

private const val SECRET: String = "s3cr3t"

class GuardTest : FunSpec({
    coroutineTestScope = true

    context("route guards") {
        test("deny a route and leave the stack as it was") {
            val gate = Gate(GuardDecision.Deny(LOCKED))
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.setStack(HomeRoute)
                router.navigate(projects, PROJECT) shouldBe NavigationResult.Denied(LOCKED)
                depth shouldBe 1
                val request = gate.requests.value.single()
                request.from?.route shouldBe HomeRoute
                request.to shouldBe PROJECT
                request.destination shouldBeSameInstanceAs projects
                request.kind shouldBe NavigationKind.Navigate
                request.toString() shouldBe "NavigationRequest(projects, Navigate)"
            }
        }

        test("are asked in order until one does not allow") {
            val first = Gate(GuardDecision.Deny(LOCKED))
            val second = Gate()
            val projects = screen<ProjectRoute, NoController>(id = "projects", sample = PROJECT) {
                guard(first)
                guard(second)
            }
            bench(projects) {
                router.navigate(projects, PROJECT) shouldBe NavigationResult.Denied(LOCKED)
                second.requests.value shouldBe emptyList()
            }
        }

        test("redirect to another route, whose guards are asked as a redirect") {
            val target = Gate()
            val gate = Gate(GuardDecision.Redirect(ServerRoute(id = 1)))
            val projects = projectsGuardedBy(gate)
            val files = screen<FilesRoute, NoController>(id = "files", sample = FilesRoute) { guard(target) }
            bench(projects, files) {
                val result = router.navigate(projects, PROJECT).shouldBeInstanceOf<NavigationResult.Redirected>()
                result.from shouldBeSameInstanceAs projects
                result.entry.destination shouldBeSameInstanceAs ServerPage
                result.isSuccess shouldBe true
                result.toString() shouldBe "Redirected(projects -> servers.detail)"
                gate.decision.value = GuardDecision.Redirect(FilesRoute)
                router.navigate(projects, PROJECT).shouldBeInstanceOf<NavigationResult.Redirected>()
                target.kinds shouldBe listOf(NavigationKind.Redirect)
            }
        }

        test("follow at most the limit of redirects") {
            val gate = Gate(GuardDecision.Redirect(PROJECT))
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.navigate(projects, PROJECT) shouldBe NavigationResult.Denied(Denial.TOO_MANY_REDIRECTS)
                gate.requests.value.size shouldBe Limits.MAX_REDIRECTS + 1
                stack.entries shouldBe emptyList()
            }
        }

        test("end a redirect to a route without a destination with not found") {
            val gate = Gate(GuardDecision.Redirect(DialogRoute))
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.navigate(projects, PROJECT) shouldBe NavigationResult.NotFound
            }
        }

        test("fail closed when they throw or take too long") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                gate.failure.value = IllegalStateException(SECRET)
                val failed = router.navigate(projects, PROJECT).shouldBeInstanceOf<NavigationResult.Failed>()
                failed.stage shouldBe NavigationStage.RouteGuard
                failed.cause.message shouldBe SECRET
                failed.toString() shouldBe "Failed(RouteGuard, IllegalStateException)"
                gate.failure.value = null
                gate.pause.value = 6.seconds
                router.navigate(projects, PROJECT) shouldBe NavigationResult.TimedOut(NavigationStage.RouteGuard)
                stack.entries shouldBe emptyList()
            }
        }
    }

    context("leave guards") {
        test("keep an entry open and are removed by their handle") {
            val door = Door(LeaveDecision.Stay)
            val panels = screen<ProjectRoute, Panel>(id = "panels", sample = PROJECT) {
                controller { context -> Panel(context = context, handle = context.leaveGuard(door)) }
            }
            bench(panels) {
                router.setStack(HomeRoute, PROJECT)
                val entry = top
                router.back().shouldBeInstanceOf<NavigationResult.Blocked>().entry shouldBeSameInstanceAs entry
                door.reasons shouldBe listOf(LeaveReason.Back)
                entry.lifecycle.value shouldBe EntryLifecycle.Active
                entry.controllerOf(panels)?.handle?.dispose()
                router.back().shouldBeInstanceOf<NavigationResult.Navigated>()
                door.requests.value.size shouldBe 1
            }
        }

        test("include the controller when it is a leave guard") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                val replaced = router.navigate(ServerPage, ServerRoute(id = 1)) { launch = Launch.Replace }
                replaced.shouldBeInstanceOf<NavigationResult.Blocked>()
                door.reasons shouldBe listOf(LeaveReason.Navigate)
                router.navigate(ServerPage, ServerRoute(id = 1)).shouldBeInstanceOf<NavigationResult.Navigated>()
                door.requests.value.size shouldBe 1
            }
        }

        test("are asked before a page covers theirs when they want to be") {
            val door = Door(LeaveDecision.Stay)
            val panels = screen<ProjectRoute, Panel>(id = "panels", sample = PROJECT) {
                controller { context ->
                    Panel(context = context, handle = context.leaveGuard(guard = door, isAskedWhenCovered = true))
                }
            }
            val dialogs = screen<DialogRoute, NoController>(id = "dialogs", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            bench(panels, dialogs) {
                router.setStack(ServerRoute(id = 1), PROJECT)
                val entry = top
                val covered = router.navigate(ServerPage, ServerRoute(id = 2))
                covered.shouldBeInstanceOf<NavigationResult.Blocked>().entry shouldBeSameInstanceAs entry
                val moved = router.navigate(ServerPage, ServerRoute(id = 1)) { launch = Launch.BringToFront }
                moved.shouldBeInstanceOf<NavigationResult.Blocked>()
                door.reasons shouldBe listOf(LeaveReason.Cover, LeaveReason.Cover)
                router.navigate(dialogs, DialogRoute).shouldBeInstanceOf<NavigationResult.Navigated>()
                router.back().shouldBeInstanceOf<NavigationResult.Navigated>()
                door.decision.value = LeaveDecision.Leave
                router.navigate(ServerPage, ServerRoute(id = 2)).shouldBeInstanceOf<NavigationResult.Navigated>()
                entry.lifecycle.value shouldBe EntryLifecycle.Inactive
                val asked = door.requests.value
                asked.last().reason shouldBe LeaveReason.Cover
                entry.controllerOf(panels)?.handle?.dispose()
                router.back().shouldBeInstanceOf<NavigationResult.Navigated>()
                router.navigate(ServerPage, ServerRoute(id = 3)).shouldBeInstanceOf<NavigationResult.Navigated>()
                door.requests.value shouldBe asked
            }
        }

        test("fail closed when they throw or take too long") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.failure.value = IllegalArgumentException(SECRET)
                router.back().shouldBeInstanceOf<NavigationResult.Failed>().stage shouldBe NavigationStage.LeaveGuard
                door.failure.value = null
                door.pause.value = 3.minutes
                router.back() shouldBe NavigationResult.TimedOut(NavigationStage.LeaveGuard)
                depth shouldBe 2
            }
        }

        test("ask the user through the confirmation") {
            val door = Door()
            val editors = editorsWith(door)
            bench(editors) {
                router.setStack(HomeRoute, PROJECT)
                door.confirmation.value = router.confirmation
                router.confirmation.confirm()
                val staying = scope.async { router.back() }
                val asked = asked()
                asked.toString() shouldBe "LeaveRequest(editors, Back)"
                asked.entry shouldBeSameInstanceAs stack.top
                router.confirmation.cancel()
                staying.await().shouldBeInstanceOf<NavigationResult.Blocked>()
                pending shouldBe null
                val leaving = scope.async { router.back() }
                asked()
                router.confirmation.confirm()
                leaving.await().shouldBeInstanceOf<NavigationResult.Navigated>()
                router.confirmation.cancel()
            }
        }
    }
})
