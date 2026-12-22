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

import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

private const val KEY: String = "vault-key"

private const val NEXT: String = "vault-key-next"

private const val FORGOTTEN: String =
    "The keychain did not take the revision of the vault and is told again the next time"

class RevisionTest : FunSpec({
    context("the revision the keychain knows") {
        test("follows every change after the keys were created or replaced") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                    vault.put("old")
                    val old = studio.file(scope)
                    vault.put("new")
                    vault.lock()
                    studio.write(scope, VAULT_PATH, old)

                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                }
                studio.logging.messages shouldNotContain FORGOTTEN
            }
        }

        test("refuses no vault that another process changed while this one opened it") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                studio.opened(scope) { vault -> vault.put("the new one") }
                val new = studio.file(scope)
                studio.write(scope, VAULT_PATH, old)
                studio.keychain.onAccess = { account ->
                    if (account == KEY) studio.write(scope, VAULT_PATH, new)
                }

                studio.opened(scope) { vault ->
                    vault.state.value shouldBe VaultState.Open
                    vault.text().getOrNull() shouldBe "the new one"
                }
            }
        }
    }

    context("a key that waits for its place") {
        test("is not lost when the keys are replaced again and the disk fails") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    studio.keychain.refused = KEY
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                    studio.keychain.refused = null
                    studio.keychain.onAccess = { account -> if (account == NEXT) studio.breakDisk(isBroken = true) }
                    vault.maintenance.rotate().failureOrNull() shouldBe SecretFailure.Unavailable
                    studio.keychain.onAccess = {}
                    studio.breakDisk(isBroken = false)
                }

                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }
})
