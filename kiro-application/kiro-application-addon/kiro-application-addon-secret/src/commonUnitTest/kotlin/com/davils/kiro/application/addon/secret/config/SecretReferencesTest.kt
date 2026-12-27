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

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.PASSWORD
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Server
import com.davils.kiro.application.addon.secret.fixture.ServerConfig
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.Application
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.bytestring.encodeToByteString
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private const val TEXT_PATH: String = "config://server.yaml"

private const val REFERENCE: String = $$"password: ${secret:database/password}"

private const val PASSPHRASE: String = "correct horse battery"

private const val HELD_BACK: String =
    "The vault is not open, so a configuration with a secret keeps its values until it is"

private const val UNCHANGED: String = "localhost"

private const val CHANGED: String = "safe"

private const val TEXT: String = "host: $CHANGED\n$REFERENCE"

private fun serverOf(application: Application): LiveConfig<Server> {
    val addons = application.host.addons
    val configs = addons.find(Config).shouldNotBeNull()
    return configs.find(ServerConfig).shouldNotBeNull()
}

private fun hostOf(server: LiveConfig<Server>): String {
    val current = server.value.value
    return current.host
}

private fun passwordOf(server: LiveConfig<Server>): String? {
    val current = server.value.value
    return current.password?.reveal()
}

private val configured: HostBuilder.() -> Unit = {
    install(Config) {
        secretVault()
        configuration(ServerConfig)
    }
}

class SecretReferencesTest : FunSpec({
    context("a configuration with a reference to the vault") {
        test("gets the secret, which never stands in its text") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put(PASSWORD) }
                studio.write(scope, TEXT_PATH, REFERENCE.encodeToByteString())
                val application = studio.started(scope, more = configured)
                val server = serverOf(application)
                passwordOf(server) shouldBe PASSWORD
                val _ = application.stop()
            }
        }

        test("that changes while the vault is locked asks nobody, and applies once the vault is open") {
            scoped { scope ->
                val prompt = ScriptedPrompt(PASSPHRASE, PASSPHRASE)
                val studio = Studio(MemoryKeychain(KeychainFailure.Absent), prompt)
                studio.opened(scope) { vault -> vault.put(PASSWORD) }
                studio.write(scope, TEXT_PATH, REFERENCE.encodeToByteString())
                val application = studio.started(scope, more = configured)
                val server = serverOf(application)
                val asked = prompt.requests.size
                application.vault.lock()
                studio.write(scope, TEXT_PATH, TEXT.encodeToByteString())
                eventually(10.seconds) { studio.logging.messages shouldContain HELD_BACK }
                hostOf(server) shouldBe UNCHANGED
                prompt.requests.size shouldBe asked

                prompt.add(PASSPHRASE)
                val unlocked = application.vault.unlock()
                unlocked.failureOrNull() shouldBe null
                eventually(10.seconds) { hostOf(server) shouldBe CHANGED }
                passwordOf(server) shouldBe PASSWORD
                prompt.requests.size shouldBe asked + 1
                val _ = application.stop()
            }
        }

        test("that changes while the keychain is locked applies once the vault is open") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put(PASSWORD) }
                studio.write(scope, TEXT_PATH, REFERENCE.encodeToByteString())
                val application = studio.started(scope, more = configured)
                val server = serverOf(application)
                application.vault.lock()
                studio.keychain.failure = KeychainFailure.Locked
                studio.write(scope, TEXT_PATH, TEXT.encodeToByteString())
                eventually(10.seconds) { studio.logging.messages shouldContain HELD_BACK }
                hostOf(server) shouldBe UNCHANGED
                studio.keychain.failure = null
                val unlocked = application.vault.unlock()
                unlocked.failureOrNull() shouldBe null
                eventually(10.seconds) { hostOf(server) shouldBe CHANGED }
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
    val application = studio.application(scope, more = configured)
    val started = application.start()
    started.failureOrNull().shouldBeInstanceOf<StartFailure.AddonFailed>()
    val _ = application.stop()
}
