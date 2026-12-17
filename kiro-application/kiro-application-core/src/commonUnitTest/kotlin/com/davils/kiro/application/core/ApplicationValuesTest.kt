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

import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.internal.plugin.ContributionBoard
import com.davils.kiro.application.core.internal.plugin.Slot
import com.davils.kiro.application.core.plugin.ContributionKey
import com.davils.kiro.application.core.plugin.Unconfigured
import com.davils.kiro.application.core.plugin.UnconfiguredBuilder
import com.davils.kiro.application.core.plugin.contributionKey
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.kollect.core.meterRegistry
import com.davils.kollect.core.trace.Tracer
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.random.Entropy
import com.davils.kore.core.random.SecureEntropy
import com.davils.kore.kheck.Logger
import com.davils.kore.testing.TestClock
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TestTimeSource

private const val VERSION: String = "1.4.0"
private const val PLUGIN: String = "plugin"
private const val OTHER: String = "other"
private const val FIRST: String = "019ad1e0-0000-7000-8000-000000000001"

private val nobody: ContributionKey<String> = contributionKey("nobody")

private val Lonely = createPlugin<List<String>>(name = "lonely") {
    val found = collect(nobody)
    start { found.all() }
}

private fun identityOf(name: String): ApplicationIdentity {
    val builder = ApplicationIdentityBuilder(UuidV7.parse(FIRST))
    builder.name = name
    builder.version = VERSION
    return builder.build()
}

class ApplicationValuesTest : FunSpec({
    val atlas = identityOf("atlas")
    val beacon = identityOf("beacon")

    context("the events") {
        test("are equal by their application and their content") {
            val started = ApplicationEvent.Started(atlas, listOf(PLUGIN))
            started shouldBe ApplicationEvent.Started(atlas, listOf(PLUGIN))
            started.hashCode() shouldBe ApplicationEvent.Started(atlas, listOf(PLUGIN)).hashCode()
            started shouldNotBe ApplicationEvent.Started(beacon, listOf(PLUGIN))
            started shouldNotBe ApplicationEvent.Started(atlas, listOf(OTHER))
            started.equals(PLUGIN) shouldBe false
            started.toString() shouldBe "Started(application=$atlas, plugins=[plugin])"
            val failed = ApplicationEvent.StartFailed(atlas, StartFailure.AlreadyStarted)
            failed shouldBe ApplicationEvent.StartFailed(atlas, StartFailure.AlreadyStarted)
            failed.hashCode() shouldBe ApplicationEvent.StartFailed(atlas, StartFailure.AlreadyStarted).hashCode()
            failed shouldNotBe ApplicationEvent.StartFailed(beacon, StartFailure.AlreadyStarted)
            failed shouldNotBe ApplicationEvent.StartFailed(atlas, StartFailure.ShuttingDown)
            failed.equals(PLUGIN) shouldBe false
            failed.toString() shouldBe "StartFailed(application=$atlas, failure=AlreadyStarted)"
            val stopping = ApplicationEvent.Stopping(atlas)
            stopping shouldBe ApplicationEvent.Stopping(atlas)
            stopping.hashCode() shouldBe ApplicationEvent.Stopping(atlas).hashCode()
            stopping shouldNotBe ApplicationEvent.Stopping(beacon)
            stopping.equals(PLUGIN) shouldBe false
            stopping.toString() shouldBe "Stopping(application=$atlas)"
        }

        test("name the failure of a plugin by its application, its plugin and its cause") {
            val cause = IllegalStateException(PLUGIN)
            val failed = ApplicationEvent.PluginFailed(atlas, PLUGIN, cause)
            failed shouldBe ApplicationEvent.PluginFailed(atlas, PLUGIN, cause)
            failed.hashCode() shouldBe ApplicationEvent.PluginFailed(atlas, PLUGIN, cause).hashCode()
            failed shouldNotBe ApplicationEvent.PluginFailed(beacon, PLUGIN, cause)
            failed shouldNotBe ApplicationEvent.PluginFailed(atlas, OTHER, cause)
            failed shouldNotBe ApplicationEvent.PluginFailed(atlas, PLUGIN, IllegalStateException(OTHER))
            failed.equals(PLUGIN) shouldBe false
            failed.toString() shouldBe "PluginFailed(application=$atlas, plugin=plugin, cause=IllegalStateException)"
        }
    }

    context("the failures of a start") {
        test("are equal by their plugin and their cause") {
            val cause = IllegalStateException(PLUGIN)
            val failed = StartFailure.PluginFailed(PLUGIN, cause)
            failed shouldBe StartFailure.PluginFailed(PLUGIN, cause)
            failed.hashCode() shouldBe StartFailure.PluginFailed(PLUGIN, cause).hashCode()
            failed shouldNotBe StartFailure.PluginFailed(OTHER, cause)
            failed shouldNotBe StartFailure.PluginFailed(PLUGIN, IllegalStateException(OTHER))
            failed.equals(PLUGIN) shouldBe false
            val refused = StartFailure.ShutdownRefused(PLUGIN)
            refused shouldBe StartFailure.ShutdownRefused(PLUGIN)
            refused.hashCode() shouldBe StartFailure.ShutdownRefused(PLUGIN).hashCode()
            refused shouldNotBe StartFailure.ShutdownRefused(OTHER)
            refused.equals(PLUGIN) shouldBe false
            refused.toString() shouldBe "ShutdownRefused(plugin=plugin)"
            StartFailure.AlreadyStarted.toString() shouldBe "AlreadyStarted"
            StartFailure.ShuttingDown.toString() shouldBe "ShuttingDown"
        }

        test("name a timeout by its plugin, its phase and its duration") {
            val timedOut = StartFailure.TimedOut(PLUGIN, StartPhase.Start, 1.seconds)
            timedOut shouldBe StartFailure.TimedOut(PLUGIN, StartPhase.Start, 1.seconds)
            timedOut.hashCode() shouldBe StartFailure.TimedOut(PLUGIN, StartPhase.Start, 1.seconds).hashCode()
            timedOut shouldNotBe StartFailure.TimedOut(OTHER, StartPhase.Start, 1.seconds)
            timedOut shouldNotBe StartFailure.TimedOut(PLUGIN, StartPhase.Started, 1.seconds)
            timedOut shouldNotBe StartFailure.TimedOut(PLUGIN, StartPhase.Start, 2.seconds)
            timedOut.equals(PLUGIN) shouldBe false
        }

        test("name a cause without a class name in general terms") {
            val anonymous = object : RuntimeException() {}
            val failed = StartFailure.PluginFailed(PLUGIN, anonymous)
            failed.toString() shouldBe "PluginFailed(plugin=plugin, cause=Throwable)"
        }
    }

    context("the timeouts") {
        test("are equal by their durations") {
            val timeouts = Timeouts(start = 1.seconds, started = 2.seconds)
            timeouts shouldBe Timeouts(start = 1.seconds, started = 2.seconds)
            timeouts.hashCode() shouldBe Timeouts(start = 1.seconds, started = 2.seconds).hashCode()
            timeouts shouldNotBe Timeouts(start = 2.seconds, started = 2.seconds)
            timeouts shouldNotBe Timeouts(start = 1.seconds, started = 1.seconds)
            timeouts.equals(PLUGIN) shouldBe false
            timeouts.toString() shouldBe "Timeouts(start=1s, started=2s)"
        }
    }

    context("the telemetry") {
        test("is handed to the application as described") {
            withScope { scope ->
                val clock = TestClock(Instant.fromEpochSeconds(0))
                val time = TestTimeSource()
                val registry = meterRegistry()
                val described = testApplication(scope) {
                    telemetry {
                        meters = registry
                        tracer = Tracer.None
                        this.clock = clock
                        timeSource = time
                    }
                }
                described.meters shouldBeSameInstanceAs registry
                described.stop()
            }
        }

        test("hands its randomness to every plugin") {
            withScope { scope ->
                val fixed = Entropy { 0L }
                val random = createPlugin(name = "random") { start { entropy } }
                val described = testApplication(scope) {
                    telemetry { entropy = fixed }
                    install(random)
                }
                described.start()
                described.plugin(random) shouldBeSameInstanceAs fixed
                described.stop()
                TelemetryBuilder().entropy shouldBeSameInstanceAs SecureEntropy
            }
        }

        test("shows only whether a bus, a registry and a failure handler were handed in") {
            val builder = TelemetryBuilder()
            builder.events shouldBe null
            builder.meters shouldBe null
            builder.failures shouldBe null
            builder.logger shouldBeSameInstanceAs Logger.None
            builder.build().toString() shouldBe "Telemetry(events=false, meters=false, failures=false)"
            val registered = TelemetryBuilder()
            registered.meters = meterRegistry()
            registered.build().toString() shouldBe "Telemetry(events=false, meters=true, failures=false)"
        }
    }

    context("a configuration that is not valid") {
        test("has no identity and no plugins") {
            val builder = ApplicationBuilder(UuidV7.random())
            builder.shutdown shouldBe null
            builder.validate().isValid shouldBe false
            val configuration = ApplicationConfiguration(
                identity = null,
                isIdentityDeclared = false,
                telemetry = TelemetryBuilder().build(),
                timeouts = TimeoutsBuilder().build(),
                shutdown = null,
                installations = emptyList(),
            )
            configuration.pluginNames shouldBe emptyList()
            configuration.toString() shouldBe "ApplicationConfiguration(identity=missing, plugins=[])"
            shouldThrow<IllegalStateException> { configuration.applicationIdentity }
        }
    }

    context("the contributions") {
        test("are empty for a key nobody contributes to") {
            withScope { scope ->
                val described = testApplication(scope) { install(Lonely) }
                described.start()
                described.plugin(Lonely) shouldBe emptyList()
                described.stop()
            }
        }

        test("show their key, and a dependency the plugin it reaches") {
            nobody.toString() shouldBe "ContributionKey(nobody)"
            Unconfigured.toString() shouldBe "Unconfigured"
            UnconfiguredBuilder().build() shouldBeSameInstanceAs Unconfigured
            val board = ContributionBoard()
            board.view(nobody).toString() shouldBe "Contributions(nobody)"
            shouldThrow<IllegalStateException> { board.view(nobody).all() }
            Slot<String>(PLUGIN).toString() shouldBe "Dependency(plugin)"
            shouldThrow<IllegalStateException> { Slot<String>(PLUGIN).get() }
        }

        test("hand out only values of the type of their key") {
            val numbers = contributionKey<Int>("numbers")
            val board = ContributionBoard()
            board.add(numbers, 1) shouldBe true
            board.seal()
            board.view(numbers).all() shouldBe listOf(1)
            shouldThrow<IllegalStateException> { board.add(numbers, 2) }
        }
    }
})
