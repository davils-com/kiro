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

import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrElse
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.toHexString

private val failures: Map<KeychainFailure, SecretFailure> = mapOf(
    KeychainFailure.Locked to SecretFailure.Locked,
    KeychainFailure.Denied to SecretFailure.Denied,
)

internal class Keyring(private val keychain: Keychain, private val service: String) {
    suspend fun isAbsent(): Boolean {
        val found = keychain.load(entryOf(KeySlot.Vaults, vaultId = null))
        (found as? Outcome.Success)?.value?.destroy()
        return found.failureOrNull() == KeychainFailure.Absent
    }

    suspend fun load(slot: KeySlot, vaultId: ByteString? = null): SecretBytes? =
        answered(keychain.load(entryOf(slot, vaultId)))

    suspend fun store(slot: KeySlot, secret: SecretBytes, vaultId: ByteString? = null) {
        answered(keychain.store(entryOf(slot, vaultId), secret))
    }

    suspend fun delete(slot: KeySlot, vaultId: ByteString? = null) {
        answered(keychain.delete(entryOf(slot, vaultId)))
    }

    private fun entryOf(slot: KeySlot, vaultId: ByteString?): KeychainEntry {
        val account = vaultId?.let { id -> "${slot.account}-${id.toHexString()}" } ?: slot.account
        return KeychainEntry(service = service, account = account)
    }

    private fun <T> answered(outcome: Outcome<T, KeychainFailure>): T =
        outcome.getOrElse { failure -> refuse(failures[failure] ?: SecretFailure.Unavailable) }
}
