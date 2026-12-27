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
import kotlinx.io.bytestring.ByteString

internal class KeychainLedger(private val ring: Keyring, private val formers: () -> List<FormerKeys>) : Ledger {
    override suspend fun current(vaultId: ByteString): Long? = noteOf(vaultId)?.revision

    override suspend fun record(vaultId: ByteString, revision: Long) {
        val own = ownNoteOf(vaultId)
        val isKnown = own != null && own.revision >= revision
        if (!isKnown) store(RevisionNote(vaultId = vaultId, revision = revision, seal = noteOf(vaultId)?.seal))
    }

    override suspend fun sealOf(vaultId: ByteString): String? = noteOf(vaultId)?.seal

    override suspend fun seal(vaultId: ByteString, seal: String) {
        val known = noteOf(vaultId) ?: return
        store(RevisionNote(vaultId = vaultId, revision = known.revision, seal = seal))
    }

    private suspend fun noteOf(vaultId: ByteString): RevisionNote? =
        ownNoteOf(vaultId) ?: formers().firstNotNullOfOrNull { former -> former.noteOf(vaultId) }

    private suspend fun ownNoteOf(vaultId: ByteString): RevisionNote? {
        val note = ring.load(KeySlot.Revision, vaultId)?.let(RevisionNote::read)
        if (note != null && note.vaultId != vaultId) refuse(SecretFailure.Rollback)
        return note
    }

    private suspend fun store(note: RevisionNote) {
        note.packed().use { secret -> ring.store(slot = KeySlot.Revision, secret = secret, vaultId = note.vaultId) }
    }
}
