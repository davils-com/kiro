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
package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val Entry: KeychainEntry = KeychainEntry(service = "studio", account = "key")

class SecretDoublesTest : FunSpec({
    context("a keychain in memory") {
        test("keeps, deletes and forgets values and fails when it is told to") {
            val keychain = KeychainMock()
            val secret = SecretBytes.copyOf(byteArrayOf(1))
            keychain.store(Entry, secret).failureOrNull() shouldBe null
            secret.destroy()
            keychain.load(Entry).getOrNull() shouldBe SecretBytes.copyOf(byteArrayOf(1))
            keychain.entries shouldBe setOf(Entry)
            "$keychain" shouldBe "KeychainMock(entries=1)"
            keychain.delete(Entry).failureOrNull() shouldBe null
            keychain.load(Entry).getOrNull() shouldBe null
            keychain.store(Entry, SecretBytes.copyOf(byteArrayOf(2))).failureOrNull() shouldBe null
            keychain.clear()
            keychain.entries shouldBe emptySet()
            keychain.fail(KeychainFailure.Locked)
            keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Locked
        }
    }

    context("a scripted prompt") {
        test("answers in order and then cancels") {
            val prompt = PassphrasePromptMock("a")
            val request = PassphraseRequest(PassphrasePurpose.Unlock)
            val answer = prompt.ask(request) as? PassphraseAnswer.Given
            answer?.run { characters.concatToString() } shouldBe "a"
            prompt.ask(request) shouldBe PassphraseAnswer.Cancelled
            prompt.requests shouldBe listOf(request, request)
            "$prompt" shouldBe "PassphrasePromptMock(left=0)"
        }
    }
})
