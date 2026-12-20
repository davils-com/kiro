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
package com.davils.kiro.application.addon.secret

import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

private const val HALF: Int = 40_000

class StorageFailureTest : FunSpec({
    context("a disk that is gone") {
        test("is told for a new vault and for an open one, and changes nothing") {
            scoped { scope ->
                val studio = Studio()
                studio.breakDisk(isBroken = true)
                val application = studio.started(scope)
                val vault = application.vault
                vault.state.value shouldBe VaultState.Unusable(SecretFailure.Unavailable)
                studio.breakDisk(isBroken = false)
                vault.put("a")
                studio.breakDisk(isBroken = true)
                vault.text().failureOrNull() shouldBe SecretFailure.Unavailable
                vault.delete(SecretName("a")).failureOrNull() shouldBe SecretFailure.Unavailable
                vault.maintenance.reset().failureOrNull() shouldBe SecretFailure.Unavailable
                studio.breakDisk(isBroken = false)
                vault.text().getOrNull() shouldBe "a"
                val _ = application.stop()
            }
        }

        test("leaves the old keys at work when they were to be replaced, and a locked keychain the vault") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    studio.keychain.refused = "vault-key-next"
                    vault.maintenance.rotate().failureOrNull() shouldBe SecretFailure.Unavailable
                    studio.keychain.refused = null
                    vault.text().getOrNull() shouldBe "a"
                    studio.keychain.failure = KeychainFailure.Locked
                    vault.maintenance.reset().failureOrNull() shouldBe SecretFailure.Locked
                    studio.keychain.failure = null
                    vault.text().getOrNull() shouldBe "a"
                }
            }
        }

        test("that held the audit trail is told by the check") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    studio.breakDisk(isBroken = true, scheme = "logs")
                    vault.text().getOrNull() shouldBe "a"
                    vault.maintenance.verifyAudit().failureOrNull() shouldBe SecretFailure.Unavailable
                    studio.breakDisk(isBroken = false, scheme = "logs")
                }
            }
        }
    }

    context("a start that is cancelled") {
        test("while the user is asked leaves no key behind") {
            scoped { scope ->
                val prompt = ScriptedPrompt(isWaiting = true)
                val studio = Studio(keychain = MemoryKeychain(KeychainFailure.Absent), prompt = prompt)
                val application = studio.application(scope)
                val starting: Job = scope.launch { val _ = application.start() }
                while (prompt.requests.isEmpty()) yield()
                starting.cancelAndJoin()
                val _ = application.stop()
                application.host.addons.find(Secrets) shouldBe null
            }
        }
    }

    context("a vault that is full") {
        test("takes no secret more") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    fill(vault)
                    val secret = SecretBytes.copyOf(ByteArray(HALF))
                    vault.write(SecretName("last"), secret).failureOrNull() shouldBe SecretFailure.TooLarge
                }
            }
        }
    }
})

private suspend fun fill(vault: SecretVault) {
    val secret = SecretBytes.copyOf(ByteArray(Limits.MAX_SECRET_BYTES))
    val count = Limits.MAX_VAULT_BYTES / (Limits.MAX_SECRET_BYTES + 1)
    repeat(count) { index -> vault.write(SecretName("n$index"), secret).failureOrNull() shouldBe null }
}
