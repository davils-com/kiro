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
package com.davils.kiro.application.addon.secret.fixture

import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes

internal class MemoryKeychain(var failure: KeychainFailure? = null) : Keychain {
    val kept: MutableMap<String, SecretBytes> = mutableMapOf()

    var refused: String? = null

    var onAccess: suspend (String) -> Unit = {}

    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> {
        onAccess(entry.account)
        return answer { kept[entry.account]?.copy() }
    }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> {
        onAccess(entry.account)
        if (entry.account == refused) return Outcome.Failure(KeychainFailure.Unavailable)
        return answer { kept[entry.account] = secret.copy() }
    }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> = answer {
        val _ = kept.remove(entry.account)
    }

    private fun <T> answer(block: () -> T): Outcome<T, KeychainFailure> =
        failure?.let { found -> Outcome.Failure(found) } ?: Outcome.Success(block())
}
