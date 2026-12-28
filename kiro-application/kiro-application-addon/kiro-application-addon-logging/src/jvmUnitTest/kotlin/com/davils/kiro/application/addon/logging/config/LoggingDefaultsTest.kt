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
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.find
import com.davils.katalog.files.readText
import com.davils.katalog.files.write
import com.davils.kheck.konfig.settings.FileSinkSettings
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.logging.config.fixture.Studio
import com.davils.kiro.application.addon.logging.config.fixture.scoped
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.debug
import com.davils.kore.kheck.info
import com.davils.kore.kheck.warn
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.single
import kotlin.uuid.Uuid

private const val QUIET: String = "a quiet record"

private const val LOUD: String = "a loud record"

private const val BROKEN: String = "level: [\n"

private const val LOG: String = "studio.log"

private val DEFAULTS: LoggingSettings = LoggingSettings(
    level = LogLevel.Info,
    sinks = mapOf("file" to FileSinkSettings(path = "logs://$LOG")),
)

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private suspend fun DiskDirectory.enforcing(text: String): DiskDirectory {
    val policy = directory("policy")
    policy.create { ownerOnly() }
    policy.file("logging.yaml").write(text)
    return this
}

private suspend fun DiskDirectory.log(): String {
    val file = find("**/$LOG").single()
    return file.readText()
}

private fun ConfigBuilder.defaulted(onInvalid: OnInvalidText = OnInvalidText.Refuse) {
    logging(defaults = DEFAULTS, onInvalid = onInvalid)
}

class LoggingDefaultsTest : FunSpec({
    context("the defaults of the application") {
        test("apply without a text") {
            scoped { scope ->
                val root = folder()
                val application = Studio(root).application(scope) { defaulted() }
                application.start().failureOrNull() shouldBe null
                application.logger.info { LOUD }
                application.stop().isClean shouldBe true
                root.log() shouldContain LOUD
            }
        }

        test("keep what a text leaves out, down to a single value of a sink") {
            scoped { scope ->
                val root = folder()
                val studio = Studio(root)
                studio.write(scope, "sinks: {file: {level: warn}}")
                val application = studio.application(scope) { defaulted() }
                application.start().failureOrNull() shouldBe null
                application.logger.info { QUIET }
                application.logger.warn { LOUD }
                application.stop().isClean shouldBe true
                val log = root.log()
                log shouldContain LOUD
                log shouldNotContain QUIET
            }
        }
    }

    context("a text that is not valid") {
        test("leaves the defaults and degrades the health where the application allows it") {
            scoped { scope ->
                val root = folder()
                val studio = Studio(root)
                studio.write(scope, BROKEN)
                val application = studio.application(scope) { defaulted(OnInvalidText.Defaults) }
                application.start().failureOrNull() shouldBe null
                application.logger.info { LOUD }
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
                root.log() shouldContain LOUD
                studio.text().readText() shouldBe BROKEN
            }
        }

        test("never lifts the policy of an administrator") {
            scoped { scope ->
                val root = folder()
                val shared = folder().enforcing("level: debug")
                val studio = Studio(root)
                studio.write(scope, BROKEN)
                val application = studio.application(scope, shared = shared) { defaulted(OnInvalidText.Defaults) }
                application.start().failureOrNull() shouldBe null
                application.logger.debug { QUIET }
                val _ = application.stop()
                root.log() shouldContain QUIET
            }
        }

        test("refuses the start when it is the policy, whatever the application allows") {
            scoped { scope ->
                val shared = folder().enforcing(BROKEN)
                val application = Studio(folder()).application(scope, shared = shared) {
                    defaulted(OnInvalidText.Defaults)
                }
                val failure = application.start().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val _ = application.stop()
            }
        }
    }
})
