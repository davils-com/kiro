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

package com.davils.kiro.application.addon.config.fault

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.konfig.store.ConfigResult
import com.davils.konfig.store.OnNewer
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private const val TEXT: String = "config://server.yaml"

private const val BROKEN: String = "port: many"

private const val PORT: Int = 81

private val PATIENCE: Duration = 10.seconds

private val NEWER: String = listOf("\$version: 7", "host: later", "").joinToString(separator = "\n")

private val Application.server: LiveConfig<Server> get() = checkNotNull(configs.find(ServerConfig))

private fun faultsOf(reason: ConfigFaultReason): List<ConfigFault> =
    listOf(ConfigFault(configuration = "server", reason = reason))

private fun ConfigBuilder.tolerant() {
    configuration(ServerConfig) { onInvalid = OnInvalidText.Defaults }
}

class ConfigFaultTest : FunSpec({
    context("a text of a newer version of the application") {
        test("is read and never written over") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = TEXT, text = NEWER)
                val application = disk.started(scope) { tolerant() }
                application.server.value.value.host shouldBe "later"
                application.configs.faults.value shouldBe faultsOf(ConfigFaultReason.Newer)
                val change = application.server.update { value -> value.copy(host = "mine") }
                change.shouldBeInstanceOf<ConfigResult.ReadOnly>()
                val _ = application.stop()
                disk.read(scope, TEXT) shouldBe NEWER
            }
        }

        test("keeps the application from starting where it asks for that") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = TEXT, text = NEWER)
                disk.refused(scope) { configuration(ServerConfig) } shouldNotBe null
                val application = disk.started(scope) { configuration(ServerConfig) { onNewer = OnNewer.ReadOnly } }
                application.server.isWritable shouldBe false
                val _ = application.stop()
            }
        }
    }

    context("a text of a newer version that is not to be read") {
        test("leaves the defaults in place where the application starts either way") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = TEXT, text = NEWER)
                val application = disk.started(scope) {
                    configuration(ServerConfig) {
                        onInvalid = OnInvalidText.Defaults
                        onNewer = OnNewer.Fail
                    }
                }
                application.server.value.value shouldBe Server()
                application.configs.faults.value shouldBe faultsOf(ConfigFaultReason.Newer)
                val _ = application.stop()
                disk.read(scope, TEXT) shouldBe NEWER
            }
        }
    }

    context("a text of a newer version that the definition does not know") {
        test("is told as newer and not as broken") {
            scoped { scope ->
                val disk = Disk()
                val later = NEWER + BROKEN
                disk.write(scope = scope, path = TEXT, text = later)
                val application = disk.started(scope) { tolerant() }
                application.server.value.value shouldBe Server()
                application.configs.faults.value shouldBe faultsOf(ConfigFaultReason.Newer)
                val _ = application.stop()
                disk.read(scope, TEXT) shouldBe later
            }
        }
    }

    context("a text that is not valid") {
        test("is told until it is valid again, and once more when it breaks") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = TEXT, text = BROKEN)
                val application = disk.started(scope) { tolerant() }
                val faults = application.configs.faults
                faults.value shouldBe faultsOf(ConfigFaultReason.Invalid)
                disk.write(scope = scope, path = TEXT, text = "port: $PORT")
                eventually(PATIENCE) { faults.value shouldBe emptyList() }
                application.server.value.value.port shouldBe PORT
                disk.write(scope = scope, path = TEXT, text = BROKEN)
                eventually(PATIENCE) { faults.value shouldBe faultsOf(ConfigFaultReason.Invalid) }
                val _ = application.stop()
            }
        }
    }

    context("a fault") {
        test("shows the configuration and the reason, and never a value") {
            val [fault] = faultsOf(ConfigFaultReason.Newer)
            "$fault" shouldBe "ConfigFault(server, Newer)"
            val [same] = faultsOf(ConfigFaultReason.Newer)
            val [other] = faultsOf(ConfigFaultReason.Invalid)
            fault.hashCode() shouldBe same.hashCode()
            fault shouldNotBe other
            fault shouldNotBe ConfigFault(configuration = "other", reason = ConfigFaultReason.Newer)
            fault.equals("server") shouldBe false
        }

        test("follows from what the configuration asks for") {
            val strict = configurationOf(ServerConfig)
            strict.onNewer shouldBe OnNewer.Fail
            configurationOf(ServerConfig) { onInvalid = OnInvalidText.Defaults }.onNewer shouldBe OnNewer.ReadOnly
        }
    }
})
