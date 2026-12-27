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
import com.davils.kiro.application.addon.secret.fixture.MARK_PATH
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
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
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.bytestring.ByteString

private const val READS: Int = 3

private const val UNUSABLE: String = "The vault cannot be opened"

private fun recordsOf(studio: Studio): Int = studio.logging.messages.count { message -> message == UNUSABLE }

class MaintenanceTest : FunSpec({
    context("a change that has to be recorded") {
        test("leaves every secret when a reset cannot be recorded") {
            scoped { scope ->
                val failing = MutableStateFlow(false)
                val studio = Studio()
                val application = studio.started(scope) {
                    audit {
                        isRequired = true
                        sink { _ -> check(!failing.value) }
                    }
                }
                application.vault.put("a")
                failing.value = true
                val maintenance = application.vault.maintenance
                maintenance.reset().failureOrNull() shouldBe SecretFailure.AuditUnavailable
                failing.value = false
                application.vault.text().getOrNull() shouldBe "a"
                val _ = application.stop()
            }
        }

        test("leaves a restored vault refused when it cannot be recorded that it is accepted") {
            scoped { scope ->
                val failing = MutableStateFlow(false)
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                studio.opened(scope) { vault -> vault.put("new") }
                studio.write(scope, VAULT_PATH, old)
                val application = studio.started(scope) {
                    audit {
                        isRequired = true
                        sink { _ -> check(!failing.value) }
                    }
                }
                failing.value = true
                val maintenance = application.vault.maintenance
                maintenance.acceptRestored().failureOrNull() shouldBe SecretFailure.AuditUnavailable
                application.vault.state.value shouldBe VaultState.Unusable(SecretFailure.Rollback)
                studio.file(scope) shouldBe old
                failing.value = false
                application.vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                maintenance.acceptRestored().failureOrNull() shouldBe null
                application.vault.text().getOrNull() shouldBe "old"
                val _ = application.stop()
            }
        }

        test("goes on with a sound trail when a whole backup came back and was accepted") {
            scoped { scope ->
                val studio = Studio()
                val paths = listOf(VAULT_PATH, AUDIT_PATH, MARK_PATH)
                studio.opened(scope) { vault -> vault.put("old") }
                val backup = paths.associateWith { path -> checkNotNull(studio.read(scope, path)) }
                studio.opened(scope) { vault -> vault.put("new") }
                backup.forEach { [path, bytes] -> studio.write(scope, path, bytes) }
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.isAuditIntact() shouldBe true
                }
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "old"
                    vault.isAuditIntact() shouldBe true
                }
            }
        }

        test("keeps the old vault when nobody can be asked for the passphrase of the new one") {
            scoped { scope ->
                val studio = Studio(MemoryKeychain(KeychainFailure.Absent))
                val file = ByteString(ByteArray(size = 3))
                studio.write(scope, VAULT_PATH, file)
                studio.opened(scope) { vault ->
                    vault.maintenance.reset().failureOrNull() shouldBe SecretFailure.NoPrompt
                }
                studio.file(scope) shouldBe file
                studio.textOf(scope, AUDIT_PATH) shouldNotContain "vault.reset vault Succeeded"
            }
        }
    }

    context("an open vault whose file") {
        test("is damaged, gone or an old one is told once, and works again with the right one") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                val application = studio.started(scope)
                val vault = application.vault
                vault.put("the new one")
                val sound = studio.file(scope)
                val broken = ByteString(ByteArray(size = 3))
                val changes: Map<SecretFailure, suspend () -> Unit> = mapOf(
                    SecretFailure.Rollback to { studio.write(scope, VAULT_PATH, old) },
                    SecretFailure.Damaged to { studio.write(scope, VAULT_PATH, broken) },
                    SecretFailure.Vanished to { studio.delete(scope, VAULT_PATH) },
                )
                changes.forEach { [failure, change] ->
                    val before = recordsOf(studio)
                    change()
                    repeat(READS) { vault.text().failureOrNull() shouldBe failure }
                    vault.state.value shouldBe VaultState.Unusable(failure)
                    application.host.health().status shouldBe HealthStatus.Down
                    recordsOf(studio) shouldBe before + 1
                    studio.write(scope, VAULT_PATH, sound)
                    vault.text().getOrNull() shouldBe "the new one"
                    vault.state.value shouldBe VaultState.Open
                    application.host.health().status shouldBe HealthStatus.Up
                }
                val _ = application.stop()
            }
        }
    }

    context("a keychain that does not take the revision") {
        test("degrades the health until it does") {
            scoped { scope ->
                val studio = Studio()
                val application = studio.started(scope)
                studio.keychain.refused = "vault-revision"
                application.vault.put("a")
                application.host.health().status shouldBe HealthStatus.Degraded
                studio.keychain.refused = null
                application.vault.put("b")
                application.host.health().status shouldBe HealthStatus.Up
                val _ = application.stop()
                studio.logging.messages shouldNotContain UNUSABLE
            }
        }
    }
})
