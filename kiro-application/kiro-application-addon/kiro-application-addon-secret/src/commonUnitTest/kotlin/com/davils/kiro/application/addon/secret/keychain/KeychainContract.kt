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
package com.davils.kiro.application.addon.secret.keychain

import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal suspend fun keepsItsContract(keychain: Keychain, service: String) {
    val first = KeychainEntry(service = service, account = "first")
    val second = KeychainEntry(service = service, account = "second-ä")
    val key = SecretBytes.adopt(ByteArray(size = 48) { index -> (index - 24).toByte() })
    try {
        keychain.load(first).failureOrNull() shouldBe null
        keychain.load(first).getOrNull() shouldBe null
        keychain.delete(first).failureOrNull() shouldBe null
        keychain.store(first, key).failureOrNull() shouldBe null
        keychain.load(first).getOrNull() shouldBe key
        keychain.load(second).getOrNull() shouldBe null
        val other = SecretBytes.copyOf(byteArrayOf(0, -1))
        keychain.store(first, other).failureOrNull() shouldBe null
        keychain.store(second, key).failureOrNull() shouldBe null
        keychain.load(first).getOrNull() shouldBe other
        keychain.load(second).getOrNull() shouldBe key
        keychain.delete(first).failureOrNull() shouldBe null
        keychain.load(first).getOrNull() shouldBe null
        keychain.load(second).getOrNull() shouldBe key
    } finally {
        withContext(NonCancellable) {
            val _ = keychain.delete(first)
            val _ = keychain.delete(second)
        }
    }
}
