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

package com.davils.kiro.application.addon.config.items

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.declarationsOf
import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.config.fault.ConfigFaultReason
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.konfig.store.ConfigResult
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val STAGING: String = "config://hosts/staging.yaml"

private const val FINE: String = "config://hosts/fine.yaml"

private const val FRESH: String = "config://hosts/new.yaml"

private const val FIRST: Int = 81

private const val SECOND: Int = 82

private const val THIRD: Int = 83

private const val ROUNDS: Int = 50

private const val MANY: String = "port: many"

private const val ON_FIRST: String = "port: $FIRST"

private const val ON_SECOND: String = "port: $SECOND"

private const val NAME: String = "staging"

private val PATIENCE: Duration = 10.seconds

private val SCHEMES: List<String> = listOf("config", "state", "system", "policy")

private val Application.hosts: ConfigItems<Server> get() = checkNotNull(configs.items(ServerConfig))

private val Application.names: List<String>
    get() {
        val all = hosts.all.value
        return all.map { item -> item.name }
    }

private val ConfigItems<Server>.ports: Map<String, Int>
    get() = all.value.associate { item -> item.name to item.value.port }

private fun ConfigBuilder.hosts() {
    items(ServerConfig, directory = "hosts")
}

class ConfigItemsTest : FunSpec({
    context("a folder of configurations") {
        test("is empty without a text") {
            scoped { scope ->
                val application = Disk().started(scope) { hosts() }
                application.names.shouldBeEmpty()
                application.configs.find(ServerConfig).shouldBeNull()
                val _ = application.stop()
            }
        }

        test("holds one for each text and follows the folder") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = STAGING, text = ON_FIRST)
                val application = disk.started(scope) { hosts() }
                val hosts = application.hosts
                hosts.ports shouldBe mapOf(NAME to FIRST)
                disk.write(scope = scope, path = "config://hosts/production.yaml", text = ON_SECOND)
                eventually(PATIENCE) { hosts.ports shouldBe mapOf("production" to SECOND, NAME to FIRST) }
                disk.write(scope = scope, path = STAGING, text = "port: $THIRD")
                eventually(PATIENCE) { hosts.ports[NAME] shouldBe THIRD }
                val _ = application.stop()
            }
        }

        test("keeps what the application writes and deletes") {
            scoped { scope ->
                val disk = Disk()
                val application = disk.started(scope) { hosts() }
                val hosts = application.hosts
                hosts.put(NAME, Server(port = 81)).shouldBeInstanceOf<ConfigResult.Applied>()
                hosts.all.value shouldContainExactly
                    listOf(ConfigItem(name = NAME, value = Server(port = 81), origin = ConfigItemOrigin.User))
                disk.read(scope, STAGING).shouldNotBeNull()
                hosts.put("No name", Server()).shouldBeInstanceOf<ConfigResult.Rejected>()
                hosts.remove(NAME).shouldBeInstanceOf<ConfigResult.Applied>()
                hosts.all.value.shouldBeEmpty()
                disk.read(scope, STAGING).shouldBeNull()
                hosts.remove(NAME) shouldBe ConfigResult.Unchanged
                val _ = application.stop()
            }
        }
    }

    context("a folder that changes while the application writes") {
        test("holds every item right after it was written") {
            scoped { scope ->
                val disk = Disk()
                val application = disk.started(scope) { hosts() }
                repeat(ROUNDS) { round ->
                    disk.write(scope = scope, path = FINE, text = "port: ${round + 1}")
                    val name = "host-$round"
                    val value = Server(port = round + 1)
                    application.hosts.put(name, value).shouldBeInstanceOf<ConfigResult.Applied>()
                    application.names shouldContain name
                }
                val _ = application.stop()
            }
        }
    }

    context("the texts of an administrator") {
        test("stand above those of the user, and those of the machine below") {
            scoped { scope ->
                val disk = Disk(SCHEMES)
                disk.write(scope = scope, path = "system://hosts/one.yaml", text = "port: 1")
                disk.write(scope = scope, path = "system://hosts/two.yaml", text = "port: 1")
                disk.write(scope = scope, path = "config://hosts/two.yaml", text = "port: 2")
                disk.write(scope = scope, path = "config://hosts/three.yaml", text = "port: 2")
                disk.write(scope = scope, path = "policy://hosts/three.yaml", text = ON_FIRST)
                val application = disk.started(scope) { hosts() }
                val hosts = application.hosts
                hosts.ports shouldBe mapOf("one" to 1, "three" to FIRST, "two" to 2)
                hosts.all.value.map(ConfigItem<Server>::origin) shouldContainExactly
                    listOf(ConfigItemOrigin.System, ConfigItemOrigin.Policy, ConfigItemOrigin.User)
                hosts.all.value.map(ConfigItem<Server>::isOwn) shouldContainExactly listOf(false, false, true)
                val _ = application.stop()
            }
        }
    }

    context("a text that cannot be read") {
        test("is left out and told until it is valid") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = "config://hosts/broken.yaml", text = MANY)
                disk.write(scope = scope, path = FINE, text = ON_FIRST)
                val application = disk.started(scope) { hosts() }
                val faults = application.configs.faults
                application.hosts.ports shouldBe mapOf("fine" to FIRST)
                faults.value shouldContainExactly
                    listOf(ConfigFault(configuration = "hosts/broken", reason = ConfigFaultReason.Invalid))
                disk.write(scope = scope, path = "config://hosts/broken.yaml", text = ON_SECOND)
                eventually(PATIENCE) { application.hosts.ports shouldBe mapOf("broken" to SECOND, "fine" to FIRST) }
                eventually(PATIENCE) { faults.value.shouldBeEmpty() }
                val _ = application.stop()
            }
        }

        test("keeps its last value when it breaks while the application runs") {
            scoped { scope ->
                val disk = Disk()
                disk.write(scope = scope, path = FINE, text = ON_FIRST)
                val application = disk.started(scope) { hosts() }
                disk.write(scope = scope, path = FINE, text = MANY)
                eventually(PATIENCE) {
                    application.configs.faults.value shouldContainExactly
                        listOf(ConfigFault(configuration = "hosts/fine", reason = ConfigFaultReason.Invalid))
                }
                application.hosts.ports shouldBe mapOf("fine" to FIRST)
                val _ = application.stop()
            }
        }

        test("is told as one of a newer version where it cannot be read for that") {
            scoped { scope ->
                val disk = Disk()
                val newer = listOf("\$version: 7", "port: many").joinToString(separator = "\n")
                disk.write(scope = scope, path = FRESH, text = newer)
                val application = disk.started(scope) { hosts() }
                application.names.shouldBeEmpty()
                application.configs.faults.value shouldContainExactly
                    listOf(ConfigFault(configuration = "hosts/new", reason = ConfigFaultReason.Newer))
                val _ = application.stop()
            }
        }

        test("is only read where a newer version wrote it") {
            scoped { scope ->
                val disk = Disk()
                val newer = listOf("\$version: 7", "port: $THIRD").joinToString(separator = "\n")
                disk.write(scope = scope, path = FRESH, text = newer)
                val application = disk.started(scope) { hosts() }
                application.hosts.ports shouldBe mapOf("new" to THIRD)
                application.configs.faults.value shouldContainExactly
                    listOf(ConfigFault(configuration = "hosts/new", reason = ConfigFaultReason.Newer))
                application.hosts.put("new", Server()).shouldBeInstanceOf<ConfigResult.ReadOnly>()
                val _ = application.stop()
                disk.read(scope, FRESH) shouldBe newer
            }
        }
    }

    context("the description") {
        test("names the definition for a test of its versions") {
            declarationsOf { hosts() }.map { declaration -> declaration.definition } shouldContainExactly
                listOf(ServerConfig)
            "${itemsOf(ServerConfig, directory = "hosts")}" shouldBe "ConfigItemsDeclaration(server, hosts)"
        }

        test("refuses an id, a folder or a name twice or not valid") {
            shouldThrow<ValidationException> { declarationsOf { items(ServerConfig, directory = "My hosts") } }
            shouldThrow<ValidationException> {
                declarationsOf {
                    hosts()
                    configuration(ServerConfig)
                }
            }
        }
    }

    context("an item") {
        test("shows its name and never its value") {
            val item = ConfigItem(name = NAME, value = Server(host = "hidden"), origin = ConfigItemOrigin.User)
            "$item" shouldBe "ConfigItem(staging, User)"
            item shouldBe ConfigItem(name = NAME, value = Server(host = "hidden"), origin = ConfigItemOrigin.User)
            item.hashCode() shouldNotBe ConfigItem(name = "b", value = Server(), origin = item.origin).hashCode()
        }
    }
})
