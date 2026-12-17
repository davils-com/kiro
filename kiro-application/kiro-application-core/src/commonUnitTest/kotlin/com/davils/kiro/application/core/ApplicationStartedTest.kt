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

import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

private const val FIRST: String = "first"
private const val SECOND: String = "second"
private const val STALLING: String = "stalling"

private fun recording(name: String, log: MutableStateFlow<List<String>>) = createPlugin<String>(name = name) {
    start {
        log.update { entries -> entries + "start $name" }
        name
    }
    started { log.update { entries -> entries + "started $name" } }
}

private val StallingStart = createPlugin<String>(name = STALLING) { start { awaitCancellation() } }

private val StallingStarted = createPlugin<String>(name = STALLING) {
    start { STALLING }
    started { awaitCancellation() }
}

class ApplicationStartedTest : FunSpec({
    context("the work after the start") {
        test("runs once every plugin started, in the order they started") {
            withScope { scope ->
                val log = MutableStateFlow(emptyList<String>())
                val described = testApplication(scope) {
                    install(recording(FIRST, log))
                    install(recording(SECOND, log))
                }
                described.start() shouldBe Outcome.Success(Unit)
                log.value shouldBe listOf("start first", "start second", "started first", "started second")
                described.stop()
            }
        }

        test("stops every plugin again when it fails") {
            withScope { scope ->
                val failing = createPlugin<String>(name = "late-failure") {
                    start { FIRST }
                    started { error("cannot listen") }
                }
                val described = testApplication(scope) { install(failing) }
                val outcome = described.start()
                val failure = outcome.failureOrNull().shouldBeInstanceOf<StartFailure.PluginFailed>()
                failure.plugin shouldBe "late-failure"
                described.state.value shouldBe ApplicationState.Failed
                described.plugin(failing) shouldBe null
                described.stop()
            }
        }
    }

    context("a timeout") {
        test("fails a start that takes too long and withdraws the plugins that started") {
            withScope { scope ->
                val log = MutableStateFlow(emptyList<String>())
                val first = recording(FIRST, log)
                val described = testApplication(scope) {
                    timeouts { start = 50.milliseconds }
                    install(first)
                    install(StallingStart)
                }
                val outcome = described.start()
                outcome shouldBe Outcome.Failure(StartFailure.TimedOut(STALLING, StartPhase.Start, 50.milliseconds))
                described.state.value shouldBe ApplicationState.Failed
                described.plugin(first) shouldBe null
                log.value shouldBe listOf("start first")
                described.stop()
            }
        }

        test("fails the work after the start that takes too long") {
            withScope { scope ->
                val described = testApplication(scope) {
                    timeouts { started = 50.milliseconds }
                    install(StallingStarted)
                }
                val outcome = described.start()
                val failure = outcome.failureOrNull().shouldBeInstanceOf<StartFailure.TimedOut>()
                failure.phase shouldBe StartPhase.Started
                failure.toString() shouldBe "TimedOut(plugin=stalling, phase=Started, timeout=50ms)"
                described.plugin(StallingStarted) shouldBe null
                described.stop()
            }
        }
    }
})
