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
package com.davils.kiro.application.addon.secret.config

import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ServerConfig
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.bytestring.encodeToByteString

private const val TEXT_PATH: String = "config://server.yaml"

private const val REFERENCE: String = $$"password: ${secret:database/password}"

class SecretReferencesTest : FunSpec({
    context("a configuration with a reference to the vault") {
        test("gets the secret, which never stands in its text") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("hunter2") }
                studio.write(scope, TEXT_PATH, REFERENCE.encodeToByteString())
                val application = studio.started(
                    scope = scope,
                    more = {
                        install(Config) {
                            secretVault()
                            configuration(ServerConfig)
                        }
                    },
                )
                val addons = application.host.addons
                val configs = addons.find(Config).shouldNotBeNull()
                val server = configs.find(ServerConfig).shouldNotBeNull()
                val found = server.value.value
                found.password?.reveal() shouldBe "hunter2"
                val _ = application.stop()
            }
        }

        test("refuses the start without the secret, with a wrong name and with a vault that cannot be opened") {
            scoped { scope ->
                val texts = listOf(REFERENCE, $$"password: ${secret:with space}")
                texts.forEach { text ->
                    val studio = Studio()
                    studio.write(scope, TEXT_PATH, text.encodeToByteString())
                    refused(studio, scope)
                }
                val studio = Studio(MemoryKeychain(KeychainFailure.Locked))
                studio.write(scope, TEXT_PATH, REFERENCE.encodeToByteString())
                refused(studio, scope)
            }
        }
    }
})

private suspend fun refused(studio: Studio, scope: CoroutineScope) {
    val application = studio.application(
        scope = scope,
        more = {
            install(Config) {
                secretVault()
                configuration(ServerConfig)
            }
        },
    )
    val started = application.start()
    started.failureOrNull().shouldBeInstanceOf<StartFailure.AddonFailed>()
    val _ = application.stop()
}
