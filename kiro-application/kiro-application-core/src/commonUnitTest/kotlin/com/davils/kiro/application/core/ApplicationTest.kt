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

import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.fixture.NAME
import com.davils.kiro.application.core.fixture.awaitChildrenOf
import com.davils.kiro.application.core.fixture.ownJob
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.kollect.core.meterRegistry
import com.davils.konfetti.core.eventBus
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val HANDOFF: String = "instance.handoff"

class ApplicationTest : FunSpec({
    context("an application") {
        test("starts its addons with its own shutdown, failure handler and identity, and stops them") {
            withScope { scope ->
                val seen = CompletableDeferred<AddonContext>()
                val probe = createAddon<AddonContext>(id = "com.acme.probe") {
                    start {
                        seen.complete(this)
                        this
                    }
                }
                val application = studio(scope) { kaddon { install(probe) } }
                application.start().failureOrNull() shouldBe null
                application.host.state.value shouldBe HostState.Running
                val context = seen.await()
                context.shutdown shouldBeSameInstanceAs application.shutdown
                context.failures shouldBeSameInstanceAs application.failures
                context.host.name shouldBe NAME
                application.stop().isClean shouldBe true
                application.host.state.value shouldBe HostState.Stopped
                application.failures.isClosed shouldBe true
            }
        }

        test("runs until something shuts it down and returns the report") {
            withScope { scope ->
                val application = studio(scope)
                val stopping = scope.launch {
                    application.host.state.collect { state ->
                        if (state == HostState.Running) {
                            val _ = application.shutdown.initiate(ShutdownReason.Requested(source = "test"))
                        }
                    }
                }
                val report = checkNotNull(application.run().getOrNull())
                report.reason shouldBe ShutdownReason.Requested(source = "test")
                stopping.cancel()
            }
        }

        test("shuts down at once and returns why when its start fails") {
            withScope { scope ->
                val broken = createAddon<Unit>(id = "com.acme.broken") { start { error("broken") } }
                val application = studio(scope) { kaddon { install(broken) } }
                val failure = application.run().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                application.shutdown.isStarted shouldBe true
                application.stop().exitCode shouldBe ExitCode.FAILURE
            }
        }

        test("stops with the exit code of a failure after a start that failed, unless the reason names one") {
            withScope { scope ->
                val broken = createAddon<Unit>(id = "com.acme.broken") { start { error("broken") } }
                val plain = studio(scope) { kaddon { install(broken) } }
                val _ = plain.start()
                val report = plain.stop(ShutdownReason.Requested(source = "test"))
                report.reason shouldBe ShutdownReason.Requested(source = "test", exitCode = ExitCode.FAILURE)
                report.exitCode shouldBe ExitCode.FAILURE
                val named = studio(scope) { kaddon { install(broken) } }
                val _ = named.start()
                named.stop(ShutdownReason.Requested(exitCode = ExitCode.SUCCESS)).exitCode shouldBe ExitCode.SUCCESS
            }
        }

        test("tells a concluded start apart and shuts down without a failure") {
            withScope { scope ->
                val concluding = createAddon<Unit>(id = "com.acme.handoff") { start { conclude(HANDOFF) } }
                val application = studio(scope) { kaddon { install(concluding) } }

                val started = application.start()
                val concluded = started.getOrNull().shouldBeInstanceOf<HostOutcome.Concluded>()
                concluded.reason shouldBe HANDOFF
                application.host.state.value shouldBe HostState.Stopped
                application.stop().isClean shouldBe true
            }
        }

        test("runs a concluded start to its end without showing anything") {
            withScope { scope ->
                val concluding = createAddon<Unit>(id = "com.acme.handoff") { start { conclude(HANDOFF) } }
                val application = studio(scope) { kaddon { install(concluding) } }

                application.run().getOrNull()?.isClean shouldBe true
                application.shutdown.isStarted shouldBe true
            }
        }

        test("names its shutdown after itself and keeps the budgets and tasks the block declares") {
            withScope { scope ->
                val released = CompletableDeferred<Unit>()
                val application = studio(scope) {
                    shutdown {
                        gracePeriod = 12.seconds
                        release { task("files") { action { released.complete(Unit) } } }
                    }
                }
                application.shutdown.configuration.name shouldBe NAME
                application.shutdown.configuration.gracePeriod shouldBe 12.seconds
                val report = application.stop()
                released.isCompleted shouldBe true
                val tasks = report.tasks.map { task -> task.name.value }
                tasks shouldContainAll listOf("files", "kiro.$NAME.events-close", "kiro.$NAME.failures-close")
            }
        }

        test("shares the telemetry it is handed and leaves a bus it does not own open") {
            withScope { scope ->
                val bus = eventBus(scope)
                val registry = meterRegistry()
                val application = studio(scope) {
                    telemetry {
                        events = bus
                        meters = registry
                    }
                }
                application.host.events shouldBeSameInstanceAs bus
                application.host.meters shouldBeSameInstanceAs registry
                application.shutdown.configuration.events shouldBeSameInstanceAs bus
                application.failures.configuration.meters shouldBeSameInstanceAs registry
                val report = application.stop()
                report.tasks.none { task -> task.name.value.contains("events") } shouldBe true
            }
        }

        test("ends its own coroutines after the shutdown and leaves the scope it was given alone") {
            withScope { scope ->
                val application = studio(scope)
                application.start().failureOrNull() shouldBe null
                val own = application.host.scope.ownJob
                val _ = application.stop()
                own.join()
                awaitChildrenOf(scope)
                scope.isActive shouldBe true
            }
        }

        test("writes no log unless an addon brings a logging") {
            withScope { scope ->
                val application = studio(scope)
                application.logger.isEnabled(LogLevel.Error) shouldBe false
                val _ = application.stop()
            }
        }

        test("shows its identity and state only") {
            withScope { scope ->
                val application = studio(scope)
                application.toString() shouldStartWith "Application($NAME@"
                val _ = application.stop()
            }
        }
    }
})
