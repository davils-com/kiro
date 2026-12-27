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
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.konfig.store.ConfigResult
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private const val POLICY: String = "policy"

private val ALL: List<String> = listOf("config", "state", "system", POLICY)

private val HOST: JsonPointer = JsonPointer.of("host")

private const val PRODUCTION: String = "production"

private const val FLAT: String = "server.yaml"

private const val FOLDERED: String = "server/server.yaml"

private const val ENFORCED: String = "host: enforced"

private const val ENFORCED_HOST: String = "enforced"

private const val BROKEN: String = "hots: enforced"

private const val MISPLACED: String = "A text of an administrator is not where the configuration reads it from"

private val Application.server: LiveConfig<Server> get() = checkNotNull(configs.find(ServerConfig))

private suspend fun Disk.shared(scope: CoroutineScope, vararg texts: Pair<String, String>) {
    texts.forEach { [path, text] -> write(scope = scope, path = path, text = text) }
}

private fun ConfigBuilder.described(hasProfiles: Boolean) {
    if (hasProfiles) profiles(PRODUCTION) { active(PRODUCTION) }
    configuration(ServerConfig)
}

private fun policyAt(place: String): String = "$POLICY://$place"

class PolicyPlaceTest : FunSpec({
    context("a policy at the place of its configuration") {
        test("is enforced with and without profiles, and the health is up") {
            scoped { scope ->
                listOf(false to FLAT, true to FOLDERED).forEach { [hasProfiles, place] ->
                    val disk = Disk(ALL)
                    disk.shared(scope, policyAt(place) to ENFORCED)
                    val application = disk.started(scope) { described(hasProfiles) }
                    application.server.value.value.host shouldBe ENFORCED_HOST
                    application.server.isEnforced(HOST) shouldBe true
                    application.host.health().status shouldBe HealthStatus.Up
                    disk.logging.messages shouldNotContain MISPLACED
                    val _ = application.stop()
                }
            }
        }
    }

    context("a policy at the other of the two places") {
        test("stays enforced, and the log and the health tell where it belongs") {
            scoped { scope ->
                listOf(true to FLAT, false to FOLDERED).forEach { [hasProfiles, place] ->
                    val disk = Disk(ALL)
                    disk.shared(scope, policyAt(place) to ENFORCED)
                    val application = disk.started(scope) { described(hasProfiles) }
                    application.server.value.value.host shouldBe ENFORCED_HOST
                    application.server.isEnforced(HOST) shouldBe true
                    val change = application.server.update { value -> value.copy(host = "mine") }
                    change.shouldBeInstanceOf<ConfigResult.Rejected>()
                    application.host.health().status shouldBe HealthStatus.Degraded
                    disk.logging.messages shouldContain MISPLACED
                    val _ = application.stop()
                }
            }
        }

        test("holds for the text of a profile as well") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.shared(scope, policyAt("server.production.yaml") to ENFORCED)
                val application = disk.started(scope) { described(hasProfiles = true) }
                application.server.isEnforced(HOST) shouldBe true
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
            }
        }

        test("refuses the start when it is not valid") {
            scoped { scope ->
                listOf(true to FLAT, false to FOLDERED).forEach { [hasProfiles, place] ->
                    val disk = Disk(ALL)
                    disk.shared(scope, policyAt(place) to BROKEN)
                    val failure = disk.refused(scope) { described(hasProfiles) }
                    failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                }
            }
        }

        test("is enforced as well when it appears while the application runs") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.shared(scope, policyAt("other.yaml") to ENFORCED)
                val application = disk.started(scope) { described(hasProfiles = true) }
                application.server.isEnforced(HOST) shouldBe false
                disk.shared(scope, policyAt(FLAT) to ENFORCED)
                eventually(10.seconds) { application.server.isEnforced(HOST) shouldBe true }
                application.host.health().status shouldBe HealthStatus.Degraded
                eventually(10.seconds) { disk.logging.messages shouldContain MISPLACED }
                val _ = application.stop()
            }
        }
    }

    context("the texts of an administrator at both places") {
        test("refuse the start when they differ") {
            scoped { scope ->
                listOf(POLICY, "system").forEach { scheme ->
                    val disk = Disk(ALL)
                    disk.shared(scope, "$scheme://$FLAT" to ENFORCED, "$scheme://$FOLDERED" to "host: other")
                    listOf(false, true).forEach { hasProfiles ->
                        val failure = disk.refused(scope) { described(hasProfiles) }
                        failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                    }
                }
            }
        }

        test("may be the same, so that an update of the application can be prepared") {
            scoped { scope ->
                val disk = Disk(ALL)
                disk.shared(scope, policyAt(FLAT) to ENFORCED, policyAt(FOLDERED) to ENFORCED)
                listOf(false, true).forEach { hasProfiles ->
                    val application = disk.started(scope) { described(hasProfiles) }
                    application.server.isEnforced(HOST) shouldBe true
                    application.host.health().status shouldBe HealthStatus.Up
                    val _ = application.stop()
                }
                disk.logging.messages shouldNotContain MISPLACED
            }
        }
    }

    test("the defaults an administrator shares apply at the other place too, below those at the right one") {
        scoped { scope ->
            val disk = Disk(ALL)
            disk.shared(scope, "system://$FLAT" to "host: shared\nport: 1", "config://$FOLDERED" to "port: 2")
            val application = disk.started(scope) { described(hasProfiles = true) }
            application.server.value.value shouldBe Server(host = "shared", port = 2)
            application.server.isEnforced(HOST) shouldBe false
            application.host.health().status shouldBe HealthStatus.Degraded
            disk.logging.messages shouldContain MISPLACED
            val _ = application.stop()
        }
    }

    test("a policy without a text for a configuration is not told to be in force") {
        scoped { scope ->
            val disk = Disk(ALL)
            disk.shared(scope, policyAt("other.yaml") to ENFORCED)
            val application = disk.started(scope) { described(hasProfiles = false) }
            val records = disk.logging.logger.records
            val opened = records.single { record -> record.message == "The configurations opened" }
            "${opened.fields[POLICY]}" shouldBe "false"
            val _ = application.stop()
        }
    }
})
