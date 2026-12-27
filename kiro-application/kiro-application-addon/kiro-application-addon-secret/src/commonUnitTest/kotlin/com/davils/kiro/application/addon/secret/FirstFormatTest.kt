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
import com.davils.kiro.application.addon.secret.fixture.AUDIT_PATH
import com.davils.kiro.application.addon.secret.fixture.FirstFormat
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.Power
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.isAuditIntact
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope

private const val FORMAT_AT: Int = 4

private const val LAST_CALL: Int = 160

private suspend fun Studio.keepFirstFormat(scope: CoroutineScope) {
    write(scope, VAULT_PATH, FirstFormat.vault)
    write(scope, AUDIT_PATH, FirstFormat.audit)
}

class FirstFormatTest : FunSpec({
    context("a vault of the first format") {
        test("opens, takes its keys along and goes on in the new format") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.keepFirstFormat(scope)
                studio.file(scope)[FORMAT_AT] shouldBe 1
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe FirstFormat.TEXT
                    vault.isAuditIntact() shouldBe true
                    vault.put("a")
                }
                studio.file(scope)[FORMAT_AT] shouldBe 2
                FirstFormat.entries.keys.none { entry -> entry in studio.keychain.kept } shouldBe true
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.isAuditIntact() shouldBe true
                }
                studio.write(scope, VAULT_PATH, FirstFormat.vault)
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe FirstFormat.TEXT
                    vault.put("a")
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                studio.write(scope, VAULT_PATH, FirstFormat.vault)
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.KeyLost }
            }
        }

        test("opens while the keychain takes nothing new, tells it, and moves on later") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.keepFirstFormat(scope)
                studio.keychain.refused = "vault-key"
                val application = studio.started(scope)
                application.vault.text().getOrNull() shouldBe FirstFormat.TEXT
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
                studio.keychain.refused = null
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe FirstFormat.TEXT }
                FirstFormat.entries.keys.none { entry -> entry in studio.keychain.kept } shouldBe true
            }
        }

        test("opens after a stop at any point of the move") {
            scoped { scope ->
                repeat(LAST_CALL) { calls ->
                    val power = Power()
                    val studio = Studio(keychain = FirstFormat.keychain(power), power = power)
                    studio.keepFirstFormat(scope)
                    val application = studio.application(scope)
                    power.failAfter(calls)
                    val _ = application.start()
                    val _ = application.stop()
                    if (calls == LAST_CALL - 1) power.isOff shouldBe false
                    power.restore()
                    studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe FirstFormat.TEXT }
                }
            }
        }

        test("behind a passphrase opens as well") {
            scoped { scope ->
                val prompt = ScriptedPrompt(FirstFormat.PASSPHRASE, FirstFormat.PASSPHRASE)
                val studio = Studio(MemoryKeychain(KeychainFailure.Absent), prompt)
                studio.write(scope, VAULT_PATH, FirstFormat.passphraseVault)
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe FirstFormat.TEXT
                    vault.put("a")
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }

        test("that the keychain does not know is told apart from one whose key is gone") {
            scoped { scope ->
                val elsewhere = Studio()
                elsewhere.keepFirstFormat(scope)
                elsewhere.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.KeyUnknown }
                val keychain = FirstFormat.keychain()
                val key = keychain.kept.keys.first { entry -> entry.account == "vault-key" }
                val _ = keychain.kept.remove(key)
                val studio = Studio(keychain)
                studio.keepFirstFormat(scope)
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.KeyLost }
            }
        }

        test("whose file is gone is missed") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Vanished }
            }
        }
    }
})
