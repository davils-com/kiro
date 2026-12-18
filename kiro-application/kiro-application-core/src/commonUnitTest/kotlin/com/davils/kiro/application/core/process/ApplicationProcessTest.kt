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

package com.davils.kiro.application.core.process

import com.davils.kiro.application.core.ViolationCodes
import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.RecordingProcess
import com.davils.kiro.application.core.fixture.awaitChildrenOf
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.ownJob
import com.davils.kiro.application.core.fixture.problemsOf
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.ShutdownReason
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val RELEASE: String = "release"

private const val SECRET: String = "s3cr3t"

private fun RecordingLogging.processField(): String {
    val assembled = logger.records.single { record -> record.message == "The application was assembled" }
    return "${assembled.fields["process"]}"
}

class ApplicationProcessTest : FunSpec({
    context("the tie of an application to its process") {
        test("is made after the shutdown and before the failure handler, and given back once the shutdown ended") {
            withScope { scope ->
                val process = RecordingProcess()
                val application = studio(scope) {
                    failure { process.record("failure") }
                    process(process)
                    shutdown {
                        process.record("shutdown")
                        flush { task("last") { action { process.record("last") } } }
                    }
                }
                application.process shouldBeSameInstanceAs process
                process.context?.shutdown shouldBeSameInstanceAs application.shutdown
                process.failures shouldBeSameInstanceAs application.failures
                process.steps shouldBe listOf("shutdown", "bind", "failure", "end-on-fatal", "report")
                val _ = application.stop()
                val own = application.host.scope.ownJob
                own.join()
                process.steps.takeLast(2) shouldBe listOf("last", RELEASE)
            }
        }

        test("is given back when the description is refused") {
            withScope { scope ->
                val process = RecordingProcess()
                val _ = problemsOf(scope) { process(process) }
                process.steps.last() shouldBe RELEASE
            }
        }

        test("is given back when a block throws") {
            withScope { scope ->
                val process = RecordingProcess()
                shouldThrow<IllegalStateException> {
                    studio(scope) {
                        process(process)
                        kaddon { error("broken") }
                    }
                }
                process.steps.last() shouldBe RELEASE
                awaitChildrenOf(scope)
            }
        }

        test("cannot hold up the end of the application when it fails to give the process back") {
            withScope { scope ->
                val logging = RecordingLogging()
                val application = studio(scope) {
                    logging(logging)
                    process(RecordingProcess(releaseFailure = IllegalStateException(SECRET)))
                }
                val _ = application.stop()
                val own = application.host.scope.ownJob
                own.join()
                val failed = logging.logger.records.single { record ->
                    record.message == "The process could not be released"
                }
                "${failed.fields["cause"]}" shouldBe "\"IllegalStateException\""
                logging.logger.records.none { record -> "$record".contains(SECRET) } shouldBe true
            }
        }

        test("refuses a value that the application decides, together with the problems of other blocks") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    process(RecordingProcess(reserved = "fatalErrors"))
                    failure { degradedAt = 0 }
                }
                problems shouldContainExactly mapOf(
                    "process.fatalErrors" to ViolationCodes.RESERVED.value,
                    "failure.degradedAt" to "knot.failure.invalid-limit",
                )
            }
        }

        test("is made once") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    process(RecordingProcess())
                    process(RecordingProcess())
                }
                problems shouldContainExactly mapOf("process" to ViolationCode.DUPLICATE.value)
            }
        }

        test("leaves the shutdown of a fatal failure in place when it declares nothing beyond it") {
            withScope { scope ->
                val application = studio(scope) {
                    process(RecordingProcess())
                    failure { classify { fatal<IllegalStateException>() } }
                }
                application.failures.submit(IllegalStateException("broken"), FailureOrigin.Job("import"))
                val report = application.shutdown.awaitTermination()
                report.reason.shouldBeInstanceOf<ShutdownReason.FatalError>()
            }
        }

        test("is shown in the log, so that a missing one is noticed") {
            withScope { scope ->
                val tied = RecordingLogging()
                val bound = studio(scope) {
                    logging(tied)
                    process(RecordingProcess())
                }
                tied.processField() shouldBe "true"
                val _ = bound.stop()
                val loose = RecordingLogging()
                val unbound = studio(scope) { logging(loose) }
                loose.processField() shouldBe "false"
                unbound.process shouldBe null
                val _ = unbound.stop()
            }
        }
    }

    context("what the application offers the tie") {
        test("shows the shutdown") {
            withScope { scope ->
                val process = RecordingProcess()
                val application = studio(scope) { process(process) }
                val context = checkNotNull(process.context)
                context.toString() shouldStartWith "ProcessContext(Shutdown("
                val _ = application.stop()
            }
        }
    }
})
