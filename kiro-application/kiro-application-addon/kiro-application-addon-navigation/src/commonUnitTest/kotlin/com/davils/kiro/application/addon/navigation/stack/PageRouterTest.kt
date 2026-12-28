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
import com.davils.kiro.application.addon.navigation.fixture.Closers
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Panel
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.SheetRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.SheetSide
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.identity.UuidV7
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

private val FIRST: ServerRoute = ServerRoute(id = 1)
private val SECOND: ServerRoute = ServerRoute(id = 2)
private val THIRD: ServerRoute = ServerRoute(id = 3)
private val FOURTH: ServerRoute = ServerRoute(id = 4)

class PageRouterTest : FunSpec({
    coroutineTestScope = true

    context("navigate") {
        test("pushes a new entry on top and makes only the top active") {
            bench {
                router.navigate(Home, HomeRoute).shouldBeInstanceOf<NavigationResult.Navigated>()
                val result = router.navigate(ServerPage, FIRST).shouldBeInstanceOf<NavigationResult.Navigated>()
                val stack = stack
                routes() shouldBe listOf(HomeRoute, FIRST)
                stack.top shouldBeSameInstanceAs result.entry
                result.entry.title.value.literal shouldBe "Server 1"
                stack.entries.map { entry -> entry.lifecycle.value } shouldBe
                    listOf(EntryLifecycle.Inactive, EntryLifecycle.Active)
                result.isSuccess shouldBe true
            }
        }

        test("finds the destination by the class of the route") {
            bench {
                router.navigate(FIRST).shouldBeInstanceOf<NavigationResult.Navigated>()
                router.navigate(DialogRoute) shouldBe NavigationResult.NotFound
                routes() shouldBe listOf(FIRST)
                NavigationResult.NotFound.isSuccess shouldBe false
            }
        }
    }

    context("launch modes") {
        test("replace closes the entry on top") {
            bench {
                router.setStack(HomeRoute, FIRST)
                val replaced = top
                router.navigate(ServerPage, SECOND) { launch = Launch.Replace }
                routes() shouldBe listOf(HomeRoute, SECOND)
                replaced.lifecycle.value shouldBe EntryLifecycle.Closed
                journal.closed.value.map { [entry, reason] -> entry.route to reason } shouldBe
                    listOf(FIRST to LeaveReason.Navigate)
            }
        }

        test("single top does nothing for an equal route on top, without asking a guard") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                val first = router.navigate(projects, PROJECT).shouldBeInstanceOf<NavigationResult.Navigated>()
                val again = router.navigate(projects, PROJECT) { launch = Launch.SingleTop }
                again.shouldBeInstanceOf<NavigationResult.Navigated>().entry shouldBeSameInstanceAs first.entry
                gate.requests.value.size shouldBe 1
                router.navigate(projects, ProjectRoute("b")) { launch = Launch.SingleTop }
                depth shouldBe 2
                gate.requests.value.size shouldBe 2
            }
        }

        test("bring to front moves an equal entry to the top without closing anything") {
            bench {
                router.setStack(FIRST, SECOND, THIRD)
                val moved = stack.entries[1]
                val result = router.navigate(ServerPage, SECOND) { launch = Launch.BringToFront }
                result.shouldBeInstanceOf<NavigationResult.Navigated>().entry shouldBeSameInstanceAs moved
                routes() shouldBe listOf(FIRST, THIRD, SECOND)
                journal.closed.value shouldBe emptyList()
                router.navigate(ServerPage, FOURTH) { launch = Launch.BringToFront }
                routes() shouldBe listOf(FIRST, THIRD, SECOND, FOURTH)
            }
        }

        test("bring to front takes the dialog of a page along, and a dialog never ends up below every page") {
            val dialogs = screen<DialogRoute, NoController>(id = "dialogs", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            bench(dialogs) {
                router.setStack(FIRST, DialogRoute, SECOND)
                router.navigate(ServerPage, FIRST) { launch = Launch.BringToFront }
                routes() shouldBe listOf(SECOND, FIRST, DialogRoute)
            }
        }

        test("reset closes every entry and starts anew") {
            bench {
                router.setStack(FIRST, SECOND)
                router.navigate(Home, HomeRoute) {
                    launch = Launch.Reset
                    popUpTo(ServerPage)
                }
                routes() shouldBe listOf(HomeRoute)
                journal.closed.value.map { [entry, _] -> entry.route } shouldBe listOf(SECOND, FIRST)
            }
        }
    }

    context("pop up to") {
        test("keeps the entry of the destination unless it is inclusive") {
            bench {
                router.setStack(HomeRoute, FIRST, SECOND)
                router.navigate(ServerPage, THIRD) { popUpTo(Home) }
                routes() shouldBe listOf(HomeRoute, THIRD)
                router.setStack(HomeRoute, FIRST, SECOND)
                router.navigate(ServerPage, THIRD) { popUpTo(destination = ServerPage, isInclusive = true) }
                routes() shouldBe listOf(HomeRoute, FIRST, THIRD)
            }
        }

        test("pops nothing when the stack holds no entry of the destination") {
            bench {
                router.setStack(FIRST)
                router.navigate(ServerPage, SECOND, NavigationOptions(popUpTo = PopUpTo(Home, isInclusive = true)))
                routes() shouldBe listOf(FIRST, SECOND)
            }
        }

        test("replaces the top of what remains") {
            bench {
                router.setStack(HomeRoute, FIRST, SECOND)
                router.navigate(ServerPage, THIRD) {
                    launch = Launch.Replace
                    popUpTo(Home)
                }
                routes() shouldBe listOf(THIRD)
            }
        }
    }

    context("presentations") {
        test("refuse a dialog or a sheet as the first entry") {
            val dialogs = screen<DialogRoute, NoController>(id = "dialog", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            bench(dialogs) {
                router.navigate(dialogs, DialogRoute) shouldBe NavigationResult.Denied(Denial.NOT_A_PAGE)
                router.setStack(DialogRoute, HomeRoute) shouldBe NavigationResult.Denied(Denial.NOT_A_PAGE)
                stack.entries shouldBe emptyList()
            }
        }

        test("show dialogs and sheets above the page that they cover") {
            val dialogs = screen<DialogRoute, NoController>(id = "dialog", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            val sheets = screen<SheetRoute, NoController>(id = "sheet", sample = SheetRoute) {
                presentation = Presentation.Sheet(SheetSide.End)
            }
            bench(dialogs, sheets) {
                router.setStack(HomeRoute, FIRST, DialogRoute, SheetRoute)
                val stack = stack
                stack.page?.route shouldBe FIRST
                stack.overlays.map { entry -> entry.route } shouldBe listOf(DialogRoute, SheetRoute)
                BackStack.EMPTY.page shouldBe null
                BackStack.EMPTY.top shouldBe null
            }
        }
    }

    context("limits") {
        test("deny a stack deeper than the limit before asking a guard") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                val full = (1..Limits.MAX_STACK_DEPTH).map { id -> ServerRoute(id = id.toLong()) }
                router.setStack(full).isSuccess shouldBe true
                router.navigate(projects, PROJECT) shouldBe NavigationResult.Denied(Denial.STACK_FULL)
                gate.requests.value shouldBe emptyList()
                router.setStack(full + HomeRoute) shouldBe NavigationResult.Denied(Denial.STACK_FULL)
                depth shouldBe Limits.MAX_STACK_DEPTH
            }
        }

        test("drop the oldest entries above the first, by force and without asking, when the policy says so") {
            val door = Door(LeaveDecision.Stay)
            val closers = Closers()
            val editors = screen<ProjectRoute, Panel>(id = "editors", sample = PROJECT) {
                controller { context ->
                    context.onClose { reason -> closers.record(name = "editor", reason = reason) }
                    Panel(context = context, handle = context.leaveGuard(door))
                }
            }
            bench(editors, overflow = StackOverflow.DropOldest) {
                val servers = (3..Limits.MAX_STACK_DEPTH).map { id -> ServerRoute(id = id.toLong()) }
                router.setStack(listOf(HomeRoute, PROJECT) + servers).isSuccess shouldBe true
                val dropped = stack.entries[1]
                val next = ServerRoute(id = Limits.MAX_STACK_DEPTH + 1L)
                router.navigate(ServerPage, next).shouldBeInstanceOf<NavigationResult.Navigated>()
                routes() shouldBe listOf(HomeRoute) + servers + next
                dropped.lifecycle.value shouldBe EntryLifecycle.Closed
                closers.calls.value shouldBe listOf("editor" to LeaveReason.Overflow)
                door.requests.value shouldBe emptyList()
                val second = stack.entries[1]
                router.navigate(ServerPage, ServerRoute(id = 0)).shouldBeInstanceOf<NavigationResult.Navigated>()
                depth shouldBe Limits.MAX_STACK_DEPTH
                second.lifecycle.value shouldBe EntryLifecycle.Closed
                stack.entries.first().route shouldBe HomeRoute
                router.setStack(listOf(HomeRoute) + servers + next + HomeRoute) shouldBe
                    NavigationResult.Denied(Denial.STACK_FULL)
            }
        }

        test("refuse an empty stack") {
            bench {
                shouldThrow<IllegalArgumentException> { router.setStack(emptyList()) }
            }
        }
    }

    context("back and forward") {
        test("back closes the top for good and forward opens its route anew") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.setStack(HomeRoute, PROJECT)
                val closed = top
                val back = router.back().shouldBeInstanceOf<NavigationResult.Navigated>()
                back.entry.route shouldBe HomeRoute
                closed.lifecycle.value shouldBe EntryLifecycle.Closed
                stack.forward shouldBe listOf(projects)
                stack.hasForward shouldBe true
                val reopened = router.forward().shouldBeInstanceOf<NavigationResult.Navigated>().entry
                reopened shouldNotBe closed
                reopened.route shouldBe PROJECT
                gate.kinds shouldBe listOf(NavigationKind.Navigate, NavigationKind.Forward)
                stack.hasForward shouldBe false
            }
        }

        test("a refused forward keeps what going forward would open") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.setStack(HomeRoute, PROJECT)
                router.back()
                gate.decision.value = GuardDecision.Deny(DENIED)
                router.forward() shouldBe NavigationResult.Denied(DENIED)
                stack.forward shouldBe listOf(projects)
            }
        }

        test("a new navigation clears what going forward would open") {
            bench {
                router.setStack(HomeRoute, FIRST)
                router.back()
                router.navigate(ServerPage, SECOND)
                stack.forward shouldBe emptyList()
                router.forward() shouldBe NavigationResult.NoHistory
            }
        }

        test("have no history for a stack of one entry") {
            bench {
                router.back() shouldBe NavigationResult.NoHistory
                router.setStack(HomeRoute)
                router.back() shouldBe NavigationResult.NoHistory
                stack.hasBack shouldBe false
            }
        }
    }

    context("backTo") {
        test("closes every entry above from the top down and keeps them for going forward") {
            bench {
                router.setStack(HomeRoute, FIRST, SECOND, THIRD)
                val home = stack.entries.first()
                val reached = router.backTo(home.id).shouldBeInstanceOf<NavigationResult.Navigated>()
                reached.entry shouldBeSameInstanceAs home
                journal.closed.value.map { [entry, reason] -> entry.route to reason } shouldBe
                    listOf(THIRD to LeaveReason.Back, SECOND to LeaveReason.Back, FIRST to LeaveReason.Back)
                stack.forward shouldBe listOf(ServerPage, ServerPage, ServerPage)
                router.forward()
                routes() shouldBe listOf(HomeRoute, FIRST)
            }
        }

        test("keeps at most the forward limit, which a stack can never exceed") {
            bench {
                val full = (1..Limits.MAX_STACK_DEPTH).map { id -> ServerRoute(id = id.toLong()) }
                router.setStack(full)
                router.backTo(stack.entries.first().id)
                (stack.forward.size <= Limits.MAX_FORWARD) shouldBe true
                stack.forward.size shouldBe Limits.MAX_STACK_DEPTH - 1
            }
        }

        test("finds no entry of another stack and does nothing for the top") {
            bench {
                router.setStack(HomeRoute, FIRST)
                val top = stack.top
                val foreign = EntryId(UuidV7.random())
                router.backTo(foreign) shouldBe NavigationResult.NotFound
                router.backTo(checkNotNull(top).id).shouldBeInstanceOf<NavigationResult.Navigated>()
                stack.top shouldBeSameInstanceAs top
            }
        }
    }

    context("setStack") {
        test("replaces every entry with new ones") {
            bench {
                router.setStack(HomeRoute, FIRST)
                val old = stack.entries
                router.setStack(listOf(SECOND, THIRD)).shouldBeInstanceOf<NavigationResult.Navigated>()
                routes() shouldBe listOf(SECOND, THIRD)
                old.map { entry -> entry.lifecycle.value } shouldBe listOf(EntryLifecycle.Closed, EntryLifecycle.Closed)
            }
        }

        test("leaves the stack as it was for an unknown route or a denied one") {
            val gate = Gate(GuardDecision.Deny(DENIED))
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                router.setStack(HomeRoute)
                router.setStack(FIRST, DialogRoute) shouldBe NavigationResult.NotFound
                router.setStack(FIRST, PROJECT) shouldBe NavigationResult.Denied(DENIED)
                routes() shouldBe listOf(HomeRoute)
            }
        }
    }

    context("toString") {
        test("shows ids and counts, never a route") {
            bench {
                router.setStack(HomeRoute, ServerRoute(id = SECRET_ID))
                val stack = stack
                val top = checkNotNull(stack.top)
                listOf(stack, top, top.id, router, NavigationResult.Navigated(top)).forEach { value ->
                    value.toString().contains(SECRET_ID.toString()) shouldBe false
                }
                stack.toString() shouldBe "BackStack(entries=2, forward=0)"
                top.toString() shouldBe "Entry(servers.detail, ${top.id.value})"
            }
        }
    }
})

private const val SECRET_ID: Long = 987_654_321

private val DENIED: Denial = Denial("projects.locked")
