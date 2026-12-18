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

import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.problemsOf
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.log.FailureLogging
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.violation.ViolationCode
import com.davils.kore.kheck.info
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class ApplicationLoggingTest : FunSpec({
    context("the logging of an application") {
        test("carries the records of the application, its host, its shutdown and its failure handler") {
            withScope { scope ->
                val logging = RecordingLogging()
                val application = studio(scope) { logging(logging) }
                application.logger shouldBeSameInstanceAs logging.logger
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
                val application = studio(scope) { logging(logging) }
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
                    logging(logging)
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
                written shouldContainAll listOf("The host stopped", "The metrics were flushed")
                logging.budgets.value.single() shouldBeLessThanOrEqualTo 3.seconds
            }
        }

        test("shows as much of a failure as the logging says") {
            withScope { scope ->
                val application = studio(scope) { logging(RecordingLogging(failures = FailureLogging.Full)) }
                application.failures.configuration.logging.failures shouldBe FailureLogging.Full
                application.shutdown.configuration.logging.failures shouldBe FailureLogging.Full
                val _ = application.stop()
            }
        }

        test("closes when the description is refused") {
            withScope { scope ->
                val logging = RecordingLogging()
                val _ = problemsOf(scope) { logging(logging) }
                logging.messagesAtClose.filterNotNull().first()
                logging.budgets.value shouldBe listOf(3.seconds)
            }
        }

        test("is refused when it is enabled twice or may close for no time at all") {
            withScope { scope ->
                val twice = problemsOf(scope) {
                    named()
                    logging(RecordingLogging())
                    logging(RecordingLogging())
                }
                twice shouldBe mapOf("logging" to ViolationCode.DUPLICATE.value)
                val endless = problemsOf(scope) {
                    named()
                    logging(RecordingLogging(closeTimeout = Duration.INFINITE))
                }
                endless.keys.all { path -> path.startsWith("logging") } shouldBe true
            }
        }
    }
})
