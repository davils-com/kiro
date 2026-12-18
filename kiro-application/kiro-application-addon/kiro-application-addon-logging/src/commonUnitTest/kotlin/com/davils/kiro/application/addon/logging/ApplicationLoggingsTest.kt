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

package com.davils.kiro.application.addon.logging

import com.davils.kheck.core.sink.custom.sink
import com.davils.kheck.testing.CapturingSink
import com.davils.kheck.testing.SinkCall
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.kiro.application.core.kiro
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.log.FailureLogging
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.version.SemanticVersion
import com.davils.kore.kheck.LogLevel
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll

private const val MEMORY: String = "memory"

private const val SECRET: String = "customer-4711"

private fun logged(scope: CoroutineScope, configure: ApplicationBuilder.() -> Unit): Application = kiro(scope) {
    identity {
        name = "studio"
        version = SemanticVersion(major = 1, minor = 0, patch = 0)
    }
    configure()
}

private suspend fun withScope(block: suspend (CoroutineScope) -> Unit) {
    val scope = CoroutineScope(SupervisorJob())
    try {
        block(scope)
    } finally {
        scope.cancel()
    }
}

class ApplicationLoggingsTest : FunSpec({
    context("the logging of an application with kheck") {
        test("writes every record up to the stop of the host and then closes its sinks") {
            withScope { scope ->
                val sink = CapturingSink()
                val application = logged(scope) { logging { sink(MEMORY, sink) } }
                application.start().failureOrNull() shouldBe null
                application.stop().isClean shouldBe true
                sink.messages shouldContainAll listOf(
                    "The application was assembled",
                    "The host started",
                    "The host is stopping",
                    "The host stopped",
                )
                sink.history.last() shouldBe SinkCall.Close
            }
        }

        test("shows the type of a failure and never its message") {
            withScope { scope ->
                val sink = CapturingSink()
                val application = logged(scope) { logging { sink(MEMORY, sink) } }
                val _ = application.failures.report(IllegalStateException(SECRET), FailureOrigin.Job("import"))
                val _ = application.stop()
                val text = sink.texts.joinToString()
                text shouldContain "IllegalStateException"
                text shouldNotContain SECRET
            }
        }

        test("shows the whole failure when the application asks for it") {
            withScope { scope ->
                val sink = CapturingSink()
                val application = logged(scope) { logging(failures = FailureLogging.Full) { sink(MEMORY, sink) } }
                val _ = application.failures.report(IllegalStateException(SECRET), FailureOrigin.Job("import"))
                val _ = application.stop()
                sink.texts.joinToString() shouldContain SECRET
            }
        }

        test("keeps to the levels of the block") {
            withScope { scope ->
                val sink = CapturingSink()
                val application = logged(scope) {
                    logging {
                        level = LogLevel.Error
                        sink(MEMORY, sink)
                    }
                }
                application.logger.isEnabled(LogLevel.Info) shouldBe false
                application.logger.isEnabled(LogLevel.Error) shouldBe true
                val _ = application.stop()
                sink.messages shouldBe emptyList()
            }
        }

        test("reports its problems under the block and leaves nothing behind") {
            withScope { scope ->
                val refused = shouldThrow<ValidationException> {
                    logged(scope) { logging { logger("com.acme") { sinks("missing") } } }
                }
                refused.report.violations.all { found -> found.path.toString().startsWith("logging") } shouldBe true
                val children = scope.coroutineContext.job.children
                children.toList().joinAll()
            }
        }
    }
})
