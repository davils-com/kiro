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

import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.fixture.AUDIT_PATH
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.PASSWORD
import com.davils.kiro.application.addon.secret.fixture.RecordingLogging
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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.io.bytestring.ByteString

private val refusals: List<SecretFailure> = listOf(
    SecretFailure.Damaged,
    SecretFailure.Refused,
    SecretFailure.KeyLost,
    SecretFailure.KeyUnknown,
    SecretFailure.Rollback,
)

private const val GOOD: String = "correct horse battery"

private const val DISCARDED: String = "discarded"

private const val FLIPPED: Int = 0x01

private fun ByteString.flipped(index: Int): ByteString {
    val bytes = toByteArray()
    bytes[index] = (bytes[index].toInt() xor FLIPPED).toByte()
    return ByteString(bytes)
}

class AttackTest : FunSpec({
    context("the file of the vault") {
        test("is refused when any of its bytes was changed") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put(PASSWORD) }
                val sound = studio.file(scope)
                val application = studio.started(scope)
                val vault = application.vault
                for (index in 0 until sound.size) {
                    vault.lock()
                    studio.write(scope, VAULT_PATH, sound.flipped(index))
                    refusals shouldContain vault.text().failureOrNull()
                }
                studio.write(scope, VAULT_PATH, sound)
                vault.text().getOrNull() shouldBe PASSWORD
                val _ = application.stop()
            }
        }

        test("is refused when it was cut off, has more at its end or claims a length it does not have") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put(PASSWORD) }
                val sound = studio.file(scope).toByteArray()
                val broken = listOf(
                    ByteArray(0),
                    sound.copyOf(1),
                    sound.copyOf(sound.size / 2),
                    sound.copyOf(sound.size - 1),
                    sound + 0,
                    sound.copyOf(21) + ByteArray(size = 8) { -1 },
                )
                broken.forEach { bytes ->
                    studio.write(scope, VAULT_PATH, ByteString(bytes))
                    studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Damaged }
                }
            }
        }

        test("is refused when it is an old one, unless the user restored it on purpose") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                studio.opened(scope) { vault -> vault.put("new") }
                val new = studio.file(scope)
                studio.write(scope, VAULT_PATH, old)
                studio.opened(scope) { vault ->
                    vault.state.value shouldBe VaultState.Unusable(SecretFailure.Rollback)
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "old"
                }
                studio.write(scope, VAULT_PATH, new)
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Rollback }
            }
        }

        test("does not take a value of the discarded state after a restore") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                studio.opened(scope) { vault -> vault.put(DISCARDED) }
                val discarded = VaultDocument.read(studio.file(scope))
                studio.write(scope, VAULT_PATH, old)
                studio.opened(scope) { vault ->
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.put("again")
                }
                val current = VaultDocument.read(studio.file(scope))
                val mixed = VaultDocument(
                    header = current.header,
                    keyset = current.keyset,
                    directory = current.directory,
                    values = mapOf(current.values.keys.single() to discarded.values.values.single()),
                )
                studio.write(scope, VAULT_PATH, mixed.encoded())
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Damaged }
            }
        }

        test("is noticed when it is replaced while the vault is open") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("old") }
                val old = studio.file(scope)
                studio.opened(scope) { vault ->
                    vault.put("much longer than the old one")
                    studio.write(scope, VAULT_PATH, old)
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                }
            }
        }

        test("is missed when it was deleted, and an empty vault does not take its place") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.delete(scope, VAULT_PATH)
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Vanished }
                studio.opened(scope) { vault -> vault.maintenance.reset().failureOrNull() shouldBe null }
            }
        }

        test("with a weaker protection does not take the place of the one the keychain knows") {
            scoped { scope ->
                val weak = Studio(MemoryKeychain(KeychainFailure.Absent), ScriptedPrompt(GOOD))
                weak.opened(scope) { vault -> vault.put("planted") }
                val studio = Studio(prompt = ScriptedPrompt(GOOD))
                studio.opened(scope) { vault -> vault.put("a") }
                studio.write(scope, VAULT_PATH, weak.file(scope))
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Refused }
            }
        }

        test("of another vault is refused") {
            scoped { scope ->
                val studio = Studio()
                val other = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                other.opened(scope) { vault -> vault.put("b") }
                studio.write(scope, VAULT_PATH, other.file(scope))
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.KeyUnknown }
            }
        }
    }

    context("a secret") {
        test("shows up nowhere but in the block it is lent to") {
            scoped { scope ->
                val studio = Studio()
                val told = mutableListOf<String>()
                val application = studio.started(scope)
                val vault = application.vault
                vault.put(PASSWORD)
                vault.put(text = PASSWORD, name = SecretName("other"))
                vault.text().getOrNull() shouldBe PASSWORD
                vault.maintenance.rotate().failureOrNull() shouldBe null
                told += "$vault ${vault.state.value} ${vault.list()} ${application.host}"
                val _ = application.stop()
                told += studio.textOf(scope, VAULT_PATH)
                told += studio.textOf(scope, AUDIT_PATH)
                told += recordsOf(studio.logging)
                told.forEach { text ->
                    text shouldNotContain PASSWORD
                    text shouldNotContain "hunter2"
                }
                val file = studio.textOf(scope, VAULT_PATH)
                file shouldNotContain "other"
            }
        }
    }
})

private fun recordsOf(logging: RecordingLogging): List<String> =
    logging.logger.records.map { record -> "${record.message} ${record.fields}" }
