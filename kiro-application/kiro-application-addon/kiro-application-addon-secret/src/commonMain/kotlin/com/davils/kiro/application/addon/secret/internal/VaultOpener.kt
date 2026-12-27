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
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.document.internal.VaultMark
import com.davils.kiro.application.addon.secret.guard.internal.Guarded
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuard
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuards
import com.davils.kiro.application.addon.secret.guard.internal.Ledger
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.keyset.Keyset
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString

private const val ATTEMPTS: Int = 5

internal class VaultOpener(
    private val files: VaultFiles,
    private val cipher: VaultCipher,
    private val guards: KeyGuards,
    private val drafts: VaultDrafts,
    private val keeper: VaultKeeper,
    private val audit: AuditLog,
    private val telemetry: SecretTelemetry,
) {
    suspend fun open(isRestored: Boolean, isHeld: Boolean): OpenVault =
        attempt(isRestored, isHeld) ?: held(isHeld) { again(isRestored, ATTEMPTS) }

    suspend fun refreshed(vault: OpenVault, isHeld: Boolean): OpenVault? {
        val stamp = files.stamp() ?: refuse(SecretFailure.Vanished)
        if (stamp == vault.stamp && !isHeld) return vault
        val kept = files.read() ?: refuse(SecretFailure.Vanished)
        return vault.takeIf { isSame(kept.document, it) }?.let { same -> followed(same, kept, isHeld) }
    }

    private tailrec suspend fun again(isRestored: Boolean, left: Int): OpenVault {
        if (left == 0) refuse(SecretFailure.Unavailable)
        return attempt(isRestored, isHeld = true) ?: again(isRestored, left - 1)
    }

    private suspend fun attempt(isRestored: Boolean, isHeld: Boolean): OpenVault? {
        val kept = files.read()
        val mark = files.mark()
        guards.follow(mark)
        if (kept == null) return created(isHeld)
        return opened(kept = kept, mark = mark, isRestored = isRestored, isHeld = isHeld)
    }

    private suspend fun created(isHeld: Boolean): OpenVault? {
        val guard = guards.forNew()
        val isKnown = files.isMarked() || guard.isKnown()
        if (files.stamp() != null) return null
        if (isKnown) refuse(SecretFailure.Vanished)
        if (guards.isCrowded()) telemetry.crowded()
        val vaultId = drafts.newId()
        val guarded = guard.create(vaultId)
        var isTaken = false
        var created: OpenVault? = null
        try {
            created = held(isHeld) {
                isTaken = files.stamp() == null && !files.isMarked()
                guarded.takeIf { isTaken }?.let { found -> begun(guard, found, vaultId) }
            }
            if (created != null) telemetry.created()
            return created
        } finally {
            if (!isTaken) withContext(NonCancellable) { discard(guard, vaultId) }
            if (created == null) guarded.wipe()
        }
    }

    suspend fun begun(guard: KeyGuard, guarded: Guarded, vaultId: ByteString, leaving: ByteString? = null): OpenVault {
        val first = drafts.first(
            guard = guard,
            guarded = guarded,
            vaultId = vaultId,
            start = audit.head(),
            leaving = leaving,
        )
        return keeper.begun(first)
    }

    suspend fun released(vault: OpenVault): OpenVault {
        val leaving = vault.directory.leaving ?: return vault
        val released = guarded {
            guards.forget(leaving, vault.guard)
            files.abandon(leaving)
            val directory = vault.directory.released()
            keeper.written(drafts.changed(vault = vault, header = vault.header.next(), directory = directory))
        }
        released.failureOrNull()?.let(telemetry::unforgotten)
        return released.getOrNull() ?: vault
    }

    suspend fun discard(guard: KeyGuard, vaultId: ByteString) {
        val _ = guarded { guard.discard(vaultId) }
    }

    private suspend fun opened(kept: KeptVault, mark: VaultMark?, isRestored: Boolean, isHeld: Boolean): OpenVault? {
        val document = kept.document
        val header = document.header
        val guard = guards.trusted(header.protection)
        val isOther = mark != null && mark.vaultId != header.vaultId && !isRestored
        if (isOther && isHeld) refuse(guards.strangerOf(header))
        val guarded = guard.takeUnless { isOther }?.open(header, isHeld) { service ->
            cipher.isOpening(wrapped = document.keyset, service = service, vaultId = header.vaultId)
        }
        return guarded?.let { found ->
            unwrapped(kept, guard, found) { vault ->
                settled(vault = vault, mark = mark, isRestored = isRestored, isHeld = isHeld)
            }
        }
    }

    private suspend fun unwrapped(
        kept: KeptVault,
        guard: KeyGuard,
        guarded: Guarded,
        settle: suspend (OpenVault) -> OpenVault?,
    ): OpenVault? {
        val document = kept.document
        var keyset: Keyset? = null
        var settled: OpenVault? = null
        try {
            val found = cipher.unwrap(wrapped = document.keyset, service = guarded.service, vaultId = kept.vaultId)
            keyset = found
            val vault = OpenVault(
                document = document,
                directory = directoryOf(document, found),
                keyset = found,
                guard = guard,
                guarded = guarded,
                stamp = kept.stamp,
            )
            settled = settle(vault)
            return settled
        } finally {
            if (settled == null) {
                guarded.wipe()
                keyset?.let(cipher::wipe)
            }
        }
    }

    private suspend fun settled(vault: OpenVault, mark: VaultMark?, isRestored: Boolean, isHeld: Boolean): OpenVault? {
        val isPlaced = guards.isMarked(mark, vault.header) && !files.isStray(vault.header)
        val isSettled = isPlaced && !vault.guarded.isPending && vault.directory.leaving == null
        val isCurrent = isSettled && recordedOf(vault, isRestored) == vault.revision
        return vault.takeIf { isCurrent } ?: held(isHeld) { settledFor(vault, isRestored) }
    }

    private suspend fun settledFor(vault: OpenVault, isRestored: Boolean): OpenVault? {
        val current = vault.takeIf { found -> files.stamp() == found.stamp } ?: reread(vault) ?: return null
        val recorded = recordedOf(current, isRestored)
        if (recorded == Ledger.FINAL) refuse(SecretFailure.KeyLost)
        val isBehind = recorded > current.revision
        if (isBehind && !isRestored) refuse(SecretFailure.Rollback)
        val housed = current.placed(keeper.house(current))
        keeper.mark(housed, files.mark())
        if (!isBehind) keeper.remember(housed)
        val overtaken = housed.takeIf { isBehind }?.let { old -> overtaken(old, recorded) }
        return released(overtaken ?: housed)
    }

    private suspend fun overtaken(vault: OpenVault, recorded: Long): OpenVault {
        val anchor = audit.seal(vault.directory.auditKey, vault.directory.audit)
        val directory = anchor?.let(vault.directory::anchored) ?: vault.directory
        val header = vault.header.at(recorded + 1)
        val written = keeper.written(drafts.changed(vault = vault, header = header, directory = directory))
        if (anchor != null) keeper.tell(written)
        return written
    }

    private suspend fun reread(vault: OpenVault): OpenVault? {
        val kept = files.read()?.takeIf { found -> isSame(found.document, vault) } ?: return null
        val directory = directoryOf(kept.document, vault.keyset)
        vault.directory.auditKey.destroy()
        return vault.with(document = kept.document, directory = directory, stamp = kept.stamp)
    }

    private suspend fun followed(vault: OpenVault, kept: KeptVault, isHeld: Boolean): OpenVault? {
        val document = kept.document
        val known = vault.document
        val isUnchanged = document.directory == known.directory && document.values == known.values
        if (isUnchanged) return vault.placed(kept.stamp)
        val revision = document.header.revision
        val recorded = vault.guarded.ledger?.current(kept.vaultId) ?: 0
        val isBehind = recorded > revision
        if (revision < vault.revision || (isBehind && isHeld)) refuse(SecretFailure.Rollback)
        val next = document.takeUnless { isBehind }?.let { found ->
            vault.with(document = found, directory = directoryOf(found, vault.keyset), stamp = kept.stamp)
        }
        return next ?: files.exclusively { refreshed(vault, isHeld = true) }
    }

    private fun isSame(document: VaultDocument, vault: OpenVault): Boolean =
        document.header.vaultId == vault.vaultId && document.keyset == vault.document.keyset

    private suspend fun recordedOf(vault: OpenVault, isRestored: Boolean): Long {
        val ledger = vault.guarded.ledger ?: return vault.revision
        val found = guarded { ledger.current(vault.vaultId) }
        val failure = found.failureOrNull()
        val isOther = failure == SecretFailure.Rollback && isRestored
        if (failure != null && !isOther) refuse(failure)
        return found.getOrNull() ?: 0
    }

    private suspend fun directoryOf(document: VaultDocument, keyset: Keyset): Directory {
        val directory = cipher.openDirectory(sealed = document.directory, header = document.header, keyset = keyset)
        val ids = directory.entries.values.mapTo(HashSet()) { entry -> entry.id }
        if (ids != document.values.keys) refuse(SecretFailure.Damaged)
        return directory
    }

    private suspend fun <T> held(isHeld: Boolean, block: suspend () -> T): T {
        if (isHeld) return block()
        return files.exclusively(block)
    }
}
