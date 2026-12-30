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
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.isAuditIntact
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.Application
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val WAITING: String =
    "The keychain has not answered yet; the start goes on, and the vault opens as soon as it does"

private val locked: VaultState = VaultState.Unusable(SecretFailure.Locked)

private suspend fun waiting(studio: Studio, scope: CoroutineScope): Application = studio.started(
    scope = scope,
    more = { timeouts { start = 5.seconds } },
    describe = { openWithin = 100.milliseconds },
)

private fun CoroutineScope.textOnceOpen(
    vault: SecretVault,
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
): Deferred<Outcome<String, SecretFailure>> = async(dispatcher) {
    val _ = vault.state.first { state -> state == VaultState.Open }
    vault.text()
}

class WaitingKeychainTest : FunSpec({
    context("a keychain that waits for the user") {
        test("does not hold up the start, and the vault opens when the user answers") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val gate = CompletableDeferred<Unit>()
                studio.keychain.onAccess = { gate.await() }
                val application = waiting(studio, scope)
                application.vault.state.value shouldBe locked
                application.host.health().status shouldBe HealthStatus.Down
                studio.logging.messages shouldContain WAITING
                val _ = gate.complete(Unit)
                val _ = withTimeout(10.seconds) { application.vault.state.first { state -> state == VaultState.Open } }
                application.host.health().status shouldBe HealthStatus.Up
                application.vault.text().getOrNull() shouldBe "a"
                application.stop().isClean shouldBe true
            }
        }

        test("answers from the moment the vault is open") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val gate = CompletableDeferred<Unit>()
                studio.keychain.onAccess = { gate.await() }
                val application = waiting(studio, scope)
                val vault = application.vault
                val answer = scope.textOnceOpen(vault)
                val _ = gate.complete(Unit)
                withTimeout(10.seconds) { answer.await() }.getOrNull() shouldBe "a"
                application.stop().isClean shouldBe true
            }
        }

        test("holds up nobody who asks for a secret meanwhile") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val gate = CompletableDeferred<Unit>()
                studio.keychain.onAccess = { gate.await() }
                val application = waiting(studio, scope)
                val vault = application.vault
                withTimeout(2.seconds) {
                    vault.text().failureOrNull() shouldBe SecretFailure.Locked
                    vault.maintenance.rotate().failureOrNull() shouldBe SecretFailure.Locked
                }
                val _ = gate.complete(Unit)
                vault.unlock().failureOrNull() shouldBe null
                vault.text().getOrNull() shouldBe "a"
                application.stop().isClean shouldBe true
            }
        }

        test("does not keep the keys in memory after the lock") {
            scoped { scope ->
                val studio = Studio()
                val application = studio.started(scope)
                application.vault.put("a")
                val gate = CompletableDeferred<Unit>()
                studio.keychain.onAccess = { gate.await() }
                val locking = scope.launch { application.vault.lock() }
                val _ = withTimeout(10.seconds) { application.vault.state.first { state -> state != VaultState.Open } }
                application.vault.state.value shouldBe VaultState.Locked
                val _ = gate.complete(Unit)
                locking.join()
                val _ = application.stop()
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.isAuditIntact() shouldBe true
                }
            }
        }

        test("does not hold up the stop") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val gate = CompletableDeferred<Unit>()
                studio.keychain.onAccess = { gate.await() }
                val application = waiting(studio, scope)
                application.stop().isClean shouldBe true
                val _ = gate.complete(Unit)
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }

    context("a keychain of which a part is locked") {
        test("does not make the key count as lost") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val kept = studio.keychain.kept.toMap()
                studio.keychain.kept.clear()
                studio.keychain.isPartlyLocked = true
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Locked }
                studio.keychain.isPartlyLocked = false
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.KeyLost }
                studio.keychain.kept += kept
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }

    context("a keychain that is not there any more") {
        test("keeps the vault from a reset until the application says so") {
            scoped { scope ->
                val prompt = ScriptedPrompt()
                val studio = Studio(prompt = prompt)
                studio.opened(scope) { vault -> vault.put("a") }
                studio.keychain.failure = KeychainFailure.Absent
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Unavailable
                    vault.maintenance.reset().failureOrNull() shouldBe SecretFailure.Unavailable
                }
                studio.keychain.failure = null
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }

                studio.keychain.failure = KeychainFailure.Absent
                val passphrase = "correct horse battery"
                repeat(2) { prompt.add(passphrase) }
                studio.opened(scope) { vault ->
                    vault.maintenance.resetWithoutKeychain().failureOrNull() shouldBe null
                    vault.protection shouldBe Protection.Passphrase
                    vault.put("b")
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "b" }
                studio.keychain.failure = null
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Refused
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.protection shouldBe Protection.Keychain
                    vault.put("c")
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "c" }
            }
        }
    }

    context("a keychain that is there from the start of a reset") {
        test("forgets the keys of the former vault") {
            scoped { scope ->
                val studio = Studio(MemoryKeychain())
                studio.opened(scope) { vault ->
                    vault.put("a")
                    vault.maintenance.reset().failureOrNull() shouldBe null
                }
                studio.keychain.kept.size shouldBe studio.keychain.names.size
            }
        }
    }
})
