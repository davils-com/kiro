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

import com.davils.kiro.application.core.fixture.APPLICATION_NAME
import com.davils.kiro.application.core.fixture.ThrowingLogger
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.kontext.testing.LoggedRecord
import com.davils.kontext.testing.RecordingLogger
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.LoggerName
import com.davils.kore.kheck.info
import com.davils.kore.kheck.record.LogValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val PLUGIN: String = "greeter"
private const val GREETED: String = "A greeting was sent"
private const val POLLS: Int = 200

private val applicationLogger: LoggerName = LoggerName.ROOT.child("kiro.application")

private val Greeter = createPlugin<Unit>(name = PLUGIN) { start { logger.info { GREETED } } }

private const val CRASHING: String = "crashing"

private fun crashing(launched: CompletableDeferred<Unit>) = createPlugin<String>(name = CRASHING) {
    start { CRASHING }
    started {
        scope.launch {
            launched.complete(Unit)
            error("lost the connection")
        }
    }
}

private fun RecordingLogger.ofApplication(): List<LoggedRecord> =
    records.filter { record -> record.logger == applicationLogger }

private suspend fun RecordingLogger.awaitMessage(message: String): LoggedRecord? {
    repeat(POLLS) {
        val found = ofApplication().firstOrNull { record -> record.message == message }
        if (found != null) return found
        delay(10.milliseconds)
    }
    return null
}

class ApplicationLoggingTest : FunSpec({
    context("an application with a logger") {
        test("logs its start and its stop with its name") {
            withScope { scope ->
                val logger = RecordingLogger()
                val described = testApplication(scope) {
                    telemetry { this.logger = logger }
                    install(Greeter)
                }
                described.start()
                described.stop()
                val records = logger.ofApplication()
                records.map { record -> record.message } shouldBe listOf(
                    "The application started",
                    "The application is stopping",
                    "The application stopped",
                )
                records.map { record -> record.level }.toSet() shouldBe setOf(LogLevel.Info)
                records.first().fields["application"] shouldBe LogValue.Text(APPLICATION_NAME)
                records.first().fields["plugins"] shouldBe LogValue.Integer(1L)
            }
        }

        test("hands every plugin a logger of its own") {
            withScope { scope ->
                val logger = RecordingLogger()
                val described = testApplication(scope) {
                    telemetry { this.logger = logger }
                    install(Greeter)
                }
                described.start()
                val greeted = logger.records.single { record -> record.message == GREETED }
                greeted.logger shouldBe LoggerName.ROOT.child("kiro.plugin").child(PLUGIN)
                described.stop()
            }
        }

        test("logs a failed start as an error") {
            withScope { scope ->
                val logger = RecordingLogger()
                val failing = createPlugin<String>(name = "failing") { start { error("cannot start") } }
                val described = testApplication(scope) {
                    telemetry { this.logger = logger }
                    install(failing)
                }
                described.start()
                val failed = logger.ofApplication().single()
                failed.level shouldBe LogLevel.Error
                failed.message shouldBe "The application failed to start"
                val shown = "PluginFailed(plugin=failing, cause=IllegalStateException)"
                failed.fields["failure"] shouldBe LogValue.Text(shown)
                described.stop()
            }
        }

        test("logs a failure of a plugin while the application runs as an error") {
            withScope { scope ->
                val logger = RecordingLogger()
                val launched = CompletableDeferred<Unit>()
                val described = testApplication(scope) {
                    telemetry { this.logger = logger }
                    install(crashing(launched))
                }
                described.start()
                launched.await()
                val failed = checkNotNull(logger.awaitMessage("A coroutine of a plugin failed"))
                failed.level shouldBe LogLevel.Error
                failed.fields["plugin"] shouldBe LogValue.Text(CRASHING)
                failed.fields["cause"] shouldBe LogValue.Text("IllegalStateException")
                described.stop()
            }
        }
    }

    context("a logger that fails") {
        test("never stops the application") {
            withScope { scope ->
                val described = testApplication(scope) {
                    telemetry { logger = ThrowingLogger() }
                    install(Greeter)
                }
                described.start() shouldBe Outcome.Success(Unit)
                described.stop()
                described.state.value shouldBe ApplicationState.Stopped
            }
        }
    }
})
