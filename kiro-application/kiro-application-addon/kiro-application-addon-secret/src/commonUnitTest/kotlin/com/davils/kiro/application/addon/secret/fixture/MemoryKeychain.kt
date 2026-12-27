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

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.addon.secret.keychain.internal.PartlyLockedKeychain
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes

private val vaultId: Regex = Regex("-[0-9a-f]{32}$")

internal class MemoryKeychain(
    var failure: KeychainFailure? = null,
    private val power: Power = Power(),
) : PartlyLockedKeychain {
    val kept: MutableMap<KeychainEntry, SecretBytes> = mutableMapOf()

    val names: Set<String> get() = kept.keys.mapTo(mutableSetOf()) { entry -> nameOf(entry) }

    var refused: String? = null

    var isPartlyLocked: Boolean = false

    var onAccess: suspend (String) -> Unit = {}

    fun valueOf(name: String): SecretBytes = kept.entries.first { [entry, _] -> nameOf(entry) == name }.value

    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> {
        onAccess(nameOf(entry))
        return answer { kept[entry]?.copy() }
    }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> {
        onAccess(nameOf(entry))
        if (nameOf(entry) == refused) return Outcome.Failure(KeychainFailure.Unavailable)
        return answer { kept[entry] = secret.copy() }
    }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> = answer {
        val _ = kept.remove(entry)
    }

    override suspend fun isHiding(): Boolean = isPartlyLocked

    private fun nameOf(entry: KeychainEntry): String = entry.account.replace(vaultId, "")

    private fun <T> answer(block: () -> T): Outcome<T, KeychainFailure> {
        val found = failure ?: KeychainFailure.Unavailable.takeUnless { power.isOn() }
        return found?.let { reason -> Outcome.Failure(reason) } ?: Outcome.Success(block())
    }
}
