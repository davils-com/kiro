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

import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.audit.internal.AuditAnchor
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.guard.internal.Guarded
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuard
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuards
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val patience: Duration = 5.seconds

internal class VaultStore(
    private val files: VaultFiles,
    private val cipher: VaultCipher,
    private val guards: KeyGuards,
    private val drafts: VaultDrafts,
    private val audit: AuditLog,
    private val telemetry: SecretTelemetry,
) {
    private val keeper: VaultKeeper = VaultKeeper(files, guards, telemetry)

    private val opener: VaultOpener = VaultOpener(
        files = files,
        cipher = cipher,
        guards = guards,
        drafts = drafts,
        keeper = keeper,
        audit = audit,
        telemetry = telemetry,
    )

    val isUntold: Boolean get() = keeper.isUntold

    suspend fun open(isRestored: Boolean = false, isHeld: Boolean = false): OpenVault = opener.open(isRestored, isHeld)

    suspend fun refreshed(vault: OpenVault, isHeld: Boolean = false): OpenVault? = opener.refreshed(vault, isHeld)

    suspend fun save(
        vault: OpenVault,
        directory: Directory = vault.directory,
        values: Map<ByteString, ByteString> = vault.document.values,
    ): OpenVault = keeper.written(
        drafts.changed(vault = vault, header = vault.header.next(), directory = directory, values = values),
    )

    suspend fun <T> exclusively(block: suspend () -> T): T = files.exclusively(block)

    suspend fun rotated(vault: OpenVault): OpenVault {
        vault.guarded.commit()
        val guarded = vault.guarded.takeUnless { vault.guard.isRenewable } ?: vault.guard.create(vault.vaultId)
        return rekeyed(vault, guarded)
    }

    fun assure() {
        keeper.assure()
    }

    suspend fun reprotected(vault: OpenVault): OpenVault {
        val checked = vault.guard.open(vault.header, isHeld = true) { service ->
            cipher.isOpening(wrapped = vault.document.keyset, service = service, vaultId = vault.vaultId)
        }
        checked?.wipe()
        return rekeyed(vault, vault.guard.create(vault.vaultId))
    }

    suspend fun renewed(isCutOffAccepted: Boolean, onReady: suspend () -> Unit): OpenVault {
        val isCutOff = formerOf()?.protection == Protection.Keychain && guards.isCutOff()
        if (isCutOff && !isCutOffAccepted) refuse(SecretFailure.Unavailable)
        val guard = guards.forNew()
        val vaultId = drafts.newId()
        val guarded = guard.create(vaultId)
        return replacing(guard = guard, guarded = guarded, vaultId = vaultId, onReady = onReady)
    }

    suspend fun anchorOf(vault: OpenVault): AuditAnchor? {
        val told = vault.guarded.ledger?.sealOf(vault.vaultId)
        return anchorOf(vault, told)
    }

    suspend fun seal(vault: OpenVault): OpenVault? {
        var anchored: OpenVault? = null
        val sealed = guarded {
            withTimeoutOrNull(patience) { files.exclusively { isAnchored(vault) { next -> anchored = next } } }
        }
        if (sealed.getOrNull() != true) sealAlone(vault)
        return anchored
    }

    suspend fun tell(vault: OpenVault) {
        keeper.tell(vault)
    }

    suspend fun sealAlone(vault: OpenVault) {
        val _ = audit.seal(vault.directory.auditKey, anchor = null)
    }

    fun wipe(vault: OpenVault) {
        vault.guarded.wipe()
        vault.directory.auditKey.destroy()
        cipher.wipe(vault.keyset)
    }

    private suspend fun isAnchored(vault: OpenVault, onAnchored: (OpenVault) -> Unit): Boolean {
        val current = refreshed(vault, isHeld = true) ?: return false
        try {
            val known = anchorOf(current, keeper.toldOf(current))
            val anchor = audit.seal(current.directory.auditKey, known)
            if (anchor != null) {
                val directory = current.directory.anchored(anchor)
                val header = current.header.next().takeIf { current.header.isFormer } ?: current.header.same()
                val next = drafts.changed(vault = current, header = header, directory = directory)
                keeper.sealed(next)
                onAnchored(next)
            }
            return true
        } finally {
            if (current.directory.auditKey !== vault.directory.auditKey) current.directory.auditKey.destroy()
        }
    }

    private fun anchorOf(vault: OpenVault, told: String?): AuditAnchor? {
        val kept = vault.directory.audit ?: told?.let { _ -> AuditAnchor(start = null, seal = null) }
        return kept?.with(told)
    }

    private suspend fun rekeyed(vault: OpenVault, guarded: Guarded): OpenVault {
        var draft: OpenVault? = null
        var next: OpenVault? = null
        val isReplaced = guarded !== vault.guarded
        try {
            val drafted = drafts.rekeyed(vault, guarded)
            draft = drafted
            next = keeper.written(drafted)
            return next
        } finally {
            val left = vault.takeIf { next != null } ?: draft
            left?.let { found -> cipher.wipe(found.keyset) }
            if (isReplaced) (vault.guarded.takeIf { next != null } ?: guarded).wipe()
        }
    }

    private suspend fun replacing(
        guard: KeyGuard,
        guarded: Guarded,
        vaultId: ByteString,
        onReady: suspend () -> Unit,
    ): OpenVault {
        var isBegun = false
        var next: OpenVault? = null
        try {
            onReady()
            next = files.exclusively {
                audit.startOver()
                isBegun = true
                val leaving = leavingOf()
                files.unmark()
                opener.released(opener.begun(guard = guard, guarded = guarded, vaultId = vaultId, leaving = leaving))
            }
            return next
        } finally {
            if (!isBegun) withContext(NonCancellable) { opener.discard(guard, vaultId) }
            if (next == null) guarded.wipe()
        }
    }

    private suspend fun formerOf(): FormerVault? {
        val mark = files.mark()
        guards.follow(mark)
        val read = guarded { files.read() }
        val failure = read.failureOrNull()
        if (failure != null && failure != SecretFailure.Damaged) refuse(failure)
        val header = read.getOrNull()?.run { document.header }
        val isAgreed = mark == null || header == null || mark.vaultId == header.vaultId
        val kept = header?.let { found -> FormerVault(found.vaultId, found.protection, isAgreed) }
        return kept ?: mark?.let { found -> FormerVault(found.vaultId, found.protection, isAgreed) }
    }

    private suspend fun leavingOf(): ByteString? {
        val old = formerOf() ?: return null
        if (!old.isAgreed) telemetry.disagreed()
        val isLeaving = old.isAgreed && guards.isOurs(old)
        return old.vaultId.takeIf { isLeaving }
    }
}
