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

import com.davils.kaddon.core.HostState
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.testing.RecordingFailureSink
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ApplicationFailureTest : FunSpec({
    context("the failure handler of an application") {
        test("writes a report and keeps the application running for a failure that is not fatal") {
            withScope { scope ->
                val sink = RecordingFailureSink()
                val application = studio(scope) { failure { sinks { sink("crashes", sink) } } }
                val _ = application.start()
                val _ = application.failures.report(IllegalStateException("broken"), FailureOrigin.Job("import"))
                sink.reports.size shouldBe 1
                application.host.state.value shouldBe HostState.Running
                val _ = application.stop()
            }
        }

        test("writes the report of a fatal failure and then shuts the application down") {
            withScope { scope ->
                val sink = RecordingFailureSink()
                val application = studio(scope) {
                    failure {
                        classify { fatal<IllegalStateException>() }
                        sinks { sink("crashes", sink) }
                    }
                }
                val _ = application.start()
                application.failures.submit(IllegalStateException("broken"), FailureOrigin.Job("import"))
                val report = application.shutdown.awaitTermination()
                report.reason.shouldBeInstanceOf<ShutdownReason.FatalError>()
                sink.reports.size shouldBe 1
                application.host.state.value shouldBe HostState.Stopped
            }
        }
    }
})
