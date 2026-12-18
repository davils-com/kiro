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

package com.davils.kiro.application.core.logging

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.core.fixture.LOGGING_ID
import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.RecordingProcess
import com.davils.kiro.application.core.fixture.awaitChildrenOf
import com.davils.kiro.application.core.fixture.loggingAddon
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.problemsOf
import com.davils.kiro.application.core.fixture.processAddon
import com.davils.kiro.application.core.fixture.refusal
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.log.FailureLogging
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.info
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val STOPPED: String = "The host stopped"

class ApplicationLoggingTest : FunSpec({
    context("the logging an addon brings") {
        test("carries every record, also those written before it opened") {
            withScope { scope ->
                val logging = RecordingLogging()
                val application = studio(scope) { kaddon { install(loggingAddon(logging)) } }
                logging.messages shouldContainAll listOf("A topic was declared", "The application was assembled")
                application.start().failureOrNull() shouldBe null
                val _ = application.failures.report(IllegalStateException("secret"), FailureOrigin.Job("import"))
                val _ = application.stop()
                val records = logging.logger.records
                val names = records.map { record -> record.logger.value }
                names shouldContainAll listOf("kiro.application", "kaddon.host", "events.topics", "shutdown", "failure")
                records.none { record -> "$record".contains("secret") } shouldBe true
            }
        }

        test("opens once with the meters and clocks of the application") {
            withScope { scope ->
                val logging = RecordingLogging()
                val application = studio(scope) { kaddon { install(loggingAddon(logging)) } }
                val context = logging.contexts.value.single()
                context.meters shouldBeSameInstanceAs application.host.meters
                context.timeSource shouldBeSameInstanceAs application.host.timeSource
                context.toString() shouldBe "LoggingContext"
                val _ = application.stop()
            }
        }

        test("closes after the host stopped and after every flushing task of the application") {
            withScope { scope ->
                val logging = RecordingLogging()
                val application = studio(scope) {
                    kaddon { install(loggingAddon(logging)) }
                    shutdown {
                        flush {
                            task("metrics") {
                                action {
                                    delay(50.milliseconds)
                                    logging.logger.info { "The metrics were flushed" }
                                }
                            }
                        }
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.stop().isClean shouldBe true
                val written = logging.messagesAtClose.value.shouldNotBeNull()
                written shouldContainAll listOf(STOPPED, "The metrics were flushed")
                logging.budgets.value.single() shouldBeLessThanOrEqualTo 3.seconds
            }
        }

        test("shows as much of a failure as the application says") {
            withScope { scope ->
                val application = studio(scope) { failureDetail = FailureLogging.Full }
                application.failures.configuration.logging.failures shouldBe FailureLogging.Full
                application.shutdown.configuration.logging.failures shouldBe FailureLogging.Full
                val _ = application.stop()
            }
        }

        test("closes again when another addon is refused after it opened") {
            withScope { scope ->
                val logging = RecordingLogging()
                val _ = problemsOf(scope) {
                    named()
                    kaddon {
                        install(loggingAddon(logging))
                        install(processAddon(RecordingProcess(bindFailure = refusal())))
                    }
                }
                awaitChildrenOf(scope)
                logging.budgets.value shouldBe listOf(3.seconds)
            }
        }
    }

    context("an addon that brings a logging") {
        test("is refused under its id for what it finds when it opens") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    kaddon { install(loggingAddon(RecordingLogging(openFailure = refusal()))) }
                }
                problems.keys shouldBe setOf("addons[\"$LOGGING_ID\"].sinks")
            }
        }

        test("is refused next to another one") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    kaddon {
                        install(loggingAddon(RecordingLogging()))
                        install(loggingAddon(RecordingLogging(), id = "com.acme.other"))
                    }
                }
                problems.keys shouldBe setOf("addons[\"com.acme.other\"]")
            }
        }

        test("is refused in a host without an application") {
            withScope { scope ->
                shouldThrow<ValidationException> { testHost(scope) { install(loggingAddon(RecordingLogging())) } }
            }
        }
    }

    context("a logging that changes while the host runs") {
        test("is closed when it is unloaded and opened when it is loaded") {
            withScope { scope ->
                val first = RecordingLogging()
                val application = studio(scope) { kaddon { install(loggingAddon(first)) } }
                application.start().failureOrNull() shouldBe null
                application.host.unload(AddonId(LOGGING_ID)).failureOrNull() shouldBe null
                eventually(5.seconds) { first.budgets.value.size shouldBe 1 }
                application.logger.isEnabled(LogLevel.Error) shouldBe false
                application.logger.info { "Nobody listens" }
                val second = RecordingLogging()
                application.host.load(loggingAddon(second)).failureOrNull() shouldBe null
                eventually(5.seconds) { second.contexts.value.size shouldBe 1 }
                application.logger.info { "Somebody listens" }
                application.stop().isClean shouldBe true
                first.messages shouldNotContain "Nobody listens"
                second.messages shouldContain "Somebody listens"
                second.messagesAtClose.value.shouldNotBeNull() shouldContain STOPPED
            }
        }

        test("moves to the new one when it is reloaded") {
            withScope { scope ->
                val first = RecordingLogging()
                val second = RecordingLogging()
                val application = studio(scope) { kaddon { install(loggingAddon(first)) } }
                application.start().failureOrNull() shouldBe null
                application.host.reload(loggingAddon(second)).failureOrNull() shouldBe null
                eventually(5.seconds) {
                    first.budgets.value.size shouldBe 1
                    second.contexts.value.size shouldBe 1
                }
                val _ = application.stop()
                second.messages shouldContain STOPPED
            }
        }

        test("leaves the application without a log when the new one cannot open") {
            withScope { scope ->
                val application = studio(scope)
                application.start().failureOrNull() shouldBe null
                val broken = RecordingLogging(openFailure = IllegalStateException("broken"))
                val _ = application.host.load(loggingAddon(broken))
                application.logger.isEnabled(LogLevel.Error) shouldBe false
                application.stop().isClean shouldBe true
            }
        }
    }
})
