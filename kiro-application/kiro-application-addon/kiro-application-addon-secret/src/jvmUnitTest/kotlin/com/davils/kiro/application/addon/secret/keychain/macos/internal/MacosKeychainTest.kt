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
package com.davils.kiro.application.addon.secret.keychain.macos.internal

import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.addon.secret.keychain.keepsItsContract
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CountDownLatch
import kotlin.time.Duration.Companion.seconds

private val Entry: KeychainEntry = KeychainEntry(service = "s", account = "a")

class MacosKeychainTest : FunSpec({
    context("the keychain of macOS") {
        test("keeps its contract for a signed application and for one that is not") {
            keepsItsContract(MacosKeychain(FakeItems(isSigned = true)), "s")
            keepsItsContract(MacosKeychain(FakeItems(isSigned = false)), "s")
        }

        test("uses the protected keychain when it may, and finds what lies in the other one") {
            val signed = FakeItems(isSigned = true)
            signed.login["a"] = byteArrayOf(1)
            val keychain = MacosKeychain(signed)
            keychain.load(Entry).getOrNull() shouldBe SecretBytes.copyOf(byteArrayOf(1))
            keychain.store(Entry, SecretBytes.copyOf(byteArrayOf(2))).failureOrNull() shouldBe null
            signed.protected.keys shouldBe setOf("a")
            keychain.load(Entry).getOrNull() shouldBe SecretBytes.copyOf(byteArrayOf(2))
            "$keychain" shouldBe "MacosKeychain"
        }

        test("can be left while the system asks the user, and wipes what comes too late") {
            val asked = CompletableDeferred<Unit>()
            val answered = CountDownLatch(1)
            val items = FakeItems(
                isSigned = true,
                onRead = {
                    val _ = asked.complete(Unit)
                    answered.await()
                },
            )
            items.protected["a"] = byteArrayOf(1)
            scoped { scope ->
                val loading = scope.launch { val _ = MacosKeychain(items).load(Entry) }
                asked.await()
                withTimeout(10.seconds) { loading.cancelAndJoin() }
                answered.countDown()
                eventually(10.seconds) {
                    val wiped = items.answers.map { value -> value.toList() }
                    wiped shouldBe listOf(listOf<Byte>(0))
                }
            }
        }

        test("tells why it does not answer") {
            val expected = mapOf(
                ItemStatus.NO_DEFAULT to KeychainFailure.Absent,
                ItemStatus.NOT_AVAILABLE to KeychainFailure.Absent,
                ItemStatus.CANCELLED to KeychainFailure.Denied,
                ItemStatus.WRONG_PASSWORD to KeychainFailure.Denied,
                ItemStatus.NO_INTERACTION to KeychainFailure.Locked,
                -1 to KeychainFailure.Unavailable,
            )
            expected.forEach { [status, failure] ->
                val keychain = MacosKeychain(FakeItems(isSigned = true, failure = status))
                keychain.load(Entry).failureOrNull() shouldBe failure
                keychain.store(Entry, SecretBytes.copyOf(byteArrayOf(1))).failureOrNull() shouldBe failure
                keychain.delete(Entry).failureOrNull() shouldBe failure
            }
        }
    }
})
