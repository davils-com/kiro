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
import com.davils.kiro.application.addon.secret.document.internal.ByteReader
import com.davils.kiro.application.addon.secret.document.internal.ByteWriter
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrElse
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.primitive.Crypto
import kotlinx.io.bytestring.ByteString

private val failures: Map<KeychainFailure, SecretFailure> = mapOf(
    KeychainFailure.Locked to SecretFailure.Locked,
    KeychainFailure.Denied to SecretFailure.Denied,
)

internal class KeychainGuard(
    private val keychain: Keychain,
    private val crypto: Crypto,
    private val service: String,
) : KeyGuard,
    Ledger {
    private val current: KeychainEntry = entryOf("vault-key")
    private val next: KeychainEntry = entryOf("vault-key-next")
    private val revision: KeychainEntry = entryOf("vault-revision")

    override val protection: Protection get() = Protection.Keychain

    override val isRenewable: Boolean get() = true

    suspend fun isAbsent(): Boolean {
        val found = keychain.load(current)
        val failure = (found as? Outcome.Failure)?.failure
        (found as? Outcome.Success)?.value?.destroy()
        return failure == KeychainFailure.Absent
    }

    override suspend fun isKnown(): Boolean {
        val found = listOf(current, revision).map { entry -> loaded(entry) }
        found.forEach { secret -> secret?.destroy() }
        return found.any { secret -> secret != null }
    }

    override suspend fun create(): Guarded {
        val id = crypto.environment.random.bytes(VaultHeader.ID_BYTES)
        val key = SecretBytes.random(size = RootKey.BYTES, random = crypto.environment.random)
        val packed = packed(id, key)
        packed.use { secret -> answered(keychain.store(next, secret)) }
        return key.use { secret -> guarded(ByteString(id), secret) { promote(ByteString(id)) } }
    }

    override suspend fun open(parameters: ByteString, isOpening: suspend (KeyManagementService) -> Boolean): Guarded {
        val found = keyOf(entry = current, id = parameters)
        if (found != null) return found.use { secret -> guarded(parameters, secret) }
        val pending = keyOf(entry = next, id = parameters) ?: refuse(SecretFailure.KeyLost)
        return pending.use { secret ->
            promote(parameters)
            guarded(parameters, secret)
        }
    }

    override suspend fun forget() {
        listOf(current, next, revision).forEach { entry -> answered(keychain.delete(entry)) }
    }

    override suspend fun current(vaultId: ByteString): Long? {
        val found = loaded(revision) ?: return null
        val reader = found.use { secret -> secret.reveal { bytes -> ByteReader(bytes.copyOf()) } }
        if (reader.raw(VaultHeader.ID_BYTES) != vaultId) refuse(SecretFailure.Rollback)
        return reader.long()
    }

    override suspend fun record(vaultId: ByteString, revision: Long) {
        val writer = ByteWriter()
        writer.raw(vaultId)
        writer.long(revision)
        val secret = SecretBytes.copyOf(writer.written())
        secret.use { bytes -> answered(keychain.store(this.revision, bytes)) }
    }

    private suspend fun promote(id: ByteString) {
        val key = keyOf(entry = next, id = id) ?: return assured(id)
        val packed = key.use { secret -> packed(id.toByteArray(), secret) }
        packed.use { secret -> answered(keychain.store(current, secret)) }
        answered(keychain.delete(next))
    }

    private suspend fun assured(id: ByteString) {
        val key = keyOf(entry = current, id = id) ?: refuse(SecretFailure.KeyLost)
        key.destroy()
    }

    private suspend fun keyOf(entry: KeychainEntry, id: ByteString): SecretBytes? {
        val found = loaded(entry) ?: return null
        return found.use { secret -> unpacked(secret, id) }
    }

    private fun unpacked(secret: SecretBytes, id: ByteString): SecretBytes? = secret.reveal { bytes ->
        val isFitting = bytes.size == VaultHeader.ID_BYTES + RootKey.BYTES &&
            ByteString(data = bytes, startIndex = 0, endIndex = VaultHeader.ID_BYTES) == id
        bytes.takeIf { _ -> isFitting }?.let { found ->
            SecretBytes.adopt(found.copyOfRange(fromIndex = VaultHeader.ID_BYTES, toIndex = found.size))
        }
    }

    private fun packed(id: ByteArray, key: SecretBytes): SecretBytes =
        key.reveal { bytes -> SecretBytes.adopt(id + bytes) }

    private fun guarded(id: ByteString, secret: SecretBytes, onCommit: suspend () -> Unit = {}): Guarded {
        val root = RootKey.of(secret, crypto)
        return Guarded(
            service = root.service,
            parameters = id,
            ledger = this,
            key = root.key,
            onCommit = onCommit,
        )
    }

    private suspend fun loaded(entry: KeychainEntry): SecretBytes? = answered(keychain.load(entry))

    private fun <T> answered(outcome: Outcome<T, KeychainFailure>): T =
        outcome.getOrElse { failure -> refuse(failures[failure] ?: SecretFailure.Unavailable) }

    private fun entryOf(account: String): KeychainEntry = KeychainEntry(service = service, account = account)
}
