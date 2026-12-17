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

import com.davils.kiro.application.core.fixture.APPLICATION_NAME
import com.davils.kiro.application.core.fixture.Watched
import com.davils.kiro.application.core.fixture.recorderOf
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.testDispatcher
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.ContributionKey
import com.davils.kiro.application.core.plugin.contributionKey
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.knot.failure.failures
import com.davils.knot.shutdown.shutdown
import com.davils.kollect.core.trace.Tracer
import com.davils.konfetti.testing.testEventBus
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val BASE: String = "base"
private const val TASK: String = "shared.task"
private const val WATCHED: String = "watched"

private val words: ContributionKey<String> = contributionKey("words")

private val Base = createPlugin<String>(name = BASE) {
    contribute(words, "first")
    start { BASE }
}

private val Optional = createPlugin<String>(name = "optional") {
    val base = optional(Base)
    start { base.get() ?: "absent" }
}

private val Collector = createPlugin<List<String>>(name = "collector") {
    contribute(words, "second")
    val contributed = collect(words)
    start { contributed.all() }
}

private val Late = createPlugin<String>(name = "late") {
    val setup = this
    start {
        setup.contribute(words, "too late")
        "late"
    }
}

private val Failing = createPlugin<String>(name = "failing") {
    requires(Base)
    start { error("cannot start") }
}

private fun sharing(name: String) = createPlugin<String>(name = name) {
    shutdown { release { task(TASK) { action { } } } }
    start { name }
}

private fun watching(stopped: MutableStateFlow<List<String>>) = createPlugin<Watched>(name = WATCHED) {
    shutdown { watched ->
        val name = watched.pipeline.identity.name
        release { task("$WATCHED.release") { action { stopped.update { names -> names + name } } } }
    }
    start {
        val job = scope.launch { awaitCancellation() }
        Watched(job, this)
    }
}

private fun blocking(entered: CompletableDeferred<Unit>) = createPlugin<String>(name = "blocking") {
    start {
        entered.complete(Unit)
        awaitCancellation()
    }
}

class ApplicationLifecycleTest : FunSpec({
    context("a start") {
        test("starts every plugin and hands every one its dependencies and contributions") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(Collector)
                    install(Optional)
                    install(Base)
                }
                described.state.value shouldBe ApplicationState.Created
                described.start() shouldBe Outcome.Success(Unit)
                described.state.value shouldBe ApplicationState.Running
                described.plugin(Optional) shouldBe BASE
                described.plugin(Collector) shouldBe listOf("second", "first")
                described.toString() shouldBe "Application(${described.identity}, Running)"
                described.stop()
            }
        }

        test("hands an optional plugin that is not installed as null") {
            withScope { scope ->
                val described = testApplication(scope) { install(Optional) }
                described.start()
                described.plugin(Optional) shouldBe "absent"
                described.plugin(Base) shouldBe null
                described.stop()
            }
        }

        test("starts only once") {
            withScope { scope ->
                val described = testApplication(scope) { install(Base) }
                described.start()
                described.start() shouldBe Outcome.Failure(StartFailure.AlreadyStarted)
                described.stop()
            }
        }

        test("hands every plugin the pipeline of the application") {
            withScope { scope ->
                val bus = testEventBus(scope)
                val external = shutdown(scope)
                val stopped = MutableStateFlow(emptyList<String>())
                val watcher = watching(stopped)
                failures(scope).use { handler ->
                    val described = testApplication(scope, dispatcher = testDispatcher()) {
                        telemetry {
                            events = bus
                            failures = handler
                        }
                        shutdown = external
                        install(watcher)
                    }
                    described.start()
                    val pipeline = checkNotNull(described.plugin(watcher)).pipeline
                    pipeline.identity shouldBe described.identity
                    pipeline.events shouldBeSameInstanceAs bus
                    pipeline.meters shouldBeSameInstanceAs described.meters
                    pipeline.shutdown shouldBeSameInstanceAs external
                    pipeline.failures shouldBeSameInstanceAs handler
                    described.failures shouldBeSameInstanceAs handler
                    pipeline.tracer shouldBe Tracer.None
                    pipeline.dispatcher shouldBe testDispatcher()
                    pipeline.toString() shouldBe "Pipeline($APPLICATION_NAME)"
                    described.stop()
                }
            }
        }

        test("is refused once the shutdown began") {
            withScope { scope ->
                val external = shutdown(scope)
                val described = testApplication(scope) {
                    shutdown = external
                    install(Base)
                }
                external.initiate()
                described.start() shouldBe Outcome.Failure(StartFailure.ShuttingDown)
                described.state.value shouldBe ApplicationState.Stopped
            }
        }

        test("withdraws every plugin and fails the application when its coroutine is cancelled") {
            withScope { scope ->
                val entered = CompletableDeferred<Unit>()
                val described = testApplication(scope) {
                    install(Base)
                    install(blocking(entered))
                }
                val starting = scope.launch(start = CoroutineStart.UNDISPATCHED) { described.start() }
                entered.await()
                starting.cancelAndJoin()
                described.state.value shouldBe ApplicationState.Failed
                described.plugin(Base) shouldBe null
                described.stop()
                described.state.value shouldBe ApplicationState.Failed
            }
        }
    }

    context("a failed start") {
        test("stops every plugin that started and reports the plugin that failed") {
            withScope { scope ->
                val bus = testEventBus(scope)
                val recorder = recorderOf(scope, bus)
                val stopped = MutableStateFlow(emptyList<String>())
                val watcher = watching(stopped)
                val described = testApplication(scope) {
                    telemetry { events = bus }
                    install(watcher)
                    install(Base)
                    install(Failing)
                }
                val outcome = described.start()
                val failure = outcome.failureOrNull().shouldBeInstanceOf<StartFailure.PluginFailed>()
                failure.plugin shouldBe "failing"
                failure.toString() shouldBe "PluginFailed(plugin=failing, cause=IllegalStateException)"
                described.state.value shouldBe ApplicationState.Failed
                described.plugin(Base) shouldBe null
                described.plugin(watcher) shouldBe null
                val event = recorder.awaitCount(1).single().payload
                event shouldBe ApplicationEvent.StartFailed(described.identity, failure)
                described.stop()
                stopped.value shouldBe emptyList()
            }
        }

        test("refuses a plugin whose shutdown task another plugin already registered") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(sharing("one"))
                    install(sharing("two"))
                }
                described.start() shouldBe Outcome.Failure(StartFailure.ShutdownRefused("two"))
                described.stop()
            }
        }

        test("fails a plugin that contributes after its setup") {
            withScope { scope ->
                val described = testApplication(scope) { install(Late) }
                val outcome = described.start()
                val failure = outcome.failureOrNull().shouldBeInstanceOf<StartFailure.PluginFailed>()
                failure.cause.shouldBeInstanceOf<IllegalStateException>()
                described.stop()
            }
        }
    }

    context("a stop") {
        test("runs the shutdown tasks of the plugins, cancels their scopes and refuses another start") {
            withScope { scope ->
                val bus = testEventBus(scope)
                val recorder = recorderOf(scope, bus)
                val stopped = MutableStateFlow(emptyList<String>())
                val watcher = watching(stopped)
                val described = testApplication(scope) {
                    telemetry { events = bus }
                    install(watcher)
                }
                described.start()
                val watched = checkNotNull(described.plugin(watcher))
                described.stop()
                stopped.value shouldBe listOf(APPLICATION_NAME)
                watched.job.isCancelled shouldBe true
                val pluginScope = watched.pipeline.scope
                checkNotNull(pluginScope.coroutineContext[Job]).isCancelled shouldBe true
                described.state.value shouldBe ApplicationState.Stopped
                described.start() shouldBe Outcome.Failure(StartFailure.ShuttingDown)
                recorder.awaitCount(2).map { envelope -> envelope.payload } shouldBe listOf(
                    ApplicationEvent.Started(described.identity, listOf(WATCHED)),
                    ApplicationEvent.Stopping(described.identity),
                )
            }
        }

        test("follows a shutdown the application initiates") {
            withScope { scope ->
                val external = shutdown(scope)
                val described = testApplication(scope) {
                    shutdown = external
                    install(Base)
                }
                described.start()
                val done = CompletableDeferred<Unit>()
                scope.launch {
                    external.initiate()
                    done.complete(Unit)
                }
                done.await()
                described.state.value shouldBe ApplicationState.Stopped
            }
        }

        test("stops an application that never started") {
            withScope { scope ->
                val described = testApplication(scope) { install(Base) }
                described.stop()
                described.state.value shouldBe ApplicationState.Stopped
                described.toString() shouldBe "Application(${described.identity}, Stopped)"
            }
        }
    }
})
