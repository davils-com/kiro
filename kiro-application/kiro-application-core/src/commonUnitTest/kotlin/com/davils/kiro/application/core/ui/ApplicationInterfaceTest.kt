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

package com.davils.kiro.application.core.ui

import com.davils.kaddon.core.HostState
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.core.fixture.INTERFACE_ID
import com.davils.kiro.application.core.fixture.RecordingInterface
import com.davils.kiro.application.core.fixture.awaitChildrenOf
import com.davils.kiro.application.core.fixture.interfaceAddon
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.problemsOf
import com.davils.kiro.application.core.fixture.refusal
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.testing.RecordingFailureSink
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

class ApplicationInterfaceTest : FunSpec({
    context("the interface an addon brings") {
        test("is handed the application before it started and decides how it runs") {
            withScope { scope ->
                val shown = RecordingInterface()
                val application = studio(scope) { kaddon { install(interfaceAddon(shown)) } }
                shown.checked shouldBeSameInstanceAs application.host
                val running = scope.async { application.run() }
                val _ = application.host.state.first { state -> state == HostState.Running }
                val report = application.stop()
                running.await().getOrNull() shouldBeSameInstanceAs report
                shown.application shouldBeSameInstanceAs application
                shown.stateBefore shouldBe HostState.Created
            }
        }

        test("is left out by a start, which a shell of its own calls") {
            withScope { scope ->
                val shown = RecordingInterface()
                val application = studio(scope) { kaddon { install(interfaceAddon(shown)) } }
                val _ = application.start()
                val _ = application.stop()
                shown.application shouldBe null
            }
        }

        test("shuts the application down when it fails, reports the failure and throws it on") {
            withScope { scope ->
                val sink = RecordingFailureSink()
                val failure = IllegalStateException("broken")
                val application = studio(scope) {
                    failure { sinks { sink("crashes", sink) } }
                    kaddon { install(interfaceAddon(RecordingInterface(failure = failure))) }
                }
                val thrown = shouldThrow<IllegalStateException> { application.run() }
                thrown.message shouldBe "broken"
                application.host.state.value shouldBe HostState.Stopped
                val report = sink.reports.single()
                report.failure.origin shouldBe FailureOrigin.Component(kind = "application", name = "interface")
            }
        }

        test("is refused under its addon for what it finds when it checks the host") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    kaddon { install(interfaceAddon(RecordingInterface(checkFailure = refusal()))) }
                }
                problems.keys shouldBe setOf("addons[\"$INTERFACE_ID\"].sinks")
                awaitChildrenOf(scope)
            }
        }

        test("is refused next to another one and in a host without an application") {
            withScope { scope ->
                val problems = problemsOf(scope) {
                    named()
                    kaddon {
                        install(interfaceAddon(RecordingInterface()))
                        install(interfaceAddon(RecordingInterface(), id = "com.acme.other"))
                    }
                }
                problems.keys shouldBe setOf("addons[\"com.acme.other\"]")
                shouldThrow<ValidationException> { testHost(scope) { install(interfaceAddon(RecordingInterface())) } }
            }
        }
    }
})
