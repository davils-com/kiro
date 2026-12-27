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
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private val ALL: List<String> = listOf("config", "state", "system", "policy")

private val PATIENCE: Duration = 10.seconds

private const val USER: String = "config://server.yaml"

private const val POLICY: String = "policy://server.yaml"

private const val BROKEN: String = "port: [\n"

private const val FIRST: String = "first"

private const val MINE: String = "port: 7"

private const val NEXT: String = "next"

private const val FIRST_HOST: String = "host: $FIRST"

private const val NEXT_HOST: String = "host: $NEXT"

private const val HELD: String =
    "A text of the user is not valid, so its last valid one stays in force below the policy"

private val Application.server: LiveConfig<Server> get() = checkNotNull(configs.find(ServerConfig))

private suspend fun Application.awaits(expected: Server) {
    eventually(PATIENCE) { server.value.value shouldBe expected }
}

private suspend fun Application.awaits(status: HealthStatus) {
    eventually(PATIENCE) { host.health().status shouldBe status }
}

class PolicyFirstTest : FunSpec({
    test("a changed policy applies while the text of the user is not valid, which keeps its last valid values") {
        scoped { scope ->
            val disk = Disk(ALL)
            disk.write(scope = scope, path = USER, text = MINE)
            disk.write(scope = scope, path = POLICY, text = FIRST_HOST)
            val application = disk.started(scope) { configuration(ServerConfig) }
            application.awaits(Server(host = FIRST, port = 7))
            disk.write(scope = scope, path = USER, text = BROKEN)
            application.awaits(HealthStatus.Degraded)
            disk.write(scope = scope, path = POLICY, text = NEXT_HOST)
            application.awaits(Server(host = NEXT, port = 7))
            application.host.health().status shouldBe HealthStatus.Degraded
            eventually(PATIENCE) { disk.logging.messages shouldContain HELD }
            val refused = application.server.update { value -> value.copy(port = 8) }
            (refused is ConfigResult.Applied) shouldBe false
            disk.read(scope, USER) shouldBe BROKEN
            disk.write(scope = scope, path = USER, text = "port: 9")
            application.awaits(Server(host = NEXT, port = 9))
            application.awaits(HealthStatus.Up)
            application.server.update { value -> value.copy(port = 8) }.shouldBeInstanceOf<ConfigResult.Applied>()
            val _ = application.stop()
        }
    }

    test("a changed policy applies after a start with the defaults instead of a text that is not valid") {
        scoped { scope ->
            val disk = Disk(ALL)
            disk.write(scope = scope, path = USER, text = BROKEN)
            disk.write(scope = scope, path = POLICY, text = FIRST_HOST)
            val application = disk.started(scope) {
                configuration(ServerConfig) { onInvalid = OnInvalidText.Defaults }
            }
            application.awaits(Server(host = FIRST))
            disk.write(scope = scope, path = POLICY, text = NEXT_HOST)
            application.awaits(Server(host = NEXT))
            application.host.health().status shouldBe HealthStatus.Degraded
            disk.read(scope, USER) shouldBe BROKEN
            val _ = application.stop()
        }
    }

    test("a policy that is not valid keeps the last good values until it is repaired") {
        scoped { scope ->
            val disk = Disk(ALL)
            disk.write(scope = scope, path = USER, text = MINE)
            disk.write(scope = scope, path = POLICY, text = FIRST_HOST)
            val application = disk.started(scope) { configuration(ServerConfig) }
            disk.write(scope = scope, path = POLICY, text = "hots: $NEXT")
            application.awaits(HealthStatus.Degraded)
            application.server.value.value shouldBe Server(host = FIRST, port = 7)
            disk.write(scope = scope, path = USER, text = "port: 8")
            disk.write(scope = scope, path = POLICY, text = NEXT_HOST)
            application.awaits(Server(host = NEXT, port = 8))
            application.awaits(HealthStatus.Up)
            val _ = application.stop()
        }
    }
})
