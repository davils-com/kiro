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

private val slots: List<KeySlot> = listOf(KeySlot.Current, KeySlot.Next, KeySlot.Revision)

internal class FormerKeys(private val ring: Keyring, private val isShared: Boolean) {
    suspend fun keyOf(header: VaultHeader): SecretBytes? {
        val place = placeOf(header.vaultId)
        val current = ring.load(KeySlot.Current, place)?.use { note -> KeyNote.unpacked(note, header.parameters) }
        return current ?: ring.load(KeySlot.Next, place)?.use { note -> KeyNote.unpacked(note, header.parameters) }
    }

    suspend fun noteOf(vaultId: ByteString): RevisionNote? {
        val note = ring.load(KeySlot.Revision, placeOf(vaultId))?.let(RevisionNote::read)
        return note?.takeIf { found -> found.vaultId == vaultId }
    }

    suspend fun isStranger(register: VaultRegister): Boolean {
        val note = ring.load(KeySlot.Revision)?.let(RevisionNote::read) ?: return hasKey()
        return note.vaultId !in register.all()
    }

    suspend fun forget(vaultId: ByteString) {
        slots.forEach { slot -> ring.delete(slot, placeOf(vaultId)) }
    }

    private suspend fun hasKey(): Boolean {
        val found = ring.load(KeySlot.Current)
        found?.destroy()
        return found != null
    }

    private fun placeOf(vaultId: ByteString): ByteString? = vaultId.takeUnless { isShared }
}
