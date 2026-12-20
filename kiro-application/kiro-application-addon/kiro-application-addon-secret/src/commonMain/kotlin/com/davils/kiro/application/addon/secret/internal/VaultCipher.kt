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
package com.davils.kiro.application.addon.secret.internal

import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.ByteWriter
import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.document.internal.DirectoryEntry
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.KeyPurpose
import com.davils.krypt.keyset.Keyset
import com.davils.krypt.keyset.KeysetFailure
import com.davils.krypt.keyset.Keysets
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlinx.io.bytestring.ByteString

private const val KEYSET: String = "kiro vault keyset v1"

private const val DIRECTORY: String = "kiro vault directory v1"

private const val VALUE: String = "kiro vault value v1"

private val refusals: Map<KeysetFailure, SecretFailure> = mapOf(
    KeysetFailure.Unavailable to SecretFailure.Unavailable,
    KeysetFailure.WrongKeyManagementService to SecretFailure.Refused,
)

internal class VaultCipher(private val keysets: Keysets) {
    suspend fun createKeyset(): Keyset = keysets.generate(KeyPurpose.Aead.of(keysets.crypto.environment.policy))

    suspend fun wrap(keyset: Keyset, service: KeyManagementService, vaultId: ByteString): ByteString {
        val context = contextOf(KEYSET) { raw(vaultId) }
        val wrapped = attempted { keysets.encrypt(keyset = keyset, kms = service, associatedData = context) }
        return wrapped.getOrElse { _ -> refuse(SecretFailure.Unavailable) }
    }

    suspend fun unwrap(wrapped: ByteString, service: KeyManagementService, vaultId: ByteString): Keyset =
        when (val opened = opened(wrapped, service, vaultId)) {
            is Outcome.Success -> opened.value
            is Outcome.Failure -> refuse(refusals[opened.failure] ?: SecretFailure.Damaged)
        }

    suspend fun isOpening(wrapped: ByteString, service: KeyManagementService, vaultId: ByteString): Boolean {
        val keyset = opened(wrapped, service, vaultId).getOrNull()
        keyset?.let(::wipe)
        return keyset != null
    }

    suspend fun sealDirectory(directory: Directory, header: VaultHeader, keyset: Keyset): ByteString =
        keysets.aead(keyset).encrypt(plaintext = directory.encoded(), associatedData = directoryContext(header))

    suspend fun openDirectory(sealed: ByteString, header: VaultHeader, keyset: Keyset): Directory {
        val opened = keysets.aead(keyset).decrypt(ciphertext = sealed, associatedData = directoryContext(header))
        return Directory.read(opened ?: refuse(SecretFailure.Damaged))
    }

    suspend fun sealValue(
        secret: SecretBytes,
        entry: DirectoryEntry,
        vaultId: ByteString,
        keyset: Keyset,
    ): ByteString {
        val plaintext = secret.reveal { bytes -> ByteString(bytes) }
        return keysets.aead(keyset).encrypt(plaintext = plaintext, associatedData = valueContext(entry, vaultId))
    }

    suspend fun openValue(
        sealed: ByteString,
        entry: DirectoryEntry,
        vaultId: ByteString,
        keyset: Keyset,
    ): SecretBytes {
        val aead = keysets.aead(keyset)
        val opened = aead.decrypt(ciphertext = sealed, associatedData = valueContext(entry, vaultId))
        return SecretBytes.copyOf(opened ?: refuse(SecretFailure.Damaged))
    }

    fun wipe(keyset: Keyset) {
        keyset.keys.forEach { key -> key.secret?.destroy() }
    }

    private suspend fun opened(
        wrapped: ByteString,
        service: KeyManagementService,
        vaultId: ByteString,
    ): Outcome<Keyset, KeysetFailure> =
        keysets.decrypt(encrypted = wrapped, kms = service, associatedData = contextOf(KEYSET) { raw(vaultId) })

    private fun directoryContext(header: VaultHeader): ByteString = contextOf(DIRECTORY) { raw(header.encoded()) }

    private fun valueContext(entry: DirectoryEntry, vaultId: ByteString): ByteString = contextOf(VALUE) {
        raw(vaultId)
        raw(entry.id)
        long(entry.description.version)
    }

    private fun contextOf(label: String, write: ByteWriter.() -> Unit): ByteString {
        val writer = ByteWriter()
        writer.raw(label.encodeToByteArray())
        writer.write()
        return writer.written()
    }
}
