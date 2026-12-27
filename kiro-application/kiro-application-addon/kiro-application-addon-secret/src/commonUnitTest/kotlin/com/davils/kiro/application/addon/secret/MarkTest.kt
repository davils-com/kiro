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
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val CROWDED: String =
    "The keychain knows another vault under this name, and a new one begins, because none was here before"

private const val CREATED: String =
    "A new vault began, because none was here; if this application kept secrets before, its storage was deleted"

class MarkTest : FunSpec({
    context("the mark beside the vault") {
        test("is written again when it cannot be read, and tells that there was a vault even then") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val sound = studio.read(scope, MARK_PATH)
                val broken = listOf(ByteString(), ByteString(ByteArray(size = 9)), ByteString(ByteArray(size = 1_000)))
                broken.forEach { bytes ->
                    studio.write(scope, MARK_PATH, bytes)
                    studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                    studio.read(scope, MARK_PATH) shouldBe sound
                }
                studio.write(scope, MARK_PATH, broken.last())
                studio.delete(scope, VAULT_PATH)
                studio.opened(scope) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Vanished }
                studio.logging.messages shouldNotContain CROWDED
            }
        }

        test("is missed with the file, and the log tells that the keychain knows another vault") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val file = studio.file(scope)
                listOf(MARK_PATH, VAULT_PATH).forEach { path -> studio.delete(scope, path) }
                studio.opened(scope) { vault -> vault.put("b") }
                studio.logging.messages shouldContain CROWDED
                studio.delete(scope, MARK_PATH)
                studio.write(scope, VAULT_PATH, file)
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }

        test("the log tells every vault that begins, as after a browser deleted the storage, and no other opening") {
            scoped { scope ->
                val studio = Studio()
                repeat(times = 2) { studio.opened(scope) { vault -> vault.put("a") } }
                studio.logging.messages.count { message -> message == CREATED } shouldBe 1
                listOf(MARK_PATH, VAULT_PATH).forEach { path -> studio.delete(scope, path) }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe null }
                studio.logging.messages.count { message -> message == CREATED } shouldBe 2
            }
        }

        test("refuses the file of another vault until the application accepts it") {
            scoped { scope ->
                val studio = Studio()
                val other = Studio(studio.keychain)
                studio.opened(scope) { vault -> vault.put("a") }
                other.opened(scope) { vault -> vault.put("b") }
                studio.write(scope, VAULT_PATH, other.file(scope))
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                    vault.maintenance.acceptRestored().failureOrNull() shouldBe null
                    vault.text().getOrNull() shouldBe "b"
                }
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "b" }
            }
        }
    }
})
