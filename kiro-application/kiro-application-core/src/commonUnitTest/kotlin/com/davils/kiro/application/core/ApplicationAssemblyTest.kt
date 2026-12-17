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

import com.davils.kiro.application.core.fixture.Greeting
import com.davils.kiro.application.core.fixture.GreetingBuilder
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.ContributionKey
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kiro.application.core.plugin.contributionKey
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val BASE: String = "base"
private const val NEEDY: String = "needy"
private const val GREETER: String = "greeter"
private const val CYCLE_A: String = "cycle-a"
private const val CYCLE_B: String = "cycle-b"

private val words: ContributionKey<String> = contributionKey("words")

private val Base = createPlugin<String>(name = BASE) { start { BASE } }

private val Needy = createPlugin<String>(name = NEEDY) {
    val base = requires(Base)
    start { NEEDY + base.get() }
}

private val Greeter = createPlugin(name = GREETER, configuration = ::GreetingBuilder) { start { configuration.text } }

private val CycleA: Plugin<*, *, String> = createPlugin<String>(name = CYCLE_A) {
    requires(CycleB)
    start { CYCLE_A }
}

private val CycleB: Plugin<*, *, String> = createPlugin<String>(name = CYCLE_B) {
    requires(CycleA)
    start { CYCLE_B }
}

private val Selfish: Plugin<*, *, String> = createPlugin<String>(name = "selfish") {
    requires(Selfish)
    start { "selfish" }
}

private val Startless = createPlugin<String>(name = "startless") { }

private val Twice = createPlugin<String>(name = "twice") {
    start { "first" }
    start { "second" }
}

private val Throwing = createPlugin<String>(name = "throwing") { error("broken setup") }

private val Eager = createPlugin<String>(name = "eager") {
    val base = requires(Base)
    base.get()
    start { "eager" }
}

private val Impatient = createPlugin<String>(name = "impatient") {
    collect(words).all()
    start { "impatient" }
}

private val Flooding = createPlugin<String>(name = "flooding") {
    repeat(Limits.MAX_CONTRIBUTIONS_PER_KEY + 2) { index -> contribute(words, "word $index") }
    start { "flooding" }
}

private fun numbered(index: Int) = createPlugin<Int>(name = "plugin-$index") { start { index } }

private fun refusalsOf(configure: ApplicationBuilder.() -> Unit): List<Pair<String, ViolationCode>> {
    val builder = ApplicationBuilder(UuidV7.random())
    builder.configure()
    return builder.validate().errors.map { violation -> violation.path.toString() to violation.code }
}

private fun timeoutRefusalsOf(start: Duration, started: Duration): List<Pair<String, ViolationCode>> = refusalsOf {
    named()
    timeouts {
        this.start = start
        this.started = started
    }
}

class ApplicationAssemblyTest : FunSpec({
    context("the identity") {
        test("is required") {
            refusalsOf { install(Base) } shouldBe listOf("identity" to ViolationCodes.MISSING_IDENTITY)
        }

        test("reports its own problems instead of a missing identity") {
            val refusals = refusalsOf {
                identity {
                    name = "Bad"
                    version = "1.0.0"
                }
            }
            refusals shouldBe listOf("identity.name" to ViolationCodes.INVALID_NAME)
        }
    }

    context("the timeouts") {
        test("are thirty seconds by default") {
            val timeouts = TimeoutsBuilder().build()
            timeouts.start shouldBe TimeoutsBuilder.DEFAULT_START
            timeouts.started shouldBe TimeoutsBuilder.DEFAULT_STARTED
        }

        test("refuse a timeout that is not positive or longer than the longest") {
            val longest = Limits.MAX_TIMEOUT
            timeoutRefusalsOf(start = longest, started = 1.milliseconds) shouldBe emptyList()
            timeoutRefusalsOf(start = Duration.ZERO, started = longest + 1.milliseconds) shouldBe listOf(
                "timeouts.start" to ViolationCodes.INVALID_TIMEOUT,
                "timeouts.started" to ViolationCodes.INVALID_TIMEOUT,
            )
            timeoutRefusalsOf(start = (-1).milliseconds, started = Duration.INFINITE) shouldBe listOf(
                "timeouts.start" to ViolationCodes.INVALID_TIMEOUT,
                "timeouts.started" to ViolationCodes.INVALID_TIMEOUT,
            )
        }
    }

    context("the plugins") {
        test("start after the plugins they require, whatever the order of installation") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(Needy)
                    install(Base)
                }
                described.plugins shouldBe listOf(BASE, NEEDY)
            }
        }

        test("report a configuration that is invalid under the name of the plugin and leave the plugin out") {
            val refusals = refusalsOf {
                named()
                install(Greeter) { text = " " }
            }
            refusals shouldBe listOf("plugins[\"greeter\"].text" to Greeting.BLANK)
        }

        test("report a plugin that is installed twice") {
            val refusals = refusalsOf {
                named()
                install(Base)
                install(Base)
            }
            refusals shouldBe listOf("plugins[\"base\"]" to ViolationCodes.DUPLICATE_PLUGIN)
        }

        test("report a required plugin that is not installed") {
            val refusals = refusalsOf {
                named()
                install(Needy)
            }
            refusals shouldBe listOf("plugins[\"needy\"]" to ViolationCodes.MISSING_PLUGIN)
        }

        test("report every plugin of a cycle") {
            val refusals = refusalsOf {
                named()
                install(CycleA)
                install(CycleB)
                install(Selfish)
            }
            refusals shouldContainExactlyInAnyOrder listOf(
                "plugins[\"cycle-a\"]" to ViolationCodes.PLUGIN_CYCLE,
                "plugins[\"cycle-b\"]" to ViolationCodes.PLUGIN_CYCLE,
                "plugins[\"selfish\"]" to ViolationCodes.PLUGIN_CYCLE,
            )
        }

        test("report a setup without a start, with two starts and one that fails") {
            val refusals = refusalsOf {
                named()
                install(Startless)
                install(Twice)
                install(Throwing)
            }
            refusals shouldContainExactlyInAnyOrder listOf(
                "plugins[\"startless\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"twice\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"throwing\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"throwing\"]" to ViolationCodes.INVALID_SETUP,
            )
        }

        test("refuse to reach a dependency or the contributions while the setup runs") {
            val refusals = refusalsOf {
                named()
                install(Base)
                install(Eager)
                install(Impatient)
            }
            refusals shouldContainExactlyInAnyOrder listOf(
                "plugins[\"eager\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"eager\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"impatient\"]" to ViolationCodes.INVALID_SETUP,
                "plugins[\"impatient\"]" to ViolationCodes.INVALID_SETUP,
            )
        }

        test("report a key that holds more contributions than the limit once") {
            val refusals = refusalsOf {
                named()
                install(Flooding)
            }
            refusals shouldBe listOf("plugins[\"flooding\"]" to ViolationCodes.TOO_MANY_CONTRIBUTIONS)
        }

        test("are refused beyond the limit before any setup runs") {
            val refusals = refusalsOf {
                named()
                repeat(Limits.MAX_PLUGINS + 1) { index -> install(numbered(index)) }
            }
            refusals shouldBe listOf("plugins" to ViolationCodes.TOO_MANY_PLUGINS)
        }

        test("are accepted up to the limit") {
            val refusals = refusalsOf {
                named()
                repeat(Limits.MAX_PLUGINS) { index -> install(numbered(index)) }
            }
            refusals shouldBe emptyList()
        }

        test("need a valid name") {
            shouldThrow<IllegalArgumentException> { createPlugin<String>(name = "Bad Name") { start { "" } } }
            val longest = "a".repeat(Limits.MAX_PLUGIN_NAME_LENGTH)
            createPlugin<String>(name = longest) { start { "" } }.name shouldBe longest
            shouldThrow<IllegalArgumentException> { createPlugin<String>(name = longest + "a") { start { "" } } }
        }
    }

    context("a description") {
        test("throws every problem at once") {
            withScope { scope ->
                val refusal = shouldThrow<ValidationException> { kiro(scope = scope) { install(Needy) } }
                refusal.report.errors.map { violation -> violation.code } shouldContainExactlyInAnyOrder listOf(
                    ViolationCodes.MISSING_IDENTITY,
                )
            }
        }

        test("shows its identity and its plugins") {
            val builder = ApplicationBuilder(UuidV7.random())
            builder.named()
            builder.install(Base)
            val configuration = builder.build()
            configuration.pluginNames shouldBe listOf(BASE)
            val identity = configuration.applicationIdentity
            configuration.toString() shouldBe "ApplicationConfiguration(identity=$identity, plugins=[base])"
            configuration.timeouts shouldBe TimeoutsBuilder().build()
            Base.toString() shouldBe "Plugin(base)"
        }

        test("is sealed once it was built") {
            val builder = ApplicationBuilder(UuidV7.random())
            builder.named()
            val _ = builder.build()
            shouldThrow<IllegalStateException> { builder.install(Base) }
            shouldThrow<IllegalStateException> { builder.shutdown = null }
        }
    }
})
