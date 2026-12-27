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

import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretDescription
import com.davils.kiro.application.addon.secret.SecretEvent
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.VaultMaintenance
import com.davils.kiro.application.addon.secret.VaultState
import com.davils.kiro.application.addon.secret.audit.internal.AuditEntries
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kiro.application.addon.secret.document.internal.DirectoryEntry
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.onSuccess
import com.davils.krypt.core.RandomSource
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.flow.StateFlow
import kotlinx.io.bytestring.ByteString
import kotlin.time.Clock
import kotlin.time.Instant

internal class SecretVaultImpl(
    private val session: VaultSession,
    private val store: VaultStore,
    private val cipher: VaultCipher,
    audit: AuditLog,
    private val telemetry: SecretTelemetry,
    private val clock: Clock,
    private val random: RandomSource,
) : SecretVault {
    override val state: StateFlow<VaultState> get() = session.state

    override val protection: Protection? get() = session.protection

    override val maintenance: VaultMaintenance = VaultMaintenanceImpl(session = session, store = store, audit = audit)

    override suspend fun write(
        name: SecretName,
        secret: SecretBytes,
        expiresAt: Instant?,
    ): Outcome<SecretDescription, SecretFailure> {
        val written = session.changing(action = AuditEntries.WRITE, subject = name.value) { vault ->
            val known = vault.directory.entries[name]
            val isFull = known == null && vault.directory.entries.size >= Limits.MAX_SECRETS
            if (isFull || secret.size > Limits.MAX_SECRET_BYTES) refuse(SecretFailure.TooLarge)
            val entry = entryOf(name, known, expiresAt)
            val header = vault.document.header
            val sealed = cipher.sealValue(
                secret = secret,
                entry = entry,
                vaultId = header.vaultId,
                keyset = vault.keyset,
            )
            announce()
            val others = known?.let { found -> vault.document.values - found.id } ?: vault.document.values
            val values = others + (entry.id to sealed)
            replace(store.save(vault = vault, directory = vault.directory.with(entry), values = values))
            entry.description
        }
        return written.onSuccess { description ->
            telemetry.emit { SecretEvent.Written(name = name, version = description.version) }
        }
    }

    override suspend fun <R> readBytes(
        name: SecretName,
        block: suspend (SecretBytes) -> R,
    ): Outcome<R, SecretFailure> {
        val found = session.reading(action = AuditEntries.READ, subject = name.value) { vault ->
            val entry = vault.directory.entries[name] ?: refuse(SecretFailure.NotFound)
            val isOver = entry.description.expiresAt?.let { end -> end <= clock.now() } ?: false
            if (isOver) refuse(SecretFailure.Expired)
            val document = vault.document
            cipher.openValue(
                sealed = document.values[entry.id] ?: refuse(SecretFailure.Damaged),
                entry = entry,
                vaultId = document.header.vaultId,
                keyset = vault.keyset,
            )
        }
        return when (found) {
            is Outcome.Success -> Outcome.Success(found.value.use { bytes -> block(bytes) })
            is Outcome.Failure -> found
        }
    }

    override suspend fun delete(name: SecretName): Outcome<Boolean, SecretFailure> {
        val deleted = session.changing(action = AuditEntries.DELETE, subject = name.value) { vault ->
            val entry = vault.directory.entries[name]
            announce()
            entry?.let { found ->
                val values = vault.document.values - found.id
                replace(store.save(vault = vault, directory = vault.directory.without(name), values = values))
            }
            entry != null
        }
        return deleted.onSuccess { wasThere -> if (wasThere) telemetry.emit { SecretEvent.Deleted(name) } }
    }

    override suspend fun list(): Outcome<List<SecretDescription>, SecretFailure> =
        session.reading(AuditEntries.LIST) { vault ->
            val found = vault.directory.entries
            val entries = found.values.map { entry -> entry.description }
            entries.sortedBy { description -> description.name }
        }

    override suspend fun unlock(): Outcome<Unit, SecretFailure> = session.opening()

    override suspend fun lock() {
        session.lock()
    }

    override fun toString(): String = "SecretVault(state=${state.value}, protection=${protection ?: "none"})"

    private fun entryOf(name: SecretName, known: DirectoryEntry?, expiresAt: Instant?): DirectoryEntry {
        val now = Instant.fromEpochMilliseconds(clock.now().toEpochMilliseconds())
        val before = known?.run { description }
        val description = SecretDescription(
            name = name,
            version = (before?.version ?: 0) + 1,
            createdAt = before?.createdAt ?: now,
            changedAt = now,
            expiresAt = expiresAt?.let { end -> Instant.fromEpochMilliseconds(end.toEpochMilliseconds()) },
        )
        return DirectoryEntry(id = ByteString(random.bytes(VaultHeader.ID_BYTES)), description = description)
    }
}
