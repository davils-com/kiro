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
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Panel
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.core.controller.ControllerLifecycle
import com.davils.kiro.application.core.controller.NoController
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

private val PICKED: ResultKey<String> = resultKey(name = "picked")

private val OTHER: ResultKey<Int> = resultKey(name = "other")

private const val ANSWER: String = "answer"

private const val PANEL: String = "panel"

private const val BROKEN: String = "broken"

class EntryTest : FunSpec({
    coroutineTestScope = true

    context("controllers") {
        test("are created per entry with the context of the entry") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(HomeRoute, PROJECT)
                val entry = top
                val panel = checkNotNull(entry.controllerOf(panels))
                panel.context.route shouldBe PROJECT
                panel.context.entry shouldBeSameInstanceAs entry
                panel.context.pages shouldBeSameInstanceAs router
                panel.context.toString() shouldBe "EntryContext(panels)"
                entry.controllerOf(Home) shouldBe null
                stack.entries.first().controllerOf(Home) shouldBe NoController
            }
        }

        test("leave the stack as it was and release the entry when one fails") {
            val closers = Closers()
            val panels = screen<ProjectRoute, Panel>(id = "broken.panels", sample = PROJECT) {
                controller { context ->
                    context.onClose { reason -> closers.record(name = PANEL, reason = reason) }
                    error(BROKEN)
                }
            }
            bench(panels) {
                router.setStack(HomeRoute)
                val failed = router.navigate(panels, PROJECT).shouldBeInstanceOf<NavigationResult.Failed>()
                failed.stage shouldBe NavigationStage.Controller
                depth shouldBe 1
                closers.calls.value shouldBe listOf(PANEL to LeaveReason.Abandoned)
                router.setStack(PROJECT).shouldBeInstanceOf<NavigationResult.Failed>()
                stack.entries.single().route shouldBe HomeRoute
            }
        }

        test("release the entries already created when a later one fails") {
            val closers = Closers()
            val panels = screen<ProjectRoute, Panel>(id = "broken.panels", sample = PROJECT) {
                controller { _ -> error(BROKEN) }
            }
            val homes = screen<HomeRoute, Panel>(id = "homes", sample = HomeRoute) {
                controller { context ->
                    context.onClose { reason -> closers.record(name = "home", reason = reason) }
                    Panel(context)
                }
            }
            bench(homes, panels) {
                router.setStack(HomeRoute, PROJECT).shouldBeInstanceOf<NavigationResult.Failed>()
                closers.calls.value shouldBe listOf("home" to LeaveReason.Abandoned)
                stack.entries shouldBe emptyList()
            }
        }
    }

    context("closing") {
        test("runs the close handlers in reverse order and stops the controller") {
            val closers = Closers()
            val panels = panelsOf { panel ->
                panel.context.onClose { reason -> closers.record(name = "first", reason = reason) }
                panel.context.onClose { reason -> closers.record(name = "second", reason = reason) }
            }
            bench(panels) {
                router.setStack(HomeRoute, PROJECT)
                val panel = controllerOf(panels)
                router.back()
                closers.calls.value shouldBe listOf("second" to LeaveReason.Back, "first" to LeaveReason.Back)
                panel.lifecycle.value shouldBe ControllerLifecycle.Stopped
                shouldThrow<IllegalStateException> { panel.context.onClose { } }
                shouldThrow<IllegalStateException> { panel.context.leaveGuard(Door()) }
                shouldThrow<IllegalStateException> { panel.context.setResult(PICKED, ANSWER) }
            }
        }

        test("reports close handlers that fail or take too long and closes anyway") {
            val failure = IllegalStateException(BROKEN)
            val panels = panelsOf { panel ->
                panel.context.onClose { _ -> throw failure }
                panel.context.onClose { _ -> delay(1.seconds * Limits.MAX_RESULTS) }
            }
            bench(panels) {
                router.setStack(HomeRoute, PROJECT)
                val entry = top
                router.back().isSuccess shouldBe true
                journal.failures.value shouldBe listOf(null, failure)
                entry.lifecycle.value shouldBe EntryLifecycle.Closed
            }
        }
    }

    context("the context") {
        test("sets the title within its limit") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(PROJECT)
                val entry = top
                val panel = checkNotNull(entry.controllerOf(panels))
                entry.title.value.literal shouldBe "panels"
                panel.context.title("Project")
                entry.title.value.literal shouldBe "Project"
                shouldThrow<IllegalArgumentException> { panel.context.title("x".repeat(Limits.MAX_TITLE_LENGTH + 1)) }
            }
        }

        test("is offered by the entry itself, so that a leave guard registered through it blocks a back") {
            bench {
                router.setStack(HomeRoute, ServerRoute(id = 1))
                val entry = top
                entry.context.route shouldBe ServerRoute(id = 1)
                entry.context.entry shouldBeSameInstanceAs entry
                entry.context.pages shouldBeSameInstanceAs router
                entry.context.window shouldBe null
                val handle = entry.context.leaveGuard(Door(LeaveDecision.Stay))
                router.back().shouldBeInstanceOf<NavigationResult.Blocked>()
                handle.dispose()
                router.back().isSuccess shouldBe true
                shouldThrow<IllegalStateException> { entry.context.leaveGuard(Door()) }
            }
        }

        test("bounds its guards, close handlers and results") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(PROJECT)
                val context = controllerOf(panels).context
                repeat(Limits.MAX_GUARDS) { context.leaveGuard(Door()) }
                shouldThrow<IllegalStateException> { context.leaveGuard(Door()) }
                repeat(Limits.MAX_CLOSE_HANDLERS) { context.onClose { } }
                shouldThrow<IllegalStateException> { context.onClose { } }
                repeat(Limits.MAX_RESULTS - 1) { index -> context.setResult(resultKey<Int>(name = "key"), index) }
                context.setResult(PICKED, ANSWER)
                context.setResult(PICKED, ANSWER)
                shouldThrow<IllegalStateException> { context.setResult(OTHER, 1) }
            }
        }
    }

    context("results") {
        test("are delivered when the entry is closed") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(HomeRoute)
                val picking = scope.async { router.navigateForResult(panels, PROJECT, key = PICKED) }
                val panel = waitForPanel(router = router, panels = panels)
                panel.context.setResult(OTHER, 1)
                panel.context.setResult(PICKED, ANSWER)
                router.back()
                picking.await() shouldBe PageResult.Delivered(ANSWER)
                PageResult.Delivered(ANSWER).hashCode() shouldBe ANSWER.hashCode()
                PageResult.Delivered(ANSWER).toString() shouldBe "Delivered"
            }
        }

        test("are dismissed when the entry closes without one") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(HomeRoute)
                val picking = scope.async { router.navigateForResult(panels, PROJECT, key = PICKED) }
                waitForPanel(router = router, panels = panels)
                router.back()
                picking.await() shouldBe PageResult.Dismissed
            }
        }

        test("say why the entry was not opened") {
            val gate = Gate(GuardDecision.Deny(Denial("projects.locked")))
            val projects = projectsGuardedBy(gate)
            bench(projects) {
                val result = router.navigateForResult(projects, PROJECT, key = PICKED)
                result.shouldBeInstanceOf<PageResult.NotOpened>().result shouldBe
                    NavigationResult.Denied(Denial("projects.locked"))
                result.toString() shouldBe "NotOpened(Denied(projects.locked))"
            }
        }

        test("are dismissed beyond the limit of waiting callers") {
            val panels = panelsOf()
            bench(panels) {
                router.setStack(PROJECT)
                val waiting = (0..Limits.MAX_RESULTS).map {
                    scope.async {
                        router.navigateForResult(
                            destination = panels,
                            route = PROJECT,
                            key = PICKED,
                            options = NavigationOptions(launch = Launch.SingleTop),
                        )
                    }
                }
                val panel = waitForPanel(router = router, panels = panels)
                testCoroutineScheduler.runCurrent()
                panel.context.setResult(PICKED, ANSWER)
                router.navigate(Home, HomeRoute) { launch = Launch.Reset }
                val results = waiting.map { found -> found.await() }
                results.count { result -> result == PageResult.Dismissed } shouldBe 1
            }
        }
    }
})

private suspend fun waitForPanel(router: PageRouter, panels: Destination<ProjectRoute, Panel>): Panel {
    val stack = router.stack.first { found -> found.top?.destination === panels }
    val entry = checkNotNull(stack.top)
    return checkNotNull(entry.controllerOf(panels))
}
