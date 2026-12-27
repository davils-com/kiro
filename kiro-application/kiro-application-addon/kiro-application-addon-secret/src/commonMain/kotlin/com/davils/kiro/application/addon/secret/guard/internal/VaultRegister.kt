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

import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString

private const val MAX_VAULTS: Int = 64

internal class VaultRegister(private val ring: Keyring) {
    suspend fun all(): List<ByteString> {
        val note = ring.load(KeySlot.Vaults) ?: return emptyList()
        val bytes = note.use { secret -> secret.reveal { found -> found.copyOf() } }
        return bytes.toList().chunked(VaultHeader.ID_BYTES) { id -> ByteString(id.toByteArray()) }
    }

    suspend fun add(vaultId: ByteString) {
        val known = all()
        if (vaultId !in known) write((known + vaultId).takeLast(MAX_VAULTS))
    }

    suspend fun remove(vaultId: ByteString) {
        val known = all()
        val left = known - vaultId
        if (left.size == known.size) return
        if (left.isEmpty()) return ring.delete(KeySlot.Vaults)
        write(left)
    }

    private suspend fun write(vaults: List<ByteString>) {
        val bytes = vaults.flatMap { id -> id.toByteArray().toList() }
        SecretBytes.adopt(bytes.toByteArray()).use { secret -> ring.store(KeySlot.Vaults, secret) }
    }
}
