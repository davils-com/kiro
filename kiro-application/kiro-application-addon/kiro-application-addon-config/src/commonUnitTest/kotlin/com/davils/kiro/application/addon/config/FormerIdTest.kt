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

package com.davils.kiro.application.addon.config

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import com.davils.konfig.store.Config as LiveConfig

private val ALL: List<String> = listOf("config", "state", "system", "policy")

private const val HOST: String = "host: old"

private const val FORMER: String = "config://host.yaml"

private const val OLD: String = "old"

private val Application.server: LiveConfig<Server> get() = checkNotNull(configs.find(ServerConfig))

private val Application.hostName: String get() = server.value.value.host

private fun ConfigBuilder.renamed(hasProfiles: Boolean = false) {
    if (hasProfiles) profiles("production") { active("production") }
    configuration(ServerConfig) { formerly("machine", "host") }
}

class FormerIdTest : FunSpec({
    context("a configuration with another id than before") {
        test("takes the text of the user along, from the newest of its former ids") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "config://machine.yaml", text = "host: oldest")
                disk.write(scope = scope, path = FORMER, text = HOST)
                val application = disk.started(scope) { renamed() }
                application.hostName shouldBe OLD
                val _ = application.stop()
                disk.read(scope, "config://server.yaml") shouldBe HOST
                disk.read(scope, FORMER) shouldBe null
                disk.read(scope, "config://machine.yaml") shouldBe "host: oldest"
                val again = disk.started(scope) { renamed() }
                again.hostName shouldBe OLD
                val _ = again.stop()
            }
        }

        test("takes the texts of its profiles along") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "config://host/host.yaml", text = "port: 81")
                disk.write(scope = scope, path = "config://host/host.production.yaml", text = HOST)
                val application = disk.started(scope) { renamed(hasProfiles = true) }
                application.server.value.value shouldBe Server(host = OLD, port = 81)
                val _ = application.stop()
                disk.names(scope, "config://server") shouldContainExactly
                    listOf("server.production.yaml", "server.yaml")
            }
        }

        test("prefers the text under its id and leaves the former one alone") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "config://server.yaml", text = "host: new")
                disk.write(scope = scope, path = FORMER, text = HOST)
                val application = disk.started(scope) { renamed() }
                application.hostName shouldBe "new"
                val _ = application.stop()
                disk.read(scope, FORMER) shouldBe HOST
                disk.logging.messages shouldContain
                    "A text under a former id of a configuration is left alone, because there is one under its id"
            }
        }

        test("keeps to the policy under a former id, below that under the new one") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "policy://machine.yaml", text = "host: old\nport: 81")
                disk.write(scope = scope, path = "policy://server.yaml", text = "host: new")
                val application = disk.started(scope) { renamed() }
                application.server.value.value shouldBe Server(host = "new", port = 81)
                application.server.isEnforced(JsonPointer.of("port")) shouldBe true
                val _ = application.stop()
            }
        }

        test("tells where a policy under a former id belongs") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "policy://machine.yaml", text = HOST)
                val application = disk.started(scope) { renamed() }
                application.hostName shouldBe OLD
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
            }
        }
    }

    context("a former id") {
        test("is another id, named once") {
            listOf(listOf("server"), listOf("host", "host"), listOf("Host")).forEach { ids ->
                val _ = shouldThrow<ValidationException> {
                    configurationOf(ServerConfig) { ids.forEach { id -> formerly(id) } }
                }
            }
            configurationOf(ServerConfig) { formerly("host") }.formerIds shouldBe listOf("host")
        }
    }
})
