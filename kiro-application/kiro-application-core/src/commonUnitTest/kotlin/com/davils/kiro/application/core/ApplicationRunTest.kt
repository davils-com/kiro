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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.fixture.recorderOf
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.konfetti.testing.testEventBus
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val WORKER: String = "worker"
private const val CRASHING: String = "crashing"

private val Worker = createPlugin<String>(name = WORKER) { start { WORKER } }

private fun crashing(launched: CompletableDeferred<Unit>) = createPlugin<String>(name = CRASHING) {
    start { CRASHING }
    started {
        scope.launch {
            launched.complete(Unit)
            error("lost the connection")
        }
    }
}

class ApplicationRunTest : FunSpec({
    context("a run") {
        test("starts the application and returns the report of its shutdown once it stopped") {
            withScope { scope ->
                val described = testApplication(scope) { install(Worker) }
                val running = scope.async { described.run() }
                described.state.first { state -> state == ApplicationState.Running }
                described.plugin(Worker) shouldBe WORKER
                val _ = described.stop()
                running.await().getOrNull() shouldNotBe null
                described.state.value shouldBe ApplicationState.Stopped
            }
        }

        test("stops the application and returns the failure when the start fails") {
            withScope { scope ->
                val failing = createPlugin<String>(name = "failing") { start { error("cannot start") } }
                val described = testApplication(scope) { install(failing) }
                val outcome = described.run()
                outcome.failureOrNull().shouldBeInstanceOf<StartFailure.PluginFailed>()
                described.shutdown.isStarted shouldBe true
                described.state.value shouldBe ApplicationState.Failed
            }
        }
    }

    context("a failure of a plugin while the application runs") {
        test("is reported as an event and leaves the application and the other plugins running") {
            withScope { scope ->
                val bus = testEventBus(scope)
                val recorder = recorderOf(scope, bus)
                val launched = CompletableDeferred<Unit>()
                val described = testApplication(scope) {
                    telemetry { events = bus }
                    install(Worker)
                    install(crashing(launched))
                }
                described.start() shouldBe Outcome.Success(Unit)
                launched.await()
                val events = recorder.awaitCount(2).map { envelope -> envelope.payload }
                val failed = events.filterIsInstance<ApplicationEvent.PluginFailed>().single()
                failed.plugin shouldBe CRASHING
                failed.cause.message shouldBe "lost the connection"
                described.state.value shouldBe ApplicationState.Running
                described.plugin(Worker) shouldBe WORKER
                described.stop()
            }
        }
    }
})
