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

import com.davils.kiro.application.addon.secret.audit.internal.AuditAnchor
import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.guard.internal.Guarded
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuard
import com.davils.krypt.core.RandomSource
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.Keyset
import kotlinx.io.bytestring.ByteString

internal class VaultDrafts(private val cipher: VaultCipher, private val random: RandomSource) {
    fun newId(): ByteString = ByteString(random.bytes(VaultHeader.ID_BYTES))

    suspend fun first(
        guard: KeyGuard,
        guarded: Guarded,
        vaultId: ByteString,
        start: String?,
        leaving: ByteString?,
    ): OpenVault {
        val directory = Directory(
            auditKey = SecretBytes.random(size = Directory.AUDIT_KEY_BYTES, random = random),
            entries = emptyMap(),
            audit = start?.let { hash -> AuditAnchor(start = hash, seal = null) },
            leaving = leaving,
        )
        val known = guarded.ledger?.current(vaultId) ?: 0
        val header = VaultHeader(
            vaultId = vaultId,
            protection = guard.protection,
            parameters = guarded.parameters,
            revision = known + 1,
        )
        return wrapped(guard = guard, guarded = guarded, header = header, directory = directory) {
            emptyMap()
        }
    }

    suspend fun rekeyed(vault: OpenVault, guarded: Guarded): OpenVault {
        val header = vault.document.header
        return wrapped(
            guard = vault.guard,
            guarded = guarded,
            header = header.next(parameters = guarded.parameters),
            directory = vault.directory,
        ) { keyset -> resealed(vault, keyset) }
    }

    suspend fun changed(
        vault: OpenVault,
        header: VaultHeader,
        directory: Directory = vault.directory,
        values: Map<ByteString, ByteString> = vault.document.values,
    ): OpenVault {
        val document = VaultDocument(
            header = header,
            keyset = vault.document.keyset,
            directory = cipher.sealDirectory(directory = directory, header = header, keyset = vault.keyset),
            values = values,
        )
        return vault.with(document = document, directory = directory, stamp = null)
    }

    private suspend fun wrapped(
        guard: KeyGuard,
        guarded: Guarded,
        header: VaultHeader,
        directory: Directory,
        valuesOf: suspend (Keyset) -> Map<ByteString, ByteString>,
    ): OpenVault {
        val keyset = cipher.createKeyset()
        var isKept = false
        try {
            val document = VaultDocument(
                header = header,
                keyset = cipher.wrap(keyset = keyset, service = guarded.service, vaultId = header.vaultId),
                directory = cipher.sealDirectory(directory = directory, header = header, keyset = keyset),
                values = valuesOf(keyset),
            )
            isKept = true
            return OpenVault(
                document = document,
                directory = directory,
                keyset = keyset,
                guard = guard,
                guarded = guarded,
                stamp = null,
            )
        } finally {
            if (!isKept) cipher.wipe(keyset)
        }
    }

    private suspend fun resealed(vault: OpenVault, keyset: Keyset): Map<ByteString, ByteString> {
        val vaultId = vault.document.header.vaultId
        return vault.directory.entries.values.associate { entry ->
            val sealed = checkNotNull(vault.document.values[entry.id]) { "The directory was checked" }
            val secret = cipher.openValue(sealed = sealed, entry = entry, vaultId = vaultId, keyset = vault.keyset)
            entry.id to secret.use { plain ->
                cipher.sealValue(secret = plain, entry = entry, vaultId = vaultId, keyset = keyset)
            }
        }
    }
}
