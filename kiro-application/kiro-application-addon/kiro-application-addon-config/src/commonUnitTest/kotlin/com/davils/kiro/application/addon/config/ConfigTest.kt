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

import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaml.document.pointer.JsonPointer
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.OtherConfig
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.Application
import com.davils.knot.environment.Environment
import com.davils.knot.environment.environment
import com.davils.konfig.core.secret.environmentSecrets
import com.davils.konfig.store.ConfigResult
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private val ALL: List<String> = listOf("config", "state", "system", "policy")

private val STUDIO: Server = Server(host = "studio")

private val HOST: JsonPointer = JsonPointer.of("host")

private const val USER_PATH: String = "config://server.yaml"

private const val FOLDERED: String = "config://server/server.yaml"

private const val POLICY_PATH: String = "policy://server.yaml"

private const val PASSWORD: String = "hunter2"

private const val REFERENCE: String = $$"password: ${env:SERVER_PASSWORD}"

private const val KEPT_PORT: Int = 5

private const val KEPT: String = "port: $KEPT_PORT"

private const val BROKEN: String = "host: [\n"

private const val PRODUCTION: String = "production"

private const val VARIABLE: String = "STUDIO_PROFILE"

private fun environmentOf(vararg variables: Pair<String, String>): Environment = environment {
    layer(variables.toMap())
}

private val Application.server: LiveConfig<Server> get() = checkNotNull(configs.find(ServerConfig))

private suspend fun LiveConfig<Server>.awaitHost(host: String): Server =
    withTimeout(10.seconds) { value.first { server -> server.host == host } }

private suspend fun Application.writeText(path: String, text: String) {
    val files = checkNotNull(host.addons.find(FileSystem))
    val _ = files.writeText(path = Path.parse(path), text = text).getOrThrow()
}

class ConfigTest : FunSpec({
    context("the layers of a configuration") {
        test("are the defaults, the shared defaults, the user, the environment and the policy") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.write(scope = scope, path = "system://server.yaml", text = "host: system\nport: 1\nthreads: 1")
                disk.write(scope = scope, path = USER_PATH, text = "host: user\nport: 2")
                disk.write(scope = scope, path = POLICY_PATH, text = "host: policy")
                val application = disk.started(scope) {
                    environment = environmentOf("SERVER_HOST" to "variable", "SERVER_PORT" to "3")
                    configuration(ServerConfig) { environmentPrefix = "SERVER" }
                }
                val server = application.server
                server.value.value shouldBe Server(host = "policy", port = 3, threads = 1)
                server.isEnforced(HOST) shouldBe true
                server.update { value -> value.copy(host = "mine") }.shouldBeInstanceOf<ConfigResult.Rejected>()
                server.update { value -> value.copy(threads = 8) }.shouldBeInstanceOf<ConfigResult.Applied>()
                disk.read(scope, USER_PATH).orEmpty() shouldContain "threads: 8"
                disk.logging.messages shouldContain "The configurations opened"
                application.stop().isClean shouldBe true
            }
        }

        test("start without any text, and a change of the user is kept for the next start") {
            scoped { scope ->
                val disk = Disk()
                val first = disk.started(scope) { configuration(ServerConfig, defaults = STUDIO) }
                first.server.value.value.host shouldBe "studio"
                first.server.update { value -> value.copy(port = 9) }.shouldBeInstanceOf<ConfigResult.Applied>()
                val _ = first.stop()
                val second = disk.started(scope) { configuration(ServerConfig, defaults = STUDIO) }
                second.server.value.value shouldBe STUDIO.copy(port = 9)
                val _ = second.stop()
            }
        }
    }

    context("profiles") {
        test("lie above the main text, in a directory of the configuration, and come from the environment") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = FOLDERED, text = "host: main\nport: 1")
                disk.write(scope = scope, path = "config://server/server.production.yaml", text = "host: production")
                val application = disk.started(scope) {
                    environment = environmentOf(VARIABLE to PRODUCTION)
                    profiles(PRODUCTION, "staging") { environment = VARIABLE }
                    configuration(ServerConfig)
                }
                application.configs.profiles shouldBe listOf(PRODUCTION)
                application.server.value.value shouldBe Server(host = PRODUCTION, port = 1)
                val _ = application.stop()
            }
        }

        test("refuse the start for one that is not declared or named twice, and have a default") {
            scoped { scope ->
                listOf("producton", "staging,staging").forEach { named ->
                    val failure = Disk().refused(scope) {
                        environment = environmentOf(VARIABLE to named)
                        profiles(PRODUCTION, "staging") { environment = VARIABLE }
                    }
                    failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                }
                val application = Disk().started(scope) {
                    environment = Environment.EMPTY
                    profiles(PRODUCTION) {
                        environment = VARIABLE
                        active(PRODUCTION)
                    }
                }
                application.configs.profiles shouldBe listOf(PRODUCTION)
                val _ = application.stop()
            }
        }
    }

    context("the place of a text") {
        test("is the root for one text, and the text moves when the application gets or loses profiles") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = USER_PATH, text = KEPT)
                val foldered = disk.started(scope) {
                    profiles(PRODUCTION)
                    configuration(ServerConfig)
                    configuration(OtherConfig) { isProfiled = false }
                }
                foldered.server.value.value.port shouldBe KEPT_PORT
                disk.logging.messages shouldContain "The text of a configuration moved to its new place"
                val other = checkNotNull(foldered.configs.find(OtherConfig))
                other.update { value -> value.copy(port = 6) }.shouldBeInstanceOf<ConfigResult.Applied>()
                val _ = foldered.stop()
                disk.read(scope, USER_PATH).shouldBeNull()
                disk.read(scope, FOLDERED) shouldBe KEPT
                disk.read(scope, "config://other.yaml").orEmpty() shouldContain "port: 6"
                val flat = disk.started(scope) { configuration(ServerConfig) }
                flat.server.value.value.port shouldBe KEPT_PORT
                val _ = flat.stop()
                disk.read(scope, USER_PATH) shouldBe KEPT
            }
        }

        test("refuses the start while there is a text at both places") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = USER_PATH, text = KEPT)
                disk.write(scope = scope, path = FOLDERED, text = "port: 6")
                disk.refused(scope) { configuration(ServerConfig) }.shouldBeInstanceOf<StartFailure.AddonFailed>()
                disk.logging.messages shouldContain "A configuration could not be opened"
            }
        }
    }

    context("a change while the application runs") {
        test("shows at once, a broken one keeps the last good value and degrades the health until it is repaired") {
            scoped { scope ->
                val disk = Disk(ALL)
                val application = disk.started(scope) { configuration(ServerConfig) }
                val server = application.server
                application.writeText(path = USER_PATH, text = "host: changed")
                server.awaitHost("changed")
                application.writeText(path = USER_PATH, text = BROKEN)
                eventually(10.seconds) { application.host.health().status shouldBe HealthStatus.Degraded }
                server.value.value.host shouldBe "changed"
                application.writeText(path = USER_PATH, text = "host: repaired")
                server.awaitHost("repaired")
                eventually(10.seconds) { application.host.health().status shouldBe HealthStatus.Up }
                application.writeText(path = USER_PATH, text = "host: repaired\nthreads: 9")
                eventually(10.seconds) {
                    disk.logging.messages shouldContain "A change of a configuration waits for the next start"
                }
                server.value.value.threads shouldBe Server().threads
                val _ = application.stop()
            }
        }
    }

    context("a text that is not valid") {
        test("refuses the start, or leaves the defaults and is not written to") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = USER_PATH, text = BROKEN)
                disk.refused(scope) { configuration(ServerConfig) }.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val application = disk.started(scope) {
                    configuration(ServerConfig) { onInvalid = OnInvalidText.Defaults }
                }
                application.server.value.value shouldBe Server()
                application.host.health().status shouldBe HealthStatus.Degraded
                application.server.update { value -> value.copy(port = 1) }.shouldBeInstanceOf<ConfigResult.Rejected>()
                disk.read(scope, USER_PATH) shouldBe BROKEN
                val _ = application.stop()
            }
        }

        test("refuses the start in a policy whatever the configuration says, and so does a key it does not know") {
            scoped { scope ->
                listOf(BROKEN, "hots: policy").forEach { text ->
                    val disk = Disk(ALL)
                    disk.write(scope = scope, path = POLICY_PATH, text = text)
                    val failure = disk.refused(scope) {
                        configuration(ServerConfig) { onInvalid = OnInvalidText.Defaults }
                    }
                    failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                }
            }
        }

        test("is one with a secret in plain text, and no record shows it") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = USER_PATH, text = "password: hunter2")
                disk.refused(scope) { configuration(ServerConfig) }.shouldBeInstanceOf<StartFailure.AddonFailed>()
                disk.logging.logger.records
                    .none { record -> PASSWORD in "$record" } shouldBe true
            }
        }
    }

    context("a secret") {
        test("is resolved from the environment, shown nowhere and never written to the text") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = USER_PATH, text = REFERENCE)
                val variables = environmentOf("SERVER_PASSWORD" to PASSWORD)
                val application = disk.started(scope) {
                    environment = variables
                    secrets { resolver(environmentSecrets(variables)) }
                    configuration(ServerConfig)
                }
                val server = application.server
                server.value.value.password
                    ?.reveal() shouldBe PASSWORD
                server.update { value -> value.copy(port = KEPT_PORT) }.shouldBeInstanceOf<ConfigResult.Applied>()
                disk.read(scope, USER_PATH).orEmpty() shouldContain REFERENCE
                "${application.configs} ${server.value.value} ${server.inspect()}" shouldNotContain PASSWORD
                val _ = application.stop()
                disk.logging.logger.records
                    .none { record -> PASSWORD in "$record" } shouldBe true
            }
        }
    }

    context("the configuration of another addon") {
        test("is open when the addon starts, also when it is loaded later, and closes with it") {
            scoped { scope ->
                val billing = createAddon(id = "com.acme.billing") {
                    val configs = requires(Config)
                    extend(Configurations, configurationOf(OtherConfig))
                    start { configs.get().await(OtherConfig) }
                }
                val application = Disk().started(scope) { configuration(ServerConfig) }
                application.configs.find(OtherConfig) shouldBe null
                application.host.load(billing).failureOrNull() shouldBe null
                application.configs.find(OtherConfig)?.isClosed shouldBe false
                application.host.unload(billing.id).failureOrNull() shouldBe null
                eventually(5.seconds) { application.configs.find(OtherConfig) shouldBe null }
                application.stop().isClean shouldBe true
            }
        }

        test("does not close the one of the application when it was declared twice and goes") {
            scoped { scope ->
                val billing = createAddon(id = "com.acme.billing") {
                    val _ = requires(Config)
                    extend(Configurations, configurationOf(ServerConfig))
                    start { }
                }
                val later = createAddon(id = "com.acme.later") {
                    val _ = requires(Config)
                    extend(Configurations, configurationOf(OtherConfig))
                    start { }
                }
                val application = Disk().started(scope) { configuration(ServerConfig) }
                application.host.load(billing).failureOrNull() shouldBe null
                application.host.unload(billing.id).failureOrNull() shouldBe null
                application.host.load(later).failureOrNull() shouldBe null
                eventually(5.seconds) { application.configs.find(OtherConfig)?.isClosed shouldBe false }
                application.server.isClosed shouldBe false
                application.stop().isClean shouldBe true
            }
        }
    }
})
