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

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.guard.internal.PassphraseGuard
import com.davils.kiro.application.addon.secret.internal.VaultCipher
import com.davils.kiro.application.addon.secret.internal.VaultRefusal
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.keyset.Keysets
import com.davils.krypt.primitive.Crypto
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val GOOD: String = "correct horse battery"

private const val OTHER: String = "another long passphrase"

private const val ITERATIONS_AT: Int = 4 + 1 + 16 + 1 + 4 + 32

private fun studioWith(vararg answers: String?): Pair<Studio, ScriptedPrompt> {
    val prompt = ScriptedPrompt(*answers)
    return Studio(keychain = MemoryKeychain(KeychainFailure.Absent), prompt = prompt) to prompt
}

class PassphraseTest : FunSpec({
    context("a vault on a system without a keychain") {
        test("asks for a new passphrase, and for the same one at the next start") {
            scoped { scope ->
                val [studio, prompt] = studioWith("short", GOOD, GOOD)
                val application = studio.started(scope)
                application.vault.protection shouldBe Protection.Passphrase
                application.host.health().status shouldBe HealthStatus.Degraded
                application.vault.put("a")
                val _ = application.stop()
                studio.logging.messages shouldContain "The vault opened behind a weaker protection than a keychain"
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                prompt.requests.map { request -> request.purpose to request.attempt } shouldBe listOf(
                    PassphrasePurpose.Create to 1,
                    PassphrasePurpose.Create to 2,
                    PassphrasePurpose.Unlock to 1,
                )
                prompt.requests.first().minimumLength shouldBe Limits.SHORTEST_PASSPHRASE
            }
        }

        test("asks again after a wrong one, and after the lock") {
            scoped { scope ->
                val [studio, prompt] = studioWith(GOOD, OTHER, GOOD, GOOD)
                studio.opened(scope) { vault -> vault.put("a") }
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.lock()
                    vault.text().getOrNull() shouldBe "a"
                    prompt.requests.map { request -> request.attempt } shouldBe listOf(1, 1, 2, 1)
                }
            }
        }

        test("is not opened when the user gives up, and can be opened later") {
            scoped { scope ->
                val [studio, prompt] = studioWith(GOOD, null)
                studio.opened(scope) { vault -> vault.put("a") }
                studio.opened(scope) { vault ->
                    vault.state.value shouldBe VaultState.Unusable(SecretFailure.Denied)
                    prompt.add(GOOD)
                    vault.text().getOrNull() shouldBe "a"
                }
            }
        }

        test("says when nobody can be asked") {
            scoped { scope ->
                val studio = Studio(MemoryKeychain(KeychainFailure.Absent))
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.NoPrompt }
            }
        }

        test("is forbidden when the application wants a keychain") {
            scoped { scope ->
                val [studio, prompt] = studioWith(GOOD)
                studio.opened(scope, { minimumProtection = Protection.Keychain }) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Refused
                }
                prompt.requests shouldBe emptyList()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.opened(scope, { minimumProtection = Protection.Keychain }) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Refused
                }
            }
        }

        test("gets a new passphrase when the old one is right") {
            scoped { scope ->
                val [studio, _] = studioWith(GOOD, GOOD, OTHER, OTHER)
                studio.opened(scope) { vault ->
                    vault.put("a")
                    vault.maintenance.changePassphrase().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "a"
                }
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "a"
                }
            }
        }

        test("gets new keys with the new passphrase, so the old one and an old file open nothing written later") {
            scoped { scope ->
                val [studio, prompt] = studioWith(GOOD)
                studio.opened(scope) { vault -> vault.put("a") }
                listOf(GOOD, GOOD, OTHER).forEach(prompt::add)
                val old = VaultDocument.read(studio.file(scope))
                studio.opened(scope) { vault ->
                    vault.maintenance.changePassphrase().failureOrNull() shouldBe null
                    vault.put("b")
                }
                val new = VaultDocument.read(studio.file(scope))
                val crypto = Crypto()
                val guard = PassphraseGuard(prompt = ScriptedPrompt(GOOD), crypto = crypto, minimumLength = 12)
                val guarded = guard.open(old.header, isHeld = true) { _ -> true }
                val cipher = VaultCipher(Keysets(crypto))
                val vaultId = old.header.vaultId
                val keyset = cipher.unwrap(wrapped = old.keyset, service = guarded.service, vaultId = vaultId)
                val _ = cipher.openDirectory(sealed = old.directory, header = old.header, keyset = keyset)
                val refused = shouldThrow<VaultRefusal> {
                    cipher.openDirectory(sealed = new.directory, header = new.header, keyset = keyset)
                }
                refused.failure shouldBe SecretFailure.Damaged
            }
        }

        test("refuses a file that asks for a derivation too weak or too long") {
            scoped { scope ->
                val [studio, _] = studioWith(GOOD, GOOD, GOOD)
                studio.opened(scope) { vault -> vault.put("a") }
                val sound = studio.file(scope)
                listOf(1, Int.MAX_VALUE).forEach { count ->
                    val bytes = sound.toByteArray()
                    repeat(Int.SIZE_BYTES) { index ->
                        val shift = (Int.SIZE_BYTES - 1 - index) * Byte.SIZE_BITS
                        bytes[ITERATIONS_AT + index] = (count ushr shift).toByte()
                    }
                    studio.write(scope, VAULT_PATH, ByteString(bytes))
                    studio.opened(scope) { vault ->
                        vault.text().failureOrNull() shouldBe SecretFailure.Damaged
                    }
                }
            }
        }
    }
})
