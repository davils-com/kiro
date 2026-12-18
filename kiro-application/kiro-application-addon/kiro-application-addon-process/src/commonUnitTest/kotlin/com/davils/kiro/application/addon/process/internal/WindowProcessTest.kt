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

package com.davils.kiro.application.addon.process.internal

import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.fixture.named
import com.davils.kiro.application.addon.process.fixture.originOf
import com.davils.kiro.application.addon.process.fixture.withScope
import com.davils.kiro.application.core.kiro
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.testing.RecordingFailureSink
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.job

class WindowProcessTest : FunSpec({
    context("an application in the browser") {
        test("reports the errors of the window and stops listening once it ended") {
            withScope { scope ->
                val errors = FakeErrors()
                val sink = RecordingFailureSink()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { bindTo(WindowProvider(errors)) } }
                    failure { sinks { sink("crashes", sink) } }
                }
                errors.raise?.invoke("error", IllegalStateException("broken"))
                application.failures.drain()
                val origin = sink.originOf()
                origin.toString() shouldBe "browser \"error\""
                val _ = application.stop()
                val own = application.host.scope.coroutineContext.job
                own.join()
                errors.raise shouldBe null
            }
        }

        test("shuts down on an error that is fatal") {
            withScope { scope ->
                val errors = FakeErrors()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { bindTo(WindowProvider(errors)) } }
                    failure { classify { fatal<IllegalStateException>() } }
                }
                errors.raise?.invoke("unhandledrejection", IllegalStateException("broken"))
                val report = application.shutdown.awaitTermination()
                report.reason.shouldBeInstanceOf<ShutdownReason.FatalError>()
            }
        }
    }
})
