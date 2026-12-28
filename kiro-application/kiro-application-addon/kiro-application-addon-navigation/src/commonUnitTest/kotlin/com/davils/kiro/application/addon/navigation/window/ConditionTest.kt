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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.BrokenFlag
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Pause
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.ConditionTargets
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import com.davils.kore.core.validation.validateOrThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val EDITORS: String = "editors"

private const val LOCK: String = "lock"

private const val PAUSE: String = "pause"

private const val SUBJECT: String = "navigation"

private val ADMINS: Destination<ProjectRoute, NoController> =
    screen(id = "admin", sample = PROJECT) { requires("servers.admin") }

private const val SECRET: String = "s3cr3t"

private val HELD: NavigationResult = NavigationResult.Denied(Denial.CONDITION_ACTIVE)

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

private fun editorsOf(door: Door): Destination<ProjectRoute, Editor> =
    screen(id = EDITORS, sample = PROJECT) { controller { _ -> Editor(door) } }

private fun targetsOf(
    global: List<RedirectCondition> = emptyList(),
    scoped: List<RedirectCondition> = emptyList(),
    index: DestinationIndex,
): ConditionTargets = ConditionTargets(global = global, scoped = scoped, lookup = index).validateOrThrow(SUBJECT)

class ConditionTest : FunSpec({
    coroutineTestScope = true

    context("a reactive redirect") {
        test("sends the router to its route while the condition holds and returns once it ends") {
            val locked = MutableStateFlow(false)
            val options = DeskOptions(conditions = listOf(conditionOf(locked)))
            desk(Lock, options = options) {
                val window = router
                    .open(kindOf(), ServerRoute(id = 1))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1), FilesRoute)
                journal.entered.value shouldBe listOf(LOCK)
                window.pages.navigate(ServerPage, ServerRoute(id = 2)) shouldBe HELD
                window.pages.back() shouldBe HELD
                window.pages.setStack(listOf(HomeRoute)) shouldBe HELD
                handleOf(window).watcher.base?.origin shouldBe window.pages.stack.value.entries[1]
                    .id
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
                journal.left.value shouldBe listOf(LOCK)
                journal.closed.value
                    .last()
                    .second shouldBe LeaveReason.Condition
                handleOf(window).watcher.base shouldBe null
                window.pages.navigate(ServerPage, ServerRoute(id = 2)).isSuccess shouldBe true
            }
        }

        test("applies at once when its condition is true as the window opens") {
            val locked = MutableStateFlow(true)
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
            }
        }

        test("stays where it is when it does not return") {
            val locked = MutableStateFlow(true)
            val options = DeskOptions(conditions = listOf(conditionOf(locked) { isReturning = false }))
            desk(Lock, options = options) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                journal.left.value shouldBe listOf(LOCK)
            }
        }

        test("closes what it replaces by force without asking") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsOf(door)
            val locked = MutableStateFlow(false)
            val condition = conditionOf(locked) {
                isForced = true
                launch = Launch.Replace
            }
            desk(Lock, editors, options = DeskOptions(conditions = listOf(condition))) {
                val window = router.open(kindOf(), PROJECT).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                door.requests.value shouldBe emptyList()
                journal.closed.value
                    .single()
                    .second shouldBe LeaveReason.Condition
            }
        }

        test("asks the leave guards and tries again each time the router settles") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsOf(door)
            val locked = MutableStateFlow(false)
            val condition = conditionOf(locked) { launch = Launch.Replace }
            desk(Lock, editors, options = DeskOptions(conditions = listOf(condition))) {
                val window = router.open(kindOf(), PROJECT).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, PROJECT)
                door.reasons shouldBe listOf(LeaveReason.Condition)
                journal.entered.value shouldBe emptyList()
                door.decision.value = LeaveDecision.Leave
                window.pages.forward() shouldBe NavigationResult.NoHistory
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                door.reasons shouldBe listOf(LeaveReason.Condition, LeaveReason.Condition)
            }
        }

        test("allows the destinations it lists, and every destination when it does not hold") {
            val locked = MutableStateFlow(true)
            val allowing = conditionOf(locked) { allow(ServerPage) }
            desk(Lock, Search, options = DeskOptions(conditions = listOf(allowing))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
                window.pages.navigate(Search, SearchRoute(text = "a", page = null)) shouldBe HELD
            }
            val free = conditionOf(MutableStateFlow(true)) { isHolding = false }
            desk(Lock, Search, options = DeskOptions(conditions = listOf(free))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.pages.navigate(Search, SearchRoute(text = "a", page = null)).isSuccess shouldBe true
            }
        }

        test("gives way to one of higher priority and takes over again when it ends") {
            val first = MutableStateFlow(false)
            val second = MutableStateFlow(false)
            val main = kindOf { redirectWhen(second, OverviewRoute) }
            desk(Lock, Pause, options = DeskOptions(conditions = listOf(conditionOf(first)))) {
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                second.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute)
                first.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute, FilesRoute)
                first.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute)
                journal.left.value shouldBe listOf(LOCK)
                second.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
                journal.entered.value shouldBe listOf(PAUSE, LOCK)
                journal.left.value shouldBe listOf(LOCK, PAUSE)
            }
        }

        test("keeps one of higher priority when one of lower priority turns true") {
            val first = MutableStateFlow(true)
            val second = MutableStateFlow(false)
            val main = kindOf { redirectWhen(second, OverviewRoute) }
            desk(Lock, Pause, options = DeskOptions(conditions = listOf(conditionOf(first)))) {
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                second.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                first.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute)
            }
        }

        test("enters the next one anew when the redirect it gave way to was replaced") {
            val first = MutableStateFlow(false)
            val second = MutableStateFlow(false)
            val main = kindOf { redirectWhen(second, OverviewRoute) }
            val replacing = conditionOf(first) { launch = Launch.Replace }
            desk(Lock, Pause, options = DeskOptions(conditions = listOf(replacing))) {
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                second.value = true
                testCoroutineScheduler.runCurrent()
                first.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                first.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute)
                journal.entered.value shouldBe listOf(PAUSE, LOCK, PAUSE)
                second.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("of a destination applies only while that destination is the top page") {
            val locked = MutableStateFlow(true)
            val guarded = screen<TabsRoute, NoController>(id = "guarded", sample = TabsRoute) {
                redirectWhen(locked, FilesRoute)
            }
            desk(Lock, guarded) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
                window.pages.navigate(guarded, TabsRoute).isSuccess shouldBe true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, TabsRoute, FilesRoute)
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, TabsRoute)
            }
        }

        test("applies to a kind of window that does not list its page") {
            val locked = MutableStateFlow(true)
            val main = kindOf { destinations(Home) }
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                window.pages.back() shouldBe HELD
            }
        }

        test("shows its page again when the page was cut from the stack") {
            val locked = MutableStateFlow(false)
            val access = Access(principal = principal("alice", "servers.admin"))
            val options = DeskOptions(conditions = listOf(conditionOf(locked)), access = access)
            desk(Lock, ADMINS, options = options) {
                val window = router.open(kindOf(), PROJECT).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, PROJECT, FilesRoute)
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe HELD
            }
        }

        test("leaves no way forward to its page once it ended") {
            val locked = MutableStateFlow(true)
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                locked.value = false
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
                window.pages.stack.value.hasForward shouldBe false
            }
        }

        test("contains a failing flow, which counts as false") {
            val locked = MutableStateFlow(true)
            val conditions = listOf(conditionOf(BrokenFlag()), conditionOf(locked, to = OverviewRoute))
            desk(Lock, Pause, options = DeskOptions(conditions = conditions)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute)
                journal.broken.value
                    .single()
                    .shouldBeInstanceOf<IllegalStateException>()
            }
        }

        test("does nothing for a route of no destination") {
            val locked = MutableStateFlow(true)
            desk(options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                testCoroutineScheduler.runCurrent()
                window.routes() shouldBe listOf(HomeRoute)
                journal.entered.value shouldBe emptyList()
            }
        }

        test("shows nothing of its route") {
            val condition = conditionOf(MutableStateFlow(false), to = SearchRoute(text = SECRET, page = null))
            condition.toString() shouldBe "RedirectCondition(to=SearchRoute, launch=Push)"
            condition.toString() shouldNotContain SECRET
        }

        test("is refused when it leads to no public page of the navigation") {
            val flag = MutableStateFlow(false)
            val dialogs = screen<DialogRoute, NoController>(id = "dialogs", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            val index = DestinationIndex(listOf(Home, Lock, dialogs, ADMINS))
            val unknown = listOf(conditionOf(flag, to = TabsRoute))
            codesOf { targetsOf(global = unknown, index = index) } shouldBe
                setOf(ViolationCodes.CONDITION_TARGET_UNKNOWN)
            val wrong = listOf(conditionOf(flag, to = DialogRoute), conditionOf(flag, to = PROJECT))
            codesOf { targetsOf(scoped = wrong, index = index) } shouldBe
                setOf(ViolationCodes.CONDITION_TARGET_NOT_A_PAGE, ViolationCodes.CONDITION_TARGET_REQUIRES_ROLE)
            val many = List(Limits.MAX_CONDITIONS + 1) { conditionOf(flag) }
            codesOf { targetsOf(global = many, index = index) } shouldBe
                setOf(ViolationCodes.TOO_MANY_CONDITIONS)
            val valid = targetsOf(global = listOf(conditionOf(flag)), index = index)
            valid.toString() shouldBe "ConditionTargets(global=1, scoped=0)"
        }

        test("is refused beyond the limit") {
            val flag = MutableStateFlow(false)
            codesOf {
                kindOf { repeat(Limits.MAX_CONDITIONS + 1) { redirectWhen(flag, FilesRoute) } }
            } shouldBe setOf(ViolationCodes.TOO_MANY_CONDITIONS)
            codesOf {
                screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                    repeat(Limits.MAX_CONDITIONS + 1) { redirectWhen(flag, FilesRoute) }
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY_CONDITIONS)
        }
    }
})
