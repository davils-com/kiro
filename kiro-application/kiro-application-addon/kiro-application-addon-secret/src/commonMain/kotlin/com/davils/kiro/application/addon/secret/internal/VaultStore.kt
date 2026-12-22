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
import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.guard.internal.Guarded
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuards
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.RandomSource
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.Keyset
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString

internal class VaultStore(
    private val files: VaultFiles,
    private val cipher: VaultCipher,
    private val guards: KeyGuards,
    private val random: RandomSource,
    private val telemetry: SecretTelemetry,
) {
    tailrec suspend fun open(isRestored: Boolean = false, isHeld: Boolean = false): OpenVault {
        val kept = files.read()
        val opened = kept?.let { found -> opened(kept = found, isRestored = isRestored, isHeld = isHeld) }
        val found = opened ?: ::created.takeIf { kept == null }?.let { create -> held(isHeld) { create() } }
        return found ?: open(isRestored = isRestored, isHeld = isHeld)
    }

    suspend fun refreshed(vault: OpenVault, isForced: Boolean = false): OpenVault? {
        val found = files.stamp() ?: refuse(SecretFailure.Vanished)
        if (found == vault.stamp && !isForced) return vault
        val kept = files.read() ?: refuse(SecretFailure.Vanished)
        val document = kept.document
        val known = vault.document
        val isSame = document.header.vaultId == known.header.vaultId && document.keyset == known.keyset
        return vault.takeIf { isSame }?.let { same -> followed(same, document, kept.stamp) }
    }

    suspend fun save(
        vault: OpenVault,
        directory: Directory = vault.directory,
        values: Map<ByteString, ByteString> = vault.document.values,
    ): OpenVault {
        val header = vault.document.header.next()
        val document = VaultDocument(
            header = header,
            keyset = vault.document.keyset,
            directory = cipher.sealDirectory(directory = directory, header = header, keyset = vault.keyset),
            values = values,
        )
        return written(vault, document, directory)
    }

    suspend fun <T> exclusively(block: suspend () -> T): T = files.exclusively(block)

    suspend fun rotated(vault: OpenVault): OpenVault {
        vault.guarded.commit()
        val guarded = vault.guarded.takeUnless { vault.guard.isRenewable } ?: vault.guard.create()
        val keyset = cipher.createKeyset()
        val next = keeping(vault, guarded, keyset) {
            rekeyed(vault = vault, guarded = guarded, keyset = keyset, values = resealed(vault, keyset))
        }
        if (vault.guard.isRenewable) vault.guarded.wipe()
        cipher.wipe(vault.keyset)
        return next
    }

    suspend fun reprotected(vault: OpenVault): OpenVault {
        val document = vault.document
        val checked = vault.guard.open(document.header.parameters) { service ->
            cipher.isOpening(wrapped = document.keyset, service = service, vaultId = document.header.vaultId)
        }
        checked.wipe()
        val guarded = vault.guard.create()
        val next = keeping(vault, guarded, vault.keyset) {
            rekeyed(vault = vault, guarded = guarded, keyset = vault.keyset, values = document.values)
        }
        vault.guarded.wipe()
        return next
    }

    suspend fun forget() {
        val guard = guards.forNew()
        files.exclusively {
            guard.forget()
            files.delete()
        }
    }

    fun wipe(vault: OpenVault) {
        vault.guarded.wipe()
        vault.directory.auditKey.destroy()
        cipher.wipe(vault.keyset)
    }

    private suspend fun followed(vault: OpenVault, document: VaultDocument, stamp: FileStamp): OpenVault {
        val known = vault.document
        if (document.header.revision < known.header.revision) refuse(SecretFailure.Rollback)
        val directory = directoryOf(document, vault.keyset)
        vault.directory.auditKey.destroy()
        return OpenVault(
            document = document,
            directory = directory,
            keyset = vault.keyset,
            guard = vault.guard,
            guarded = vault.guarded,
            stamp = stamp,
        )
    }

    private suspend fun <T> held(isHeld: Boolean, block: suspend () -> T): T {
        if (isHeld) return block()
        return files.exclusively(block)
    }

    private suspend fun created(): OpenVault? {
        if (files.stamp() != null) return null
        val guard = guards.forNew()
        if (guard.isKnown()) refuse(SecretFailure.Vanished)
        val guarded = guard.create()
        val keyset = cipher.createKeyset()
        val directory = Directory(
            auditKey = SecretBytes.random(size = Directory.AUDIT_KEY_BYTES, random = random),
            entries = emptyMap(),
        )
        val header = VaultHeader(
            vaultId = ByteString(random.bytes(VaultHeader.ID_BYTES)),
            protection = guard.protection,
            parameters = guarded.parameters,
            revision = 1,
        )
        val document = VaultDocument(
            header = header,
            keyset = cipher.wrap(keyset = keyset, service = guarded.service, vaultId = header.vaultId),
            directory = cipher.sealDirectory(directory = directory, header = header, keyset = keyset),
            values = emptyMap(),
        )
        val draft = OpenVault(
            document = document,
            directory = directory,
            keyset = keyset,
            guard = guard,
            guarded = guarded,
            stamp = null,
        )
        return written(draft, document, directory)
    }

    private suspend fun opened(kept: KeptVault, isRestored: Boolean, isHeld: Boolean): OpenVault? {
        val document = kept.document
        val header = document.header
        val guard = guards.trusted(header.protection)
        val guarded = guard.open(header.parameters) { service ->
            cipher.isOpening(wrapped = document.keyset, service = service, vaultId = header.vaultId)
        }
        var keyset: Keyset? = null
        var accepted: OpenVault? = null
        try {
            val found = cipher.unwrap(wrapped = document.keyset, service = guarded.service, vaultId = header.vaultId)
            keyset = found
            val vault = OpenVault(
                document = document,
                directory = directoryOf(document, found),
                keyset = found,
                guard = guard,
                guarded = guarded,
                stamp = kept.stamp,
            )
            accepted = accepted(vault = vault, isRestored = isRestored, isHeld = isHeld)
            return accepted
        } finally {
            if (accepted == null) {
                guarded.wipe()
                keyset?.let(cipher::wipe)
            }
        }
    }

    private tailrec suspend fun accepted(vault: OpenVault, isRestored: Boolean, isHeld: Boolean): OpenVault? {
        val revision = vault.document.header.revision
        val recorded = recordedOf(vault, isRestored)
        if (recorded == revision) return vault
        val settled = held(isHeld) { settled(vault, isRestored) }
        if (settled != null) return settled
        val current = refreshed(vault, isForced = true) ?: return null
        return accepted(vault = current, isRestored = isRestored, isHeld = isHeld)
    }

    private suspend fun settled(vault: OpenVault, isRestored: Boolean): OpenVault? {
        if (files.stamp() != vault.stamp) return null
        val revision = vault.document.header.revision
        val recorded = recordedOf(vault, isRestored)
        if (recorded > revision && !isRestored) refuse(SecretFailure.Rollback)
        if (recorded > revision) return overtaking(vault, recorded)
        remember(vault)
        return vault
    }

    private suspend fun recordedOf(vault: OpenVault, isRestored: Boolean): Long {
        val header = vault.document.header
        val ledger = vault.guarded.ledger ?: return header.revision
        val found = guarded { ledger.current(header.vaultId) }
        val failure = (found as? Outcome.Failure)?.failure
        val isOther = failure == SecretFailure.Rollback && isRestored
        if (failure != null && !isOther) refuse(failure)
        return (found as? Outcome.Success)?.value ?: 0
    }

    private suspend fun overtaking(vault: OpenVault, recorded: Long): OpenVault {
        val old = vault.document.header
        val header = VaultHeader(
            vaultId = old.vaultId,
            protection = old.protection,
            parameters = old.parameters,
            revision = recorded + 1,
        )
        val document = VaultDocument(
            header = header,
            keyset = vault.document.keyset,
            directory = cipher.sealDirectory(directory = vault.directory, header = header, keyset = vault.keyset),
            values = vault.document.values,
        )
        return written(vault, document, vault.directory)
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

    private suspend fun keeping(
        vault: OpenVault,
        guarded: Guarded,
        keyset: Keyset,
        block: suspend () -> OpenVault,
    ): OpenVault {
        var isKept = false
        try {
            val next = block()
            isKept = true
            return next
        } finally {
            if (!isKept && guarded !== vault.guarded) guarded.wipe()
            if (!isKept && keyset !== vault.keyset) cipher.wipe(keyset)
        }
    }

    private suspend fun rekeyed(
        vault: OpenVault,
        guarded: Guarded,
        keyset: Keyset,
        values: Map<ByteString, ByteString>,
    ): OpenVault {
        val header = vault.document.header.next(parameters = guarded.parameters)
        val document = VaultDocument(
            header = header,
            keyset = cipher.wrap(keyset = keyset, service = guarded.service, vaultId = header.vaultId),
            directory = cipher.sealDirectory(directory = vault.directory, header = header, keyset = keyset),
            values = values,
        )
        val draft = OpenVault(
            document = document,
            directory = vault.directory,
            keyset = keyset,
            guard = vault.guard,
            guarded = guarded,
            stamp = null,
        )
        return written(draft, document, vault.directory)
    }

    private suspend fun written(vault: OpenVault, document: VaultDocument, directory: Directory): OpenVault =
        withContext(NonCancellable) {
            val stamp = files.write(document.encoded())
            val next = OpenVault(
                document = document,
                directory = directory,
                keyset = vault.keyset,
                guard = vault.guard,
                guarded = vault.guarded,
                stamp = stamp,
            )
            remember(next)
            next
        }

    private suspend fun remember(vault: OpenVault) {
        val header = vault.document.header
        val remembered = guarded {
            vault.guarded.commit()
            vault.guarded.ledger?.record(vaultId = header.vaultId, revision = header.revision)
        }
        if (remembered is Outcome.Failure) telemetry.unremembered(remembered.failure)
    }

    private suspend fun directoryOf(document: VaultDocument, keyset: Keyset): Directory {
        val directory = cipher.openDirectory(sealed = document.directory, header = document.header, keyset = keyset)
        val ids = directory.entries.values.mapTo(HashSet()) { entry -> entry.id }
        if (ids != document.values.keys) refuse(SecretFailure.Damaged)
        return directory
    }
}
