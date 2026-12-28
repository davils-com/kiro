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
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.Tab
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.window.internal.KindLookup
import com.davils.kiro.application.addon.navigation.window.internal.WindowPipeline
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlin.time.Duration.Companion.seconds

private val LOCKED: Denial = Denial("windows.locked")

private const val BROKEN: String = "broken"

private const val EDITORS: String = "editors"

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

class WindowRouterTest : FunSpec({
    coroutineTestScope = true

    context("opening") {
        test("opens a window with the start of its kind and gives it the focus") {
            val main = kindOf()
            desk {
                val opened = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>()
                opened.isSuccess shouldBe true
                val window = opened.window
                windows shouldBe listOf(window)
                router.focused.value shouldBeSameInstanceAs window
                window.kind shouldBeSameInstanceAs main
                window.state.value shouldBe WindowState.Open
                window.routes() shouldBe listOf(HomeRoute)
                log.opened.value shouldBe listOf(window)
                opened.toString() shouldBe "Opened(main, ${window.id})"
                window.toString() shouldBe "WindowHandle(main, ${window.id}, Open)"
                router.toString() shouldBe "WindowRouter(windows=1)"
            }
        }

        test("puts a route on top of the start, or alone when it is of the start") {
            val main = kindOf()
            desk {
                val window = router
                    .open(main, ServerRoute(id = 3))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 3))
                val servers = kindOf(id = "servers") { start(ServerPage) }
                val second = router.open(servers, ServerRoute(id = 4)).shouldBeInstanceOf<WindowOpenResult.Opened>()
                second.window.routes() shouldBe listOf(ServerRoute(id = 4))
                router.open(servers).shouldBeInstanceOf<WindowOpenResult.Refused>().navigation shouldBe
                    NavigationResult.NotFound
            }
        }

        test("titles the window with its top page") {
            val main = kindOf()
            desk {
                val window = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                testCoroutineScheduler.runCurrent()
                window.title.value.literal shouldBe "home"
                window.pages.navigate(ServerPage, ServerRoute(id = 9))
                testCoroutineScheduler.runCurrent()
                window.title.value.literal shouldBe "Server 9"
            }
        }

        test("hands the window to the entries it opens") {
            val panels = panelsOf()
            val main = kindOf()
            desk(panels) {
                val window = router
                    .open(main, PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val top = checkNotNull(window.pages.stack.value.top)
                val panel = checkNotNull(top.controllerOf(panels))
                panel.context.window shouldBeSameInstanceAs window
            }
        }

        test("denies a kind the navigation does not know") {
            desk(options = DeskOptions(kinds = KindLookup { _ -> false })) {
                router.open(kindOf()) shouldBe WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
                router.openWith(kindOf(), emptyList(), NavigationKind.Restore) shouldBe
                    WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
                windows shouldBe emptyList()
            }
        }

        test("refuses a route the kind does not allow and one a guard denies, and opens no window") {
            val gate = Gate(GuardDecision.Deny(LOCKED))
            val locked = screen<ProjectRoute, NoController>(id = "locked", sample = PROJECT) { guard(gate) }
            val main = kindOf { destinations(Home, locked) }
            desk(locked) {
                val unknown = router.open(main, ServerRoute(id = 1)).shouldBeInstanceOf<WindowOpenResult.Refused>()
                unknown.navigation shouldBe NavigationResult.NotFound
                val refused = router.open(main, PROJECT).shouldBeInstanceOf<WindowOpenResult.Refused>()
                refused.navigation shouldBe NavigationResult.Denied(LOCKED)
                refused.isSuccess shouldBe false
                refused.toString() shouldBe "Refused(Denied(windows.locked))"
                windows shouldBe emptyList()
                log.opened.value shouldBe emptyList()
            }
        }

        test("refuses more than the limit of windows") {
            val main = kindOf()
            desk {
                repeat(Limits.MAX_WINDOWS) { router.open(main).isSuccess shouldBe true }
                router.open(main) shouldBe WindowOpenResult.LimitReached
                WindowOpenResult.LimitReached.toString() shouldBe "LimitReached"
            }
        }
    }

    context("windows of a single instance") {
        test("focus the open window and navigate it to the route") {
            val main = kindOf { instances = WindowInstances.Single }
            desk {
                val window = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val requests = scope.async { window.focusRequests.first() }
                testCoroutineScheduler.runCurrent()
                val focused = router.open(main, ServerRoute(id = 5)).shouldBeInstanceOf<WindowOpenResult.Focused>()
                requests.await()
                focused.window shouldBeSameInstanceAs window
                focused.navigation.shouldBeInstanceOf<NavigationResult.Navigated>()
                focused.isSuccess shouldBe true
                focused.toString() shouldBe "Focused(main, ${window.id}, Navigated(servers.detail))"
                router.open(main, ServerRoute(id = 5)).shouldBeInstanceOf<WindowOpenResult.Focused>()
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 5))
                windows shouldBe listOf(window)
            }
        }

        test("focus the open window without a route and report a route it does not allow") {
            val main = kindOf {
                instances = WindowInstances.Single
                destinations(Home)
            }
            desk {
                val window = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val focused = router.open(main).shouldBeInstanceOf<WindowOpenResult.Focused>()
                focused.navigation shouldBe null
                focused.toString() shouldBe "Focused(main, ${window.id}, none)"
                val refused = router.open(main, ServerRoute(id = 1)).shouldBeInstanceOf<WindowOpenResult.Focused>()
                refused.navigation shouldBe NavigationResult.NotFound
                refused.isSuccess shouldBe false
            }
        }
    }

    context("a window of a single instance that closes") {
        test("is opened anew once it closed, and stays the one when it does not") {
            val door = Door()
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            val tray = kindOf {
                instances = WindowInstances.Single
                onLastClosed = LastWindowPolicy.KeepRunning
            }
            desk(editors) {
                val window = router
                    .open(tray, PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                door.confirmation.value = window.pages.confirmation
                val staying = scope.async { router.close(window) }
                window.pages.confirmation.pending
                    .first { request -> request != null }
                val same = scope.async { router.open(tray) }
                testCoroutineScheduler.runCurrent()
                window.pages.confirmation.cancel()
                staying.await().shouldBeInstanceOf<WindowCloseResult.Refused>()
                same.await().shouldBeInstanceOf<WindowOpenResult.Focused>().window shouldBeSameInstanceAs window
                val closing = scope.async { router.close(window) }
                window.pages.confirmation.pending
                    .first { request -> request != null }
                val anew = scope.async { router.open(tray) }
                testCoroutineScheduler.runCurrent()
                window.pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
                val opened = anew.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
                windows shouldBe listOf(opened.window)
            }
        }
    }

    context("focus") {
        test("moves to the window asked for and to the last one left when the focused one closes") {
            val main = kindOf()
            desk {
                val first = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val second = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                router.focused.value shouldBeSameInstanceAs second
                router.focus(first) shouldBe true
                router.focused.value shouldBeSameInstanceAs first
                router.close(first) shouldBe WindowCloseResult.Closed
                router.focused.value shouldBeSameInstanceAs second
                router.focus(first) shouldBe false
                router.close(second) shouldBe WindowCloseResult.Closed
                router.focused.value shouldBe null
            }
        }
    }

    context("closing") {
        test("closes every entry of the window") {
            val main = kindOf()
            desk {
                val window = router
                    .open(main, ServerRoute(id = 1))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                router.close(window) shouldBe WindowCloseResult.Closed
                window.state.value shouldBe WindowState.Closed
                windows shouldBe emptyList()
                journal.closed.value.map { [_, reason] -> reason } shouldBe
                    listOf(LeaveReason.CloseWindow, LeaveReason.CloseWindow)
                log.closed.value shouldBe listOf(window to LeaveReason.CloseWindow)
                router.close(window) shouldBe WindowCloseResult.NotOpen
                WindowCloseResult.Closed.toString() shouldBe "Closed"
                WindowCloseResult.NotOpen.toString() shouldBe "NotOpen"
            }
        }

        test("is refused while a leave guard keeps an entry") {
            val door = Door(LeaveDecision.Stay)
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            val main = kindOf()
            desk(editors) {
                val window = router
                    .open(main, PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val refused = router.close(window).shouldBeInstanceOf<WindowCloseResult.Refused>()
                refused.navigation.shouldBeInstanceOf<NavigationResult.Blocked>()
                refused.toString() shouldBe "Refused(Blocked(editors))"
                door.reasons shouldBe listOf(LeaveReason.CloseWindow)
                window.state.value shouldBe WindowState.Open
                windows shouldBe listOf(window)
                door.decision.value = LeaveDecision.Leave
                router.close(window) shouldBe WindowCloseResult.Closed
            }
        }

        test("is not open twice while the user is asked") {
            val door = Door()
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            val main = kindOf()
            desk(editors) {
                val window = router
                    .open(main, PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                door.confirmation.value = window.pages.confirmation
                val closing = scope.async { router.close(window) }
                window.pages.confirmation.pending
                    .first { request -> request != null }
                window.state.value shouldBe WindowState.Closing
                router.close(window) shouldBe WindowCloseResult.NotOpen
                window.pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
            }
        }

        test("refuses to close all while a window is asked already, and leaves that question alone") {
            val door = Door()
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            desk(editors) {
                val window = router
                    .open(kindOf(), PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                door.confirmation.value = window.pages.confirmation
                val closing = scope.async { router.closeAll() }
                window.pages.confirmation.pending
                    .first { request -> request != null }
                val again = router.closeAll().shouldBeInstanceOf<WindowCloseResult.Refused>()
                again.navigation shouldBe NavigationResult.Busy
                windows shouldBe listOf(window)
                closing.cancelAndJoin()
                window.state.value shouldBe WindowState.Open
                door.confirmation.value = null
                router.closeAll() shouldBe WindowCloseResult.Closed
            }
        }

        test("announces the last windows when they close at the same time") {
            val door = Door()
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            val tray = kindOf { onLastClosed = LastWindowPolicy.KeepRunning }
            desk(editors) {
                val first = router
                    .open(tray, PROJECT)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val second = router.open(tray).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                door.confirmation.value = first.pages.confirmation
                val closing = scope.async { router.close(first) }
                first.pages.confirmation.pending
                    .first { request -> request != null }
                router.close(second) shouldBe WindowCloseResult.Closed
                closings.value shouldBe 1
                first.pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
                closings.value shouldBe 2
            }
        }

        test("works while another window opens, and a window cannot open another one while it opens") {
            val routers = MutableStateFlow<WindowRouter?>(null)
            val opened = MutableStateFlow<WindowOpenResult?>(null)
            val main = kindOf()
            val closing = RouteGuard { _ ->
                val router = checkNotNull(routers.value)
                router.close(router.windows.value.first()) shouldBe WindowCloseResult.Closed
                opened.value = router.open(main)
                GuardDecision.Allow
            }
            val projects = screen<ProjectRoute, NoController>(id = "projects", sample = PROJECT) { guard(closing) }
            desk(projects) {
                routers.value = router
                router.open(main).isSuccess shouldBe true
                router.open(main, PROJECT).isSuccess shouldBe true
                windows.map { window -> window.routes() } shouldBe listOf(listOf(HomeRoute, PROJECT))
                val refused = opened.value.shouldBeInstanceOf<WindowOpenResult.Refused>()
                refused.navigation shouldBe NavigationResult.Busy
            }
        }

        test("closes the entries of a window whose opening was cancelled") {
            val gate = Gate()
            val locked = screen<ProjectRoute, NoController>(id = "locked", sample = PROJECT) { guard(gate) }
            gate.pause.value = 1.seconds
            desk(locked) {
                val children = scope.coroutineContext.job.children
                val before = children.count()
                val opening = scope.async { router.open(kindOf(), PROJECT) }
                val asked = gate.requests
                val _ = asked.first { requests -> requests.isNotEmpty() }
                opening.cancelAndJoin()
                testCoroutineScheduler.runCurrent()
                windows shouldBe emptyList()
                children.count() shouldBe before
            }
        }

        test("closes all windows only when no leave guard refuses") {
            val door = Door(LeaveDecision.Stay)
            val editors = screen<ProjectRoute, Editor>(id = EDITORS, sample = PROJECT) {
                controller { _ -> Editor(door) }
            }
            val main = kindOf()
            desk(editors) {
                router.open(main).isSuccess shouldBe true
                router.open(main, PROJECT).isSuccess shouldBe true
                router.closeAll().shouldBeInstanceOf<WindowCloseResult.Refused>()
                windows.size shouldBe 2
                windows.map { window -> window.state.value } shouldBe listOf(WindowState.Open, WindowState.Open)
                door.decision.value = LeaveDecision.Leave
                router.closeAll(LeaveReason.Exit) shouldBe WindowCloseResult.Closed
                windows shouldBe emptyList()
                door.reasons shouldBe listOf(LeaveReason.Exit, LeaveReason.Exit)
                exits.value shouldBe 1
            }
        }
    }

    context("the last window") {
        test("exits the application when its kind says so") {
            val main = kindOf()
            desk {
                val first = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val second = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                router.close(first)
                exits.value shouldBe 0
                closings.value shouldBe 0
                router.close(second)
                exits.value shouldBe 1
                closings.value shouldBe 1
            }
        }

        test("announces the last windows the user closes before they close, and no window closed by force") {
            val tray = kindOf { onLastClosed = LastWindowPolicy.KeepRunning }
            desk {
                router.open(tray).isSuccess shouldBe true
                router.open(tray).isSuccess shouldBe true
                router.closeAll(LeaveReason.Exit) shouldBe WindowCloseResult.Closed
                closings.value shouldBe 1
                router.open(tray).isSuccess shouldBe true
                router.closeByForce(router.handles, LeaveReason.Withdrawn)
                closings.value shouldBe 1
                exits.value shouldBe 0
            }
        }

        test("keeps the application running when its kind says so, and when windows close by force") {
            val tray = kindOf { onLastClosed = LastWindowPolicy.KeepRunning }
            val main = kindOf()
            desk {
                val window = router
                    .open(tray)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                router.close(window)
                router.open(main).isSuccess shouldBe true
                router.closeByForce(router.handles, LeaveReason.Exit)
                router.closeByForce(emptyList(), LeaveReason.Exit)
                exits.value shouldBe 0
                windows shouldBe emptyList()
            }
        }
    }

    context("a platform with one window") {
        test("opens a second window outside the application") {
            val tab = Tab()
            val main = kindOf()
            desk(options = DeskOptions(platform = tab)) {
                router.open(main).isSuccess shouldBe true
                val external = router.open(main, ServerRoute(id = 3)).shouldBeInstanceOf<WindowOpenResult.External>()
                external.isSuccess shouldBe true
                external.link.text shouldBe "/servers/3"
                external.toString() shouldBe "External"
                tab.links.value.map { link -> link.text } shouldBe listOf("/servers/3")
                windows.size shouldBe 1
            }
        }

        test("reports a second window it could not open") {
            val main = kindOf()
            desk(options = DeskOptions(platform = Tab(false))) {
                router.open(main).isSuccess shouldBe true
                router.open(main) shouldBe WindowOpenResult.Unsupported
                WindowOpenResult.Unsupported.toString() shouldBe "Unsupported"
            }
            val failing = Tab(failure = IllegalStateException(BROKEN))
            desk(options = DeskOptions(platform = failing)) {
                router.open(main).isSuccess shouldBe true
                router.open(main) shouldBe WindowOpenResult.Unsupported
            }
        }
    }

    context("the pipeline") {
        test("may deny a window, and fails closed when it throws before it opens one") {
            val denying = WindowPipeline { request, _ ->
                request.toString() shouldBe "WindowRequest(main, home, Navigate)"
                WindowOpenResult.Denied(LOCKED)
            }
            desk(options = DeskOptions(pipeline = denying)) {
                router.open(kindOf()) shouldBe WindowOpenResult.Denied(LOCKED)
                windows shouldBe emptyList()
            }
            val failing = WindowPipeline { _, _ -> error(BROKEN) }
            desk(options = DeskOptions(pipeline = failing)) {
                val refused = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Refused>()
                refused.navigation.shouldBeInstanceOf<NavigationResult.Failed>().stage shouldBe NavigationStage.Pipeline
            }
        }

        test("opens one window however often it proceeds, and reports it when it throws after") {
            val seen = MutableStateFlow(0)
            val twice = WindowPipeline { _, proceed ->
                seen.update { count -> count + 1 }
                val _ = proceed()
                proceed()
            }
            desk(options = DeskOptions(pipeline = twice)) {
                router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>()
                windows.size shouldBe 1
                seen.value shouldBe 1
            }
            val late = WindowPipeline { _, proceed ->
                val _ = proceed()
                error(BROKEN)
            }
            desk(options = DeskOptions(pipeline = late)) {
                router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>()
            }
        }
    }

    context("the page router of a window") {
        test("finds no destination the kind does not allow") {
            val main = kindOf { destinations(Home) }
            desk {
                val window = router
                    .open(main)
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe NavigationResult.NotFound
                window.pages.navigate(ServerRoute(id = 1)) shouldBe NavigationResult.NotFound
                val unknown = screen<ProjectRoute, NoController>(id = "unknown", sample = PROJECT)
                val all = router
                    .open(kindOf())
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                all.pages.navigate(unknown, PROJECT) shouldBe NavigationResult.NotFound
            }
        }
    }
})
