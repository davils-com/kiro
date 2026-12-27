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
import com.davils.kiro.application.addon.secret.fixture.Database
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.PASSWORD
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.SecretText
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

private const val KEY: String = "vault-key"

private const val REVISION: String = "vault-revision"

private const val VAULTS: String = "vaults"

private val Token: SecretName = SecretName("api/token")

private suspend fun SecretVault.described(): List<SecretDescription> {
    val found = list()
    return found.getOrNull().orEmpty()
}

class SecretVaultTest : FunSpec({
    context("a vault behind a keychain") {
        test("keeps a secret over a restart and destroys what it lent") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.protection shouldBe Protection.Keychain
                    vault.state.value shouldBe VaultState.Open
                    vault.text().failureOrNull() shouldBe SecretFailure.NotFound
                    vault.put(PASSWORD)
                }
                studio.opened(scope) { vault ->
                    val lent = mutableListOf<SecretText>()
                    vault.read(Database) { secret -> lent += secret }.failureOrNull() shouldBe null
                    lent.single().isDestroyed shouldBe true
                    vault.text().getOrNull() shouldBe PASSWORD
                }
                studio.logging.messages shouldContain "The vault opened"
            }
        }

        test("counts the versions and describes secrets without their values") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    vault.put("a")
                    vault.put("b")
                    vault.put(text = "t", name = Token)
                    val found = vault.described()
                    found.map { description -> description.name to description.version } shouldBe
                        listOf(Token to 1L, Database to 2L)
                    vault.text().getOrNull() shouldBe "b"
                    vault.delete(Database).getOrNull() shouldBe true
                    vault.delete(Database).getOrNull() shouldBe false
                    vault.text().failureOrNull() shouldBe SecretFailure.NotFound
                    vault.described().size shouldBe 1
                }
            }
        }

        test("holds bytes that are no text") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    val bytes = byteArrayOf(-1, 0, 1)
                    vault.write(Token, SecretBytes.copyOf(bytes)).failureOrNull() shouldBe null
                    vault.text(Token).failureOrNull() shouldBe SecretFailure.NotText
                    val found = vault.readBytes(Token) { secret -> secret.reveal { array -> array.copyOf() } }
                    found.getOrNull() shouldBe bytes
                    val large = SecretBytes.copyOf(ByteArray(Limits.MAX_SECRET_BYTES + 1))
                    vault.write(Token, large).failureOrNull() shouldBe SecretFailure.TooLarge
                }
            }
        }

        test("does not lend a secret that has ended") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    val now = Clock.System.now()
                    vault.write(Database, SecretText.of("a"), expiresAt = now - 1.days).failureOrNull() shouldBe null
                    vault.text().failureOrNull() shouldBe SecretFailure.Expired
                    vault.write(Database, SecretText.of("b"), expiresAt = now + 1.hours).failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "b"
                }
            }
        }

        test("may be used by the block it lends a secret to") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    vault.put("a")
                    val copied = vault.read(Database) { secret -> vault.write(Token, secret).failureOrNull() }
                    copied.getOrNull() shouldBe null
                    vault.text(Token).getOrNull() shouldBe "a"
                }
            }
        }
    }

    context("the lock") {
        test("takes the keys out of the memory, and the next access brings them back") {
            scoped { scope ->
                Studio().opened(scope) { vault ->
                    vault.put("a")
                    vault.lock()
                    vault.state.value shouldBe VaultState.Locked
                    vault.text().getOrNull() shouldBe "a"
                    vault.state.value shouldBe VaultState.Open
                }
            }
        }

        test("closes by itself after a time without an access") {
            scoped { scope ->
                Studio().opened(scope, { lockAfter = 1.seconds }) { vault ->
                    vault.put("a")
                    vault.state.first { state -> state == VaultState.Locked }
                    vault.unlock().failureOrNull() shouldBe null
                    vault.state.value shouldBe VaultState.Open
                }
            }
        }

        test("stays closed once the application stopped") {
            scoped { scope ->
                val application = Studio().started(scope)
                val vault = application.vault
                application.stop().isClean shouldBe true
                vault.state.value shouldBe VaultState.Locked
                vault.text().failureOrNull() shouldBe SecretFailure.Closed
                vault.maintenance.reset().failureOrNull() shouldBe SecretFailure.Closed
            }
        }

        test("can stay closed at the start") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope, { isOpenedAtStart = false }) { vault ->
                    studio.keychain.kept.isEmpty() shouldBe true
                    vault.state.value shouldBe VaultState.Locked
                    vault.protection shouldBe null
                    vault.put("a")
                }
            }
        }
    }

    context("a keychain that does not help") {
        test("is told and never replaced by a passphrase") {
            scoped { scope ->
                val expected = mapOf(
                    KeychainFailure.Locked to SecretFailure.Locked,
                    KeychainFailure.Denied to SecretFailure.Denied,
                    KeychainFailure.Unavailable to SecretFailure.Unavailable,
                )
                expected.forEach { [failure, told] ->
                    val studio = Studio(MemoryKeychain(failure))
                    val application = studio.started(scope)
                    application.vault.state.value shouldBe VaultState.Unusable(told)
                    application.vault.text().failureOrNull() shouldBe told
                    application.host.health().status shouldBe HealthStatus.Down
                    studio.keychain.failure = null
                    application.vault.put("a")
                    application.host.health().status shouldBe HealthStatus.Up
                    val _ = application.stop()
                }
            }
        }

        test("that lost the key makes the vault unreadable until it is reset") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.keychain.kept.clear()
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.KeyLost
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.list().getOrNull() shouldBe emptyList()
                    vault.put("b")
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "b" }
            }
        }
    }

    context("the keys") {
        test("are replaced and every secret is encrypted again") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    vault.put(text = "t", name = Token)
                    val before = studio.keychain.valueOf(KEY)
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                    (studio.keychain.valueOf(KEY) == before) shouldBe false
                    vault.text().getOrNull() shouldBe "a"
                    vault.maintenance.changePassphrase().failureOrNull() shouldBe SecretFailure.Refused
                }
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.text(Token).getOrNull() shouldBe "t"
                }
                studio.keychain.names shouldBe setOf(KEY, REVISION, VAULTS)
            }
        }

        test("survive a stop between the file and the keychain") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    studio.keychain.refused = KEY
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                    studio.keychain.refused = null
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                studio.keychain.names shouldBe setOf(KEY, REVISION, VAULTS)
                studio.logging.messages shouldContain
                    "The keychain did not take the revision of the vault and is told again the next time"
            }
        }
    }
})
