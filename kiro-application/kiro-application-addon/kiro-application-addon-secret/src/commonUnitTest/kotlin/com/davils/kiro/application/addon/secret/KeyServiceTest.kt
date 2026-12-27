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
import com.davils.kiro.application.addon.secret.fixture.MARK_PATH
import com.davils.kiro.application.addon.secret.fixture.MemoryLedger
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.keyset.kms.LocalKms
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.primitive.key.SecretKey
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val WITHOUT_LEDGER: String =
    "Nothing beside the file remembers the revision of the vault, so an old file is not noticed"

private fun serviceOf(): KeyManagementService {
    val key = SecretKey.of(SecretBytes.adopt(ByteArray(size = 32) { 1 }))
    return LocalKms(crypto = Crypto(), key = key, keyUri = "hsm://a")
}

private fun remembered(ledger: MemoryLedger): SecretsBuilder.() -> Unit = {
    keychain = null
    keyService(serviceOf(), ledger)
}

private const val VAULTS: Int = 3

class KeyServiceTest : FunSpec({
    context("a vault behind a key service without a ledger") {
        test("says that an old file is not noticed, and misses a deleted one") {
            scoped { scope ->
                val studio = Studio()
                val describe: SecretsBuilder.() -> Unit = {
                    keychain = null
                    keyService(serviceOf())
                }
                val application = studio.started(scope, describe = describe)
                application.vault.put("a")
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
                studio.logging.messages shouldContain WITHOUT_LEDGER
                studio.delete(scope, VAULT_PATH)
                studio.opened(scope, describe) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Vanished
                }
            }
        }
    }

    context("a vault behind a key service with a ledger") {
        test("refuses an old file until the application accepts it") {
            scoped { scope ->
                val studio = Studio()
                val describe = remembered(MemoryLedger())
                studio.opened(scope, describe) { vault -> vault.put("old") }
                val old = studio.file(scope)
                val application = studio.started(scope, describe = describe)
                application.vault.put("new")
                application.host.health().status shouldBe HealthStatus.Up
                val _ = application.stop()
                (WITHOUT_LEDGER in studio.logging.messages) shouldBe false
                studio.write(scope, VAULT_PATH, old)
                studio.opened(scope, describe) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "old"
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                }
                studio.opened(scope, describe) { vault -> vault.text().getOrNull() shouldBe "old" }
                studio.write(scope, VAULT_PATH, old)
                studio.opened(scope, describe) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                }
            }
        }

        test("goes on under another name and after a reset") {
            scoped { scope ->
                val ledger = MemoryLedger()
                val studio = Studio()
                studio.opened(scope, remembered(ledger)) { vault -> vault.put("a") }
                val old = studio.file(scope)
                studio.opened(scope, remembered(ledger)) { vault -> vault.put("b") }
                val renamed = studio.renamed("atelier")
                renamed.write(scope, VAULT_PATH, old)
                renamed.opened(scope, remembered(ledger)) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.put("c")
                }
                renamed.opened(scope, remembered(ledger)) { vault -> vault.text().getOrNull() shouldBe "c" }
                ledger.kept.size shouldBe VAULTS
            }
        }

        test("closes the file of the former vault for good with a reset") {
            scoped { scope ->
                val ledger = MemoryLedger()
                val studio = Studio()
                studio.opened(scope, remembered(ledger)) { vault -> vault.put("a") }
                val old = studio.file(scope)
                studio.opened(scope, remembered(ledger)) { vault ->
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.put("b")
                }
                studio.write(scope, VAULT_PATH, old)
                studio.delete(scope, MARK_PATH)
                studio.opened(scope, remembered(ledger)) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.KeyLost
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe SecretFailure.KeyLost
                }
            }
        }

        test("cannot be used while the ledger does not answer, and survives one that is overtaken") {
            scoped { scope ->
                val ledger = MemoryLedger()
                val studio = Studio()
                studio.opened(scope, remembered(ledger)) { vault -> vault.put("a") }
                ledger.isBroken = true
                studio.opened(scope, remembered(ledger)) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Unavailable
                }
                ledger.isBroken = false
                ledger.refusals = 2
                studio.opened(scope, remembered(ledger)) { vault -> vault.put("b") }
                studio.opened(scope, remembered(ledger)) { vault -> vault.text().getOrNull() shouldBe "b" }
            }
        }
    }
})
