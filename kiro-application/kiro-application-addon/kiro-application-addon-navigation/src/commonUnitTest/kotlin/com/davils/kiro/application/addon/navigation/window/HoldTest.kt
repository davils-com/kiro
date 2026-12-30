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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Pause
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.snapshotsOf
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.SheetSide
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.setStack
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SECTION_ID: String = "tabs"

private const val STEPS: Int = 24

private val HELD: NavigationResult = NavigationResult.Denied(Denial.CONDITION_ACTIVE)

private val STEP: Duration = 1.milliseconds

private val PAUSE: Duration = 20.milliseconds

private val SETTLED: Duration = 1.seconds

private val ADMINS: Destination<ProjectRoute, NoController> =
    screen(id = "admin", sample = PROJECT) { requires("servers.admin") }

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

private suspend fun Desk.shown(route: Route? = null): WindowHandle =
    router.open(kindOf(), route).shouldBeInstanceOf<WindowOpenResult.Opened>().window

private fun optionsOf(condition: RedirectCondition, access: Access = Access()): DeskOptions =
    DeskOptions(conditions = listOf(condition), access = access)

private fun lockedBy(gate: Gate): Destination<FilesRoute, NoController> =
    screen(id = "lock", sample = FilesRoute) { guard(gate) }

private fun dialogsWith(
    door: Door,
    presentation: Presentation = Presentation.Dialog,
): Destination<DialogRoute, Editor> = screen(id = "dialogs", sample = DialogRoute) {
    this.presentation = presentation
    controller { _ -> Editor(door) }
}

class HoldTest : FunSpec({
    coroutineTestScope = true

    context("a condition that holds") {
        test("denies every other page from the moment it turns true") {
            val locked = MutableStateFlow(false)
            desk(Lock, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                locked.value = true
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe HELD
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("denies other pages while its page still opens") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val locked = MutableStateFlow(false)
            val lock = lockedBy(gate)
            desk(lock, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                locked.value = true
                testCoroutineScheduler.runCurrent()
                val asked = scope.async { window.pages.navigate(ServerPage, ServerRoute(id = 1)) }
                testCoroutineScheduler.advanceTimeBy(PAUSE + STEP)
                asked.await() shouldBe HELD
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("keeps holding when its page does not open and tries again with the next request") {
            val gate = Gate()
            gate.failure.value = IllegalStateException("unreachable")
            val locked = MutableStateFlow(false)
            val lock = lockedBy(gate)
            desk(lock, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
                journal.settled.value
                    .last()
                    .shouldBeInstanceOf<NavigationResult.Failed>()
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe HELD
                testCoroutineScheduler.runCurrent()
                gate.failure.value = null
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe HELD
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("cancels a question that is still open") {
            val door = Door()
            val editors = editorsWith(door)
            val locked = MutableStateFlow(false)
            desk(Lock, editors, options = optionsOf(conditionOf(locked))) {
                val window = shown(PROJECT)
                door.confirmation.value = window.pages.confirmation
                val leaving = scope.async { window.pages.back() }
                testCoroutineScheduler.runCurrent()
                locked.value = true
                testCoroutineScheduler.runCurrent()
                leaving.await() shouldBe HELD
                window.pages.confirmation.pending.value shouldBe null
                window.routes() shouldBe listOf(HomeRoute, PROJECT, FilesRoute)
            }
        }

        test("shows its page before a new window is published") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val lock = lockedBy(gate)
            desk(lock, options = optionsOf(conditionOf(MutableStateFlow(true)))) {
                val opening = scope.async { router.open(kindOf()) }
                testCoroutineScheduler.runCurrent()
                windows shouldBe emptyList()
                testCoroutineScheduler.advanceTimeBy(PAUSE + STEP)
                val window = opening.await().shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("refuses a new window for a page it does not allow without creating the page") {
            val created = MutableStateFlow(0)
            val editors = screen<ProjectRoute, Editor>(id = "editors", sample = PROJECT) {
                controller { _ ->
                    created.update { count -> count + 1 }
                    Editor(Door())
                }
            }
            desk(Lock, editors, options = optionsOf(conditionOf(MutableStateFlow(true)))) {
                router
                    .open(kindOf(), PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Refused>()
                    .navigation shouldBe HELD
                created.value shouldBe 0
                windows shouldBe emptyList()
            }
        }

        test("denies what the guard of an allowed page leads to") {
            val gate = Gate()
            val login = screen<TabsRoute, NoController>(id = "login", sample = TabsRoute) { guard(gate) }
            val locked = MutableStateFlow(true)
            desk(Lock, login, options = optionsOf(conditionOf(locked) { allow(login) })) {
                val window = shown()
                testCoroutineScheduler.runCurrent()
                window.pages.navigate(login, TabsRoute).isSuccess shouldBe true
                window.pages.back().isSuccess shouldBe true
                gate.decision.value = GuardDecision.Redirect(ServerRoute(id = 1))
                val before = window.pages.stack.value
                window.pages.forward() shouldBe HELD
                window.pages.navigate(login, TabsRoute) shouldBe HELD
                window.pages.setStack(TabsRoute) shouldBe HELD
                window.pages.stack.value shouldBeSameInstanceAs before
                gate.decision.value = GuardDecision.Redirect(FilesRoute)
                window.pages.navigate(login, TabsRoute).isSuccess shouldBe true
            }
        }

        test("holds the sections of the pages it allows") {
            val tabs = screen<TabsRoute, NoController>(id = SECTION_ID, sample = TabsRoute) {
                sections { section(Pause, OverviewRoute) }
            }
            val locked = MutableStateFlow(true)
            desk(Lock, tabs, options = optionsOf(conditionOf(locked) { allow(tabs) })) {
                val window = shown()
                testCoroutineScheduler.runCurrent()
                window.pages.navigate(tabs, TabsRoute).isSuccess shouldBe true
                val top = checkNotNull(window.pages.stack.value.top)
                val sections = checkNotNull(top.sections)
                val pages = sections.pages(sections.sections.single())
                val shown = pages.stack.value.entries
                    .map { entry -> entry.route }
                shown shouldBe listOf(OverviewRoute)
                pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe HELD
            }
        }

        test("shows its page although a role is taken away at the same moment") {
            repeat(STEPS) { index ->
                listOf(true, false).forEach { isLockedFirst ->
                    val gate = Gate()
                    gate.pause.value = PAUSE
                    val lock = lockedBy(gate)
                    val locked = MutableStateFlow(false)
                    val access = Access(principal = principal("alice", "servers.admin"))
                    desk(lock, ADMINS, options = optionsOf(conditionOf(locked), access)) {
                        val window = shown(PROJECT)
                        val changes = listOf({ locked.value = true }, { access.principal.value = null })
                        val ordered = changes.takeIf { isLockedFirst } ?: changes.asReversed()
                        ordered.first().invoke()
                        testCoroutineScheduler.advanceTimeBy(STEP * index)
                        ordered.last().invoke()
                        testCoroutineScheduler.advanceTimeBy(SETTLED)
                        window.routes().last() shouldBe FilesRoute
                    }
                }
            }
        }

        test("shows its page although a destination is withdrawn at the same moment") {
            val gate = Gate()
            gate.pause.value = PAUSE
            val lock = lockedBy(gate)
            val locked = MutableStateFlow(false)
            val gone = MutableStateFlow<Set<Destination<*, *>>>(emptySet())
            val options = DeskOptions(conditions = listOf(conditionOf(locked)), gone = gone)
            desk(lock, options = options) {
                val window = shown(ServerRoute(id = 1))
                locked.value = true
                testCoroutineScheduler.advanceTimeBy(STEP)
                gone.value = setOf(ServerPage)
                handleOf(window).router.withdraw()
                testCoroutineScheduler.advanceTimeBy(SETTLED)
                window.routes().last() shouldBe FilesRoute
            }
        }
    }

    context("the hold of a page router") {
        test("says what may be opened, run and shown") {
            val locked = MutableStateFlow(false)
            val condition = conditionOf(locked) {
                allow(ServerPage)
                allowAction("app.sign-out")
            }
            desk(Lock, options = optionsOf(condition)) {
                val window = shown(ServerRoute(id = 1))
                window.pages.hold.value shouldBe null
                locked.value = true
                testCoroutineScheduler.runCurrent()
                val hold = checkNotNull(window.pages.hold.value)
                val entries = window.pages.stack.value.entries
                hold.entry shouldBe entries.last().id
                hold.allows(ServerPage) shouldBe true
                hold.allows(Lock) shouldBe true
                hold.allows(Home) shouldBe false
                hold.allowsAction("app.sign-out") shouldBe true
                hold.allowsAction("app.save") shouldBe false
                hold.shown(entries) shouldBe entries.takeLast(1)
                hold.shown(entries.dropLast(1)) shouldBe entries.subList(fromIndex = 1, toIndex = 2)
                hold.toString() shouldBe "PageHold(destinations=2, actions=1)"
                val again = checkNotNull(window.pages.hold.value)
                again.hashCode() shouldBe hold.hashCode()
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.pages.hold.value shouldBe null
            }
        }
    }

    context("what lies under the page of a condition") {
        listOf(Presentation.Dialog, Presentation.Sheet(SheetSide.End)).forEach { presentation ->
            test("keeps an open $presentation and does not ask it to leave") {
                val door = Door(LeaveDecision.Stay)
                val dialogs = dialogsWith(door = door, presentation = presentation)
                val locked = MutableStateFlow(false)
                desk(Lock, dialogs, options = optionsOf(conditionOf(locked))) {
                    val window = shown()
                    window.pages.navigate(dialogs, DialogRoute).isSuccess shouldBe true
                    val before = window.pages.stack.value.entries
                    locked.value = true
                    testCoroutineScheduler.runCurrent()
                    window.routes() shouldBe listOf(HomeRoute, DialogRoute, FilesRoute)
                    locked.value = false
                    testCoroutineScheduler.runCurrent()
                    window.pages.stack.value.entries shouldBe before
                    door.requests.value shouldBe emptyList()
                }
            }
        }

        test("is not asked while it is hidden") {
            val door = Door()
            val editors = editorsWith(door)
            val locked = MutableStateFlow(false)
            desk(Lock, editors, options = optionsOf(conditionOf(locked))) {
                val window = shown(PROJECT)
                door.confirmation.value = window.pages.confirmation
                locked.value = true
                testCoroutineScheduler.runCurrent()
                val closing = scope.async { router.close(window) }
                testCoroutineScheduler.runCurrent()
                window.pages.confirmation.pending.value shouldBe null
                closing.await().shouldBeInstanceOf<WindowCloseResult.Refused>()
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, PROJECT)
            }
        }

        test("comes back when an allowed page above refuses to leave") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsWith(door)
            val locked = MutableStateFlow(true)
            desk(Lock, editors, options = optionsOf(conditionOf(locked) { allow(editors) })) {
                val window = shown()
                testCoroutineScheduler.runCurrent()
                window.pages.navigate(editors, PROJECT).isSuccess shouldBe true
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, PROJECT)
                door.reasons shouldBe listOf(LeaveReason.Condition)
            }
        }

        test("comes back when the page of the condition refuses to leave") {
            val door = Door(LeaveDecision.Stay)
            val lock = screen<FilesRoute, Editor>(id = "lock", sample = FilesRoute) { controller { _ -> Editor(door) } }
            val locked = MutableStateFlow(true)
            desk(lock, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                testCoroutineScheduler.runCurrent()
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("stays under one page when the condition turns true again") {
            val locked = MutableStateFlow(false)
            desk(Lock, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                repeat(STEPS) {
                    locked.value = true
                    testCoroutineScheduler.runCurrent()
                    window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                    locked.value = false
                    locked.value = true
                    testCoroutineScheduler.runCurrent()
                    window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                    locked.value = false
                    testCoroutineScheduler.runCurrent()
                    window.routes() shouldBe listOf(HomeRoute)
                }
            }
        }

        test("is part of a snapshot with its dialog") {
            val dialogs = dialogsWith(Door())
            val locked = MutableStateFlow(false)
            desk(Lock, dialogs, options = optionsOf(conditionOf(locked))) {
                val window = shown()
                window.pages.navigate(dialogs, DialogRoute).isSuccess shouldBe true
                val before = snapshotsOf().capture()
                locked.value = true
                testCoroutineScheduler.runCurrent()
                snapshotsOf().capture().text shouldBe before.text
            }
        }
    }
})
