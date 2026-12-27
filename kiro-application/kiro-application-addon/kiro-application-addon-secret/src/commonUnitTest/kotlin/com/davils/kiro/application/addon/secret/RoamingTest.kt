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
import com.davils.kiro.application.addon.secret.fixture.FirstFormat
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.Power
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val LOCAL_PATH: String = "state://secrets/vault.krypt"

private const val UNMOVED: String =
    "The vault could not move to the storage of this computer and stays in the profile until the next time"

private const val LAST_CALL: Int = 160

class RoamingTest : FunSpec({
    context("a system whose data moves with the profile while its keychain stays") {
        test("keeps a vault behind the keychain on this computer") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.write(scope, VAULT_PATH, FirstFormat.vault)
                val roaming = studio.roaming()
                roaming.opened(scope) { vault -> vault.text().getOrNull() shouldBe FirstFormat.TEXT }
                studio.read(scope, VAULT_PATH) shouldBe null
                (studio.read(scope, LOCAL_PATH) == null) shouldBe false
                roaming.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe FirstFormat.TEXT
                    vault.put("a")
                }
                roaming.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }

        test("leaves the vault of another computer where it is until the application resets it") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.write(scope, VAULT_PATH, FirstFormat.vault)
                val elsewhere = Studio()
                elsewhere.write(scope, VAULT_PATH, FirstFormat.vault)
                elsewhere.roaming().opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.KeyUnknown
                }
                elsewhere.file(scope) shouldBe FirstFormat.vault
                elsewhere.roaming().opened(scope) { vault ->
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.put("b")
                }
                elsewhere.file(scope) shouldBe FirstFormat.vault
                elsewhere.roaming().opened(scope) { vault -> vault.text().getOrNull() shouldBe "b" }
            }
        }

        test("opens a vault that cannot move yet, tells it, and moves it as soon as it can") {
            scoped { scope ->
                val studio = Studio(FirstFormat.keychain())
                studio.write(scope, VAULT_PATH, FirstFormat.vault)
                studio.fillDisk(isFull = true, scheme = "state")
                val roaming = studio.roaming()
                val application = roaming.started(scope)
                application.vault.text().getOrNull() shouldBe FirstFormat.TEXT
                application.host.health().status shouldBe HealthStatus.Degraded
                roaming.logging.messages shouldContain UNMOVED
                val _ = application.stop()
                studio.fillDisk(isFull = false, scheme = "state")
                roaming.opened(scope) { vault -> vault.text().getOrNull() shouldBe FirstFormat.TEXT }
                studio.read(scope, VAULT_PATH) shouldBe null
            }
        }

        test("leaves a vault behind a passphrase where it moves along") {
            scoped { scope ->
                val prompt = ScriptedPrompt(FirstFormat.PASSPHRASE)
                val studio = Studio(MemoryKeychain(KeychainFailure.Absent), prompt)
                studio.write(scope, VAULT_PATH, FirstFormat.passphraseVault)
                studio.roaming().opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe FirstFormat.TEXT
                    vault.put("a")
                }
                studio.read(scope, LOCAL_PATH) shouldBe null
            }
        }

        test("opens the vault after a stop at any point of the move") {
            scoped { scope ->
                repeat(LAST_CALL) { calls ->
                    val power = Power()
                    val studio = Studio(keychain = FirstFormat.keychain(power), power = power).roaming()
                    studio.write(scope, VAULT_PATH, FirstFormat.vault)
                    val application = studio.application(scope)
                    power.failAfter(calls)
                    val _ = application.start()
                    val _ = application.stop()
                    if (calls == LAST_CALL - 1) power.isOff shouldBe false
                    power.restore()
                    withClue("after $calls calls") {
                        studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe FirstFormat.TEXT }
                        studio.read(scope, VAULT_PATH) shouldBe null
                    }
                }
            }
        }
    }
})
