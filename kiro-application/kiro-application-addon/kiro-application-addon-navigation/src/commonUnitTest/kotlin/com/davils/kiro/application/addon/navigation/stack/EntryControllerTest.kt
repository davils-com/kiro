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

import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.Worker
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.core.controller.ControllerLifecycle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private const val BROKEN: String = "broken"

private fun workersOf(create: (EntryContext<ProjectRoute>) -> Worker): Destination<ProjectRoute, Worker> =
    screen(id = "workers", sample = PROJECT) { controller(create) }

class EntryControllerTest : FunSpec({
    coroutineTestScope = true

    context("the controller of a page") {
        test("is started once and stops completely before the page is gone") {
            val steps = mutableListOf<String>()
            val workers = workersOf { context ->
                context.onClose { reason -> steps += "$reason" }
                Worker(
                    begin = { steps += "started" },
                    end = {
                        delay(1.seconds)
                        steps += "stopped"
                    },
                )
            }
            bench(workers) {
                router.setStack(HomeRoute, PROJECT)
                val worker = controllerOf(workers)
                worker.lifecycle.value shouldBe ControllerLifecycle.Started
                router.back()
                steps shouldBe listOf("started", "${LeaveReason.Back}", "stopped")
                worker.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("holds up no page while it starts") {
            val gate = CompletableDeferred<Unit>()
            val workers = workersOf { _ -> Worker(begin = { gate.await() }) }
            bench(workers) {
                router.setStack(HomeRoute, PROJECT).isSuccess shouldBe true
                controllerOf(workers).lifecycle.value shouldBe ControllerLifecycle.Starting
            }
        }

        test("may leave the page while it starts") {
            val workers = workersOf { context ->
                Worker(
                    begin = {
                        delay(1.seconds)
                        val _ = context.pages.back()
                    },
                )
            }
            bench(workers) {
                router.setStack(HomeRoute, PROJECT)
                val worker = controllerOf(workers)
                delay(2.seconds)
                depth shouldBe 1
                worker.lifecycle.value shouldBe ControllerLifecycle.Stopped
                journal.failures.value shouldBe emptyList()
            }
        }
    }

    context("a controller that fails") {
        test("is reported while the page stays") {
            val failure = IllegalStateException(BROKEN)
            val workers = workersOf { _ -> Worker(begin = { throw failure }) }
            bench(workers) {
                router.setStack(HomeRoute, PROJECT).isSuccess shouldBe true
                val worker = controllerOf(workers)
                worker.work { throw failure }
                journal.contained.value shouldBe List(2) { ForeignCall.Controller to failure }
                worker.lifecycle.value shouldBe ControllerLifecycle.Failed
            }
        }

        test("is reported when it does not stop in time or at all, and the page closes anyway") {
            val failure = IllegalStateException(BROKEN)
            val ends = ArrayDeque<suspend () -> Unit>(listOf({ throw failure }, { awaitCancellation() }))
            val workers = workersOf { _ ->
                val end = ends.removeFirst()
                Worker(end = { end() })
            }
            bench(workers) {
                repeat(2) {
                    router.setStack(HomeRoute, PROJECT)
                    router.back().isSuccess shouldBe true
                }
                journal.failures.value shouldBe listOf(failure, null)
            }
        }

        test("refuses the page when it was used before") {
            val worker = Worker()
            val workers = workersOf { _ -> worker }
            bench(workers) {
                router.setStack(HomeRoute, PROJECT).isSuccess shouldBe true
                router.back().isSuccess shouldBe true
                val refused = router.setStack(HomeRoute, PROJECT).shouldBeInstanceOf<NavigationResult.Failed>()
                refused.stage shouldBe NavigationStage.Controller
                depth shouldBe 1
            }
        }
    }
})
