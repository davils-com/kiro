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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretsBuilder
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.ScriptedPrompt
import com.davils.kiro.application.addon.secret.internal.VaultRefusal
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.krypt.primitive.Crypto
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.io.bytestring.ByteString

private const val GOOD: String = "correct horse battery"

private fun guardsOf(
    platform: PlatformKeys,
    prompt: PassphrasePrompt = PassphrasePrompt { _ -> PassphraseAnswer.Unavailable },
    describe: SecretsBuilder.() -> Unit = {},
): KeyGuards {
    val builder = SecretsBuilder()
    builder.describe()
    return KeyGuards(
        configuration = builder.build(),
        platform = platform,
        prompt = prompt,
        crypto = Crypto(),
        naming = ServiceName("studio"),
    )
}

class KeyGuardsTest : FunSpec({
    context("the protection of a new vault") {
        test("is the key of the browser where there is one, unless the application brings a keychain") {
            val browser = FakeGuard()
            val guards = guardsOf(PlatformKeys(browser = browser))
            guards.forNew() shouldBeSameInstanceAs browser
            guards.of(Protection.Browser) shouldBeSameInstanceAs browser
            val described = guardsOf(PlatformKeys(browser = browser)) { keychain = MemoryKeychain() }
            described.forNew().protection shouldBe Protection.Keychain
            shouldThrow<VaultRefusal> { described.of(Protection.Browser) }.failure shouldBe SecretFailure.Refused
        }

        test("is the keychain of the system, and a passphrase only where there is none") {
            guardsOf(PlatformKeys(keychain = MemoryKeychain())).forNew().protection shouldBe Protection.Keychain
            val locked = guardsOf(PlatformKeys(keychain = MemoryKeychain(KeychainFailure.Locked)))
            locked.forNew().protection shouldBe Protection.Keychain
            val absent = guardsOf(PlatformKeys(keychain = MemoryKeychain(KeychainFailure.Absent)))
            absent.forNew().protection shouldBe Protection.Passphrase
            guardsOf(PlatformKeys()).forNew().protection shouldBe Protection.Passphrase
        }

        test("asks the console when no addon can ask") {
            val console = ScriptedPrompt(GOOD)
            val guard = guardsOf(PlatformKeys(console = console)).forNew()
            guard.create(ByteString(ByteArray(VaultHeader.ID_BYTES))).parameters shouldNotBe ByteString()
            console.requests.size shouldBe 1
        }

        test("gives up after five passphrases that are too short or cannot be encoded") {
            val prompt = ScriptedPrompt("a", "b", "c", "d", "\uD800".repeat(n = 12))
            val guard = guardsOf(PlatformKeys(), prompt).forNew()
            val refused = shouldThrow<VaultRefusal> { guard.create(ByteString(ByteArray(VaultHeader.ID_BYTES))) }
            refused.failure shouldBe SecretFailure.Denied
        }
    }
})
