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

import com.davils.kiro.application.addon.secret.fixture.MARK_PATH
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val STABLE: String = "stable"

private const val RENAMED: String = "atelier"

private const val DISAGREED: String =
    "The file of the former vault and the mark beside it name different vaults, so no key was deleted"

class InstallationsTest : FunSpec({
    context("two installations of an application with a storage of their own") {
        test("open their vaults on their own, and a reset of one leaves the other") {
            scoped { scope ->
                val keychain = MemoryKeychain()
                val stable = Studio(keychain)
                val preview = Studio(keychain)
                stable.opened(scope) { vault -> vault.put(STABLE) }
                preview.opened(scope) { vault ->
                    vault.state.value shouldBe VaultState.Open
                    vault.put("preview")
                }
                stable.opened(scope) { vault -> vault.text().getOrNull() shouldBe STABLE }
                preview.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "preview"
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.put("again")
                }
                stable.opened(scope) { vault -> vault.text().getOrNull() shouldBe STABLE }
                preview.opened(scope) { vault -> vault.text().getOrNull() shouldBe "again" }
            }
        }
    }

    context("an application that got another name and kept its files") {
        test("opens its vault") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.renamed(RENAMED).opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                }
                studio.renamed(RENAMED).opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }

    context("a copy of the files under another name") {
        test("opens on its own and leaves the original its keys, even after new keys and a reset") {
            scoped { scope ->
                val keychain = MemoryKeychain()
                val original = Studio(keychain)
                original.opened(scope) { vault -> vault.put(STABLE) }
                val copy = Studio(keychain = keychain, name = RENAMED)
                listOf(VAULT_PATH, MARK_PATH).forEach { path ->
                    copy.write(scope, path, checkNotNull(original.read(scope, path)))
                }
                copy.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe STABLE
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                }
                original.opened(scope) { vault -> vault.text().getOrNull() shouldBe STABLE }
                copy.opened(scope) { vault -> vault.maintenance.reset().failureOrNull() shouldBe null }
                original.opened(scope) { vault -> vault.text().getOrNull() shouldBe STABLE }
            }
        }
    }

    context("a vault whose file belongs to another installation") {
        test("deletes no key with a reset, neither its own nor the one of the other") {
            scoped { scope ->
                val keychain = MemoryKeychain()
                val studio = Studio(keychain)
                val other = Studio(keychain)
                studio.opened(scope) { vault -> vault.put("a") }
                other.opened(scope) { vault -> vault.put("b") }
                val own = studio.file(scope)
                studio.write(scope, VAULT_PATH, other.file(scope))
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.reset().failureOrNull() shouldBe null
                }
                studio.logging.messages shouldContain DISAGREED
                other.opened(scope) { vault -> vault.text().getOrNull() shouldBe "b" }
                studio.write(scope, VAULT_PATH, own)
                studio.delete(scope, MARK_PATH)
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }

    context("a vault that began anew") {
        test("does not bring the old secrets back with the old file") {
            scoped { scope ->
                val studio = Studio(prompt = ScriptedPrompt())
                studio.opened(scope) { vault -> vault.put("a") }
                val old = studio.file(scope)
                studio.opened(scope) { vault -> vault.maintenance.reset().failureOrNull() shouldBe null }
                studio.write(scope, VAULT_PATH, old)
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe null
                    vault.maintenance.acceptRestored().getOrNull() shouldBe null
                }
            }
        }
    }
})
