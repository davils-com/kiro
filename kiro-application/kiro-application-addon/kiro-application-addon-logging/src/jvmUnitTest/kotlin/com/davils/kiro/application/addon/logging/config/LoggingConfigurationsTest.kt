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

package com.davils.kiro.application.addon.logging.config

import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.logging.config.fixture.MEMORY
import com.davils.kiro.application.addon.logging.config.fixture.Studio
import com.davils.kiro.application.addon.logging.config.fixture.scoped
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.version.SemanticVersion
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.debug
import com.davils.kore.kheck.info
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.seconds

private const val DETAIL: String = "a detail"

private const val TO_FILE: String = "{level: debug, sinks: {file: {type: file, path: 'logs://studio.log'}}}"

private const val TAKEN: String = "The logging took its settings over"

private const val REFUSED: String = "The logging refused its settings and keeps those before"

class LoggingConfigurationsTest : FunSpec({
    test("a text sets the level and a file, which gets every record up to the end of the host") {
        scoped { scope ->
            val root = tempdir()
            val studio = Studio(root)
            studio.write(scope, TO_FILE)
            val application = studio.application(scope)
            application.start().failureOrNull() shouldBe null
            application.logger.child("test").debug { DETAIL }
            application.stop().isClean shouldBe true
            studio.sink.messages shouldContain DETAIL
            val log = root.walk().single { file -> file.name == "studio.log" }
            val lines = log.readText()
            lines shouldContain DETAIL
            lines shouldContain "The host stopped"
        }
    }

    test("a change applies while the application runs, and one the logging refuses keeps the settings before") {
        scoped { scope ->
            val studio = Studio(tempdir())
            studio.write(scope, "level: info")
            val application = studio.application(scope)
            application.start().failureOrNull() shouldBe null
            val logger = application.logger.child("test")
            logger.isEnabled(LogLevel.Debug) shouldBe false
            studio.text.writeText("level: debug")
            eventually(20.seconds) { studio.sink.messages shouldContain TAKEN }
            logger.isEnabled(LogLevel.Debug) shouldBe true
            studio.text.writeText("{level: debug, sinks: {$MEMORY: {type: console}}}")
            eventually(20.seconds) { studio.sink.messages shouldContain REFUSED }
            application.host.health().status shouldBe HealthStatus.Degraded
            logger.info { "still here" }
            eventually(5.seconds) { studio.sink.messages shouldContain "still here" }
            val _ = application.stop()
        }
    }

    test("settings the logging refuses, and a text that is not valid, refuse the start") {
        scoped { scope ->
            val studio = Studio(tempdir())
            listOf("sinks: {$MEMORY: {type: console}}", "lvel: debug").forEach { content ->
                studio.write(scope, content)
                val application = studio.application(scope)
                val failure = application.start().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val _ = application.stop()
                studio.text.delete() shouldBe true
            }
        }
    }

    test("the intake belongs to the code, and the settings of the code apply again without the text") {
        scoped { scope ->
            val studio = Studio(tempdir())
            studio.write(scope, "{level: debug, intake: {capacity: 64}}")
            val application = studio.application(scope)
            application.start().failureOrNull() shouldBe null
            studio.sink.messages shouldContain "The section intake of the logging belongs to the code"
            application.logger.isEnabled(LogLevel.Debug) shouldBe true
            application.host.unload(Config.id).failureOrNull() shouldBe null
            eventually(5.seconds) { application.logger.isEnabled(LogLevel.Debug) shouldBe false }
            studio.sink.messages shouldNotContain REFUSED
            val _ = application.stop()
        }
    }

    test("the block is refused without the addon Logging and a second time") {
        scoped { scope ->
            shouldThrow<ValidationException> {
                kiro(scope) {
                    identity {
                        name = "studio"
                        version = SemanticVersion(major = 1, minor = 0, patch = 0)
                    }
                    kaddon {
                        install(FileSystem) { isStorageMounted = false }
                        install(Config) { logging() }
                    }
                }
            }
            shouldThrow<ValidationException> {
                Studio(tempdir()).application(scope) {
                    logging()
                    logging()
                }
            }
        }
    }
})
