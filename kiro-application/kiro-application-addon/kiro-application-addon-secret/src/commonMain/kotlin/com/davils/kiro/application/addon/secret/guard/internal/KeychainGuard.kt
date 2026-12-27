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
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.internal.guarded
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.internal.PartlyLockedKeychain
import com.davils.kore.core.outcome.failureOrNull
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.primitive.key.SecretKey
import kotlinx.io.bytestring.ByteString

internal class KeychainGuard(
    private val keychain: Keychain,
    private val crypto: Crypto,
    private val naming: ServiceName,
) : KeyGuard {
    private val ring: Keyring = Keyring(keychain, naming.current)
    private val register: VaultRegister = VaultRegister(ring)
    private val shared: FormerKeys = FormerKeys(ring, isShared = true)

    private val formers: List<FormerKeys>
        get() {
            val renamed = naming.former?.let { name -> FormerKeys(Keyring(keychain, name), isShared = false) }
            return listOfNotNull(renamed, shared)
        }

    private val ledger: Ledger = KeychainLedger(ring) { formers }

    override val protection: Protection get() = Protection.Keychain

    override val isRenewable: Boolean get() = true

    suspend fun isAbsent(): Boolean = ring.isAbsent()

    override suspend fun isKnown(): Boolean = shared.isStranger(register)

    suspend fun isKnowingAny(): Boolean = register.all().isNotEmpty() || shared.isStranger(register)

    suspend fun isKnowing(vaultId: ByteString): Boolean {
        val isRemembered = vaultId in register.all() || ledger.current(vaultId) != null
        return isRemembered || formers.any { former -> former.noteOf(vaultId) != null }
    }

    suspend fun isOurs(vaultId: ByteString): Boolean = naming.isMarked(vaultId) || isKnowing(vaultId)

    override suspend fun create(vaultId: ByteString): Guarded {
        val id = ByteString(crypto.environment.random.bytes(VaultHeader.ID_BYTES))
        val key = SecretBytes.random(size = RootKey.BYTES, random = crypto.environment.random)
        return key.use { secret ->
            KeyNote.packed(id, secret).use { note -> ring.store(slot = KeySlot.Next, secret = note, vaultId = vaultId) }
            val root = RootKey.of(secret, crypto)
            behind(root = root, id = id, onCommit = { assured(vaultId, id, root.key) })
        }
    }

    override suspend fun open(
        header: VaultHeader,
        isHeld: Boolean,
        isOpening: suspend (KeyManagementService) -> Boolean,
    ): Guarded? {
        val current = keyOf(slot = KeySlot.Current, vaultId = header.vaultId, id = header.parameters)
        val found = current ?: header.takeIf { isHeld }?.let { held -> heldBack(held) }
        if (found == null && isHeld) refuse(lossOf(header.vaultId))
        val isTaken = current != null
        return found?.use { secret ->
            val root = RootKey.of(secret, crypto)
            behind(root = root, id = header.parameters, isPending = !isTaken) {
                if (!isTaken) take(header, root.key)
            }
        }
    }

    override suspend fun discard(vaultId: ByteString) {
        ring.delete(KeySlot.Next, vaultId)
    }

    override suspend fun forget(vaultId: ByteString) {
        if (shared.noteOf(vaultId) != null) shared.forget(vaultId)
        listOf(KeySlot.Current, KeySlot.Next, KeySlot.Revision).forEach { slot -> ring.delete(slot, vaultId) }
        register.remove(vaultId)
    }

    private suspend fun lossOf(vaultId: ByteString): SecretFailure {
        val isHiding = (keychain as? PartlyLockedKeychain)?.isHiding() ?: false
        if (isHiding) return SecretFailure.Locked
        return SecretFailure.KeyLost.takeIf { isOurs(vaultId) } ?: SecretFailure.KeyUnknown
    }

    private suspend fun heldBack(header: VaultHeader): SecretBytes? {
        val waiting = keyOf(slot = KeySlot.Next, vaultId = header.vaultId, id = header.parameters)
        return waiting ?: formers.firstNotNullOfOrNull { former -> former.keyOf(header) }
    }

    private suspend fun take(header: VaultHeader, root: SecretKey) {
        val vaultId = header.vaultId
        val taken = keyOf(slot = KeySlot.Current, vaultId = vaultId, id = header.parameters)
        taken?.destroy()
        if (taken != null) return
        ledger.current(vaultId)?.let { revision -> ledger.record(vaultId, revision) }
        root.export().use { key -> promote(vaultId = vaultId, id = header.parameters, key = key) }
        val left = shared.keyOf(header) ?: return
        left.destroy()
        shared.forget(vaultId)
    }

    private suspend fun promote(vaultId: ByteString, id: ByteString, key: SecretBytes) {
        register.add(vaultId)
        KeyNote.packed(id, key).use { note -> ring.store(slot = KeySlot.Current, secret = note, vaultId = vaultId) }
        val left = keyOf(slot = KeySlot.Next, vaultId = vaultId, id = id) ?: return
        left.destroy()
        ring.delete(KeySlot.Next, vaultId)
    }

    private suspend fun assured(vaultId: ByteString, id: ByteString, root: SecretKey) {
        val waiting = keyOf(slot = KeySlot.Next, vaultId = vaultId, id = id)
        waiting?.destroy()
        val current = keyOf(slot = KeySlot.Current, vaultId = vaultId, id = id)
        current?.destroy()
        if (current != null && waiting == null) return
        val promoted = root.export().use { key -> guarded { promote(vaultId = vaultId, id = id, key = key) } }
        val failure = promoted.failureOrNull() ?: return
        refuse(failure.takeIf { waiting != null } ?: SecretFailure.KeyLost)
    }

    private suspend fun keyOf(slot: KeySlot, vaultId: ByteString, id: ByteString): SecretBytes? =
        ring.load(slot, vaultId)?.use { note -> KeyNote.unpacked(note, id) }

    private fun behind(
        root: RootKey,
        id: ByteString,
        isPending: Boolean = false,
        onCommit: suspend () -> Unit,
    ): Guarded = Guarded(
        service = root.service,
        parameters = id,
        ledger = ledger,
        key = root.key,
        isPending = isPending,
        onCommit = onCommit,
    )
}
