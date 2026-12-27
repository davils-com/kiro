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
import com.davils.kiro.application.addon.secret.fixture.Power
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.isAuditIntact
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretText
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope

private const val LAST_CALL: Int = 160

private val id: Regex = Regex("[0-9a-f]{32}$")

private fun clueOf(calls: Int): String = "after $calls calls"

private fun ownOf(studio: Studio): Set<KeychainEntry> {
    val entries = studio.keychain.kept.keys
    return entries.filterTo(mutableSetOf()) { entry -> id.containsMatchIn(entry.account) }
}

private val changes: Map<String, suspend (SecretVault) -> Unit> = mapOf(
    "a write" to { vault -> val _ = vault.write(name = SecretName("database/password"), secret = SecretText.of("b")) },
    "new keys" to { vault -> val _ = vault.maintenance.rotate() },
    "a reset" to { vault -> val _ = vault.maintenance.reset() },
    "the lock" to { vault -> vault.lock() },
)

private val left: Map<String, List<String?>> = mapOf(
    "a write" to listOf("a", "b"),
    "new keys" to listOf("a"),
    "a reset" to listOf("a", null),
    "the lock" to listOf("a"),
)

private suspend fun stopped(scope: CoroutineScope, calls: Int, change: suspend (SecretVault) -> Unit): Studio {
    val power = Power()
    val studio = Studio(keychain = MemoryKeychain(power = power), power = power)
    val application = studio.started(scope)
    application.vault.put("a")
    power.failAfter(calls)
    change(application.vault)
    val _ = application.stop()
    if (calls == LAST_CALL - 1) power.isOff shouldBe false
    power.restore()
    return studio
}

class StopTest : FunSpec({
    context("a stop at any point of") {
        changes.forEach { [name, change] ->
            test("$name leaves a vault that opens") {
                scoped { scope ->
                    repeat(LAST_CALL) { calls ->
                        val studio = stopped(scope, calls, change)
                        withClue(clueOf(calls)) {
                            studio.opened(scope) { vault ->
                                vault.state.value shouldBe VaultState.Open
                                left.getValue(name) shouldContain vault.text().getOrNull()
                                vault.isAuditIntact() shouldBe true
                                vault.put("c")
                            }
                            studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "c" }
                        }
                    }
                }
            }
        }

        test("a reset leaves no key of the former vault after the next start") {
            scoped { scope ->
                repeat(LAST_CALL) { calls ->
                    val power = Power()
                    val studio = Studio(keychain = MemoryKeychain(power = power), power = power)
                    val application = studio.started(scope)
                    application.vault.put("a")
                    val former = ownOf(studio)
                    power.failAfter(calls)
                    val _ = application.vault.maintenance.reset()
                    val _ = application.stop()
                    power.restore()
                    withClue(clueOf(calls)) {
                        val text = studio.opened(scope) { vault -> vault.text().getOrNull() }
                        val left = ownOf(studio).intersect(former)
                        (left.isEmpty() || text == "a") shouldBe true
                    }
                }
            }
        }

        test("the first start leaves nothing or a vault that opens") {
            scoped { scope ->
                repeat(LAST_CALL) { calls ->
                    val power = Power()
                    val studio = Studio(keychain = MemoryKeychain(power = power), power = power)
                    val application = studio.application(scope)
                    power.failAfter(calls)
                    val _ = application.start()
                    val _ = application.stop()
                    if (calls == LAST_CALL - 1) power.isOff shouldBe false
                    power.restore()
                    withClue(clueOf(calls)) {
                        studio.opened(scope) { vault -> vault.put("a") }
                        studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                    }
                }
            }
        }
    }
})
