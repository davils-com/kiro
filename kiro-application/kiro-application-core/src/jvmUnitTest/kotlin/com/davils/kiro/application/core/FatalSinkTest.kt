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

import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.failure.ApplicationFailureSinks
import com.davils.kiro.application.core.fixture.Tied
import com.davils.kiro.application.core.fixture.TimedSink
import com.davils.kiro.application.core.fixture.studio
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.failure.sink.FailureSink
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.atomic.AtomicInteger

private const val LIMIT: Int = 20

private val Origin: FailureOrigin = FailureOrigin.Job("import")

private fun exhausted(calls: AtomicInteger): FailureSink = FailureSink {
    if (calls.incrementAndGet() <= LIMIT) throw StackOverflowError("the report is too deep")
}

class FatalSinkTest : FunSpec({
    test("a sink that runs out of stack is asked once per failure and never becomes a failure of its own") {
        listOf(true, false).forEach { isContributed ->
            Tied(Origin).use { tied ->
                val calls = AtomicInteger()
                val other = TimedSink()
                val application = studio(tied.scope) {
                    failure {
                        classify { fatal<IllegalStateException>() }
                        if (!isContributed) sinks { sink("exhausted", exhausted(calls)) }
                    }
                    kaddon {
                        val sink = exhausted(calls)
                        install(
                            createAddon<Unit>(id = "com.acme.exhausted") {
                                if (isContributed) extend(ApplicationFailureSinks, sink)
                                start {}
                            },
                        )
                        install(
                            createAddon<Unit>(id = "com.acme.disk") {
                                extend(ApplicationFailureSinks, other)
                                start {}
                            },
                        )
                    }
                }
                tied.tie(application)
                application.start().failureOrNull() shouldBe null
                application.failures.submit(IllegalStateException("broken"), Origin)
                val report = application.shutdown.awaitTermination()
                report.exitCode shouldBe ExitCode.SOFTWARE
                calls.get() shouldBe 1
                if (isContributed) {
                    other.reports.size shouldBe 1
                    application.failures.metrics().sinkFailures shouldBe 1L
                }
            }
        }
    }
})
