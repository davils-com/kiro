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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.config

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.config.fixture.ClosedPlace
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.OtherConfig
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.konfig.core.ConfigDefinition
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

private const val WORD: String = "word"

private const val FIRST: Int = 7

private const val NEXT: Int = 8

private const val USER: String = "config://server.yaml"

private const val OTHER: String = "config://other.yaml"

private const val CHANGED: String = $$"{port: 8, password: '${place:word}'}"

private const val HELD: String =
    "A text of the user is not valid, so its last valid one stays in force below the policy"

private val contributing: Addon<*, *, Configs> = createAddon(id = "com.acme.billing") {
    val configs = requires(Config)
    extend(Configurations, configurationOf(OtherConfig))
    start { configs.get() }
}

private fun Application.valueOf(definition: ConfigDefinition<Server>): Server =
    checkNotNull(configs.find(definition)).value.value

private val Job.descendants: Int get() = children.sumOf { child -> 1 + child.descendants }

class ConfigReloadingTest : FunSpec({
    test("applies what could not be read before, in the configurations of the application and of other addons") {
        scoped { scope ->
            val place = ClosedPlace()
            val disk = Disk()
            listOf(USER, OTHER).forEach { path -> disk.write(scope = scope, path = path, text = "port: $FIRST") }
            val application = disk.started(scope) {
                secrets { resolver(place) }
                configuration(ServerConfig)
            }
            application.host.load(contributing).failureOrNull() shouldBe null
            val contributed = application.configs.await(OtherConfig)
            contributed.value.value.port shouldBe FIRST
            listOf(USER, OTHER).forEach { path -> disk.write(scope = scope, path = path, text = CHANGED) }
            eventually(PATIENCE) {
                disk.logging.messages.count { message -> message == HELD } shouldBe 2
            }
            application.host.health().status shouldBe HealthStatus.Degraded
            application.configs.reloadAll()
            application.valueOf(ServerConfig).port shouldBe FIRST
            place.open()
            application.configs.reloadAll()
            listOf(ServerConfig, OtherConfig).forEach { definition ->
                val value = application.valueOf(definition)
                value.port shouldBe NEXT
                value.password?.reveal() shouldBe WORD
            }
            application.host.health().status shouldBe HealthStatus.Up
            val _ = application.stop()
        }
    }

    test("leaves a configuration that does not follow its texts until the next start") {
        scoped { scope ->
            val disk = Disk()
            disk.write(scope = scope, path = USER, text = "port: $FIRST")
            val application = disk.started(scope) { configuration(ServerConfig) { isFollowed = false } }
            disk.write(scope = scope, path = USER, text = "port: $NEXT")
            application.configs.reloadAll()
            application.valueOf(ServerConfig).port shouldBe FIRST
            val _ = application.stop()
        }
    }

    test("stops watching a configuration together with the addon that declared it") {
        scoped { scope ->
            val disk = Disk()
            val application = disk.started(scope) { configuration(ServerConfig) }
            val running = scope.coroutineContext.job
            val before = running.descendants
            application.host.load(contributing).failureOrNull() shouldBe null
            val _ = application.configs.await(OtherConfig)
            eventually(PATIENCE) { running.descendants shouldBeGreaterThan before }
            application.host.unload(contributing.id).failureOrNull() shouldBe null
            eventually(PATIENCE) {
                application.configs.find(OtherConfig) shouldBe null
                running.descendants shouldBe before
            }
            val _ = application.stop()
        }
    }
})
