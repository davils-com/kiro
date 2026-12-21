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
package com.davils.kiro.application.addon.secret.keychain.windows.internal

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.addon.secret.keychain.keepsItsContract
import com.davils.kore.core.outcome.failureOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val Entry: KeychainEntry = KeychainEntry(service = "s", account = "a")

class WindowsKeychainTest : FunSpec({
    context("the credentials of Windows") {
        test("keep the contract under the name of the application") {
            val credentials = FakeCredentials()
            val keychain = WindowsKeychain(credentials)
            keepsItsContract(keychain, "s")
            keychain.store(Entry, SecretBytes.copyOf(byteArrayOf(1))).failureOrNull() shouldBe null
            credentials.kept.keys shouldBe setOf("s/a")
            "$keychain" shouldBe "WindowsKeychain"
        }

        test("tell why they do not answer") {
            val expected = mapOf(
                CredentialError.NO_LOGON_SESSION to KeychainFailure.Absent,
                CredentialError.ACCESS_DENIED to KeychainFailure.Denied,
                1 to KeychainFailure.Unavailable,
            )
            expected.forEach { [error, failure] ->
                val keychain = WindowsKeychain(FakeCredentials(error))
                keychain.load(Entry).failureOrNull() shouldBe failure
                keychain.store(Entry, SecretBytes.copyOf(byteArrayOf(1))).failureOrNull() shouldBe failure
                keychain.delete(Entry).failureOrNull() shouldBe failure
            }
            val broken = WindowsKeychain(FakeCredentials(isBroken = true))
            broken.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
        }
    }
})
