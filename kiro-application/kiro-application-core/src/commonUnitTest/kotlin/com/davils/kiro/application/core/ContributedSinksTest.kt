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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.core

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.failure.ApplicationFailureSinks
import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.TimedSink
import com.davils.kiro.application.core.fixture.loggingAddon
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.failure.sink.FailureSink
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val SLOW_ID: String = "com.acme.upload"

private val Limit: Duration = 5.seconds

private fun sinkAddon(id: String, sink: FailureSink): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = id) {
        extend(ApplicationFailureSinks, sink)
        start {}
    }

class ContributedSinksTest : FunSpec({
    test("a sink that hangs or is slow never holds up the others, and the log names its addon") {
        val cases = listOf(Duration.INFINITE, Limit + 1.seconds).flatMap { slow -> listOf(slow to false, slow to true) }
        cases.forEach { [duration, isFatal] ->
            runTest {
                val logging = RecordingLogging()
                val last = TimedSink(Limit - 1.seconds)
                val application = virtualStudio {
                    failure { if (isFatal) classify { fatal<IllegalStateException>() } }
                    kaddon {
                        install(loggingAddon(logging))
                        install(sinkAddon(SLOW_ID, TimedSink(duration)))
                        install(sinkAddon("com.acme.disk", last))
                    }
                }
                application.start().failureOrNull() shouldBe null
                val _ = application.failures.report(IllegalStateException("broken"), FailureOrigin.Job("import"))
                last.reports.size shouldBe 1
                testScheduler.currentTime shouldBe Limit.inWholeMilliseconds
                val _ = application.stop()
                application.failures.metrics().sinkFailures shouldBe 1L
                val named = logging.logger.records.filter { record -> "$record".contains(SLOW_ID) }
                named.any { record -> record.message == "The sink of an addon ran out of time" } shouldBe true
            }
        }
    }

    test("a sink that throws is logged with its addon and leaves the others their report") {
        runTest {
            val logging = RecordingLogging()
            val last = TimedSink()
            val application = virtualStudio {
                kaddon {
                    install(loggingAddon(logging))
                    install(sinkAddon(SLOW_ID, FailureSink { _ -> error("no room") }))
                    install(sinkAddon("com.acme.disk", last))
                }
            }
            application.start().failureOrNull() shouldBe null
            val _ = application.failures.report(IllegalStateException("broken"), FailureOrigin.Job("import"))
            last.reports.size shouldBe 1
            val _ = application.stop()
            application.failures.metrics().sinkFailures shouldBe 1L
            val named = logging.logger.records.filter { record -> "$record".contains(SLOW_ID) }
            named.any { record -> record.message == "The sink of an addon failed" } shouldBe true
        }
    }
})
