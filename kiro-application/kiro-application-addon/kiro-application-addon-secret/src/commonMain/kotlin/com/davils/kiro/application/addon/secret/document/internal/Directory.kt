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
package com.davils.kiro.application.addon.secret.document.internal

import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.SecretDescription
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.audit.internal.AuditAnchor
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.isNotEmpty
import kotlinx.io.bytestring.toHexString
import kotlin.time.Instant

private const val NEVER: Long = Long.MIN_VALUE

private const val HASH_BYTES: Int = 48

internal class Directory(
    val auditKey: SecretBytes,
    val entries: Map<SecretName, DirectoryEntry>,
    val audit: AuditAnchor? = null,
    val leaving: ByteString? = null,
) {
    fun with(entry: DirectoryEntry): Directory = changed(entries = entries + (entry.description.name to entry))

    fun without(name: SecretName): Directory = changed(entries = entries - name)

    fun anchored(audit: AuditAnchor): Directory = changed(audit = audit)

    fun released(): Directory = changed(leaving = null)

    fun encoded(): ByteString {
        val writer = ByteWriter()
        auditKey.reveal { bytes -> writer.raw(bytes) }
        writer.int(entries.size)
        entries.values.forEach { entry -> write(writer, entry) }
        val anchor = audit ?: leaving?.let { _ -> AuditAnchor(start = null, seal = null) }
        anchor?.let { found -> write(writer, found) }
        leaving?.let { vaultId -> writer.raw(vaultId) }
        val written = writer.written()
        writer.wipe()
        return written
    }

    private fun changed(
        entries: Map<SecretName, DirectoryEntry> = this.entries,
        audit: AuditAnchor? = this.audit,
        leaving: ByteString? = this.leaving,
    ): Directory = Directory(auditKey = auditKey, entries = entries, audit = audit, leaving = leaving)

    private fun write(writer: ByteWriter, entry: DirectoryEntry) {
        val description = entry.description
        writer.block(description.name.value.encodeToByteString())
        writer.raw(entry.id)
        writer.long(description.version)
        writer.long(description.createdAt.toEpochMilliseconds())
        writer.long(description.changedAt.toEpochMilliseconds())
        writer.long(description.expiresAt?.toEpochMilliseconds() ?: NEVER)
    }

    private fun write(writer: ByteWriter, anchor: AuditAnchor) {
        listOf(anchor.start, anchor.seal).forEach { hash ->
            val bytes = hash?.hexToByteArray() ?: ByteArray(0)
            writer.block(ByteString(bytes))
        }
    }

    companion object {
        const val AUDIT_KEY_BYTES: Int = 48

        fun read(bytes: ByteString): Directory {
            val reader = ByteReader(bytes.toByteArray())
            val auditKey = SecretBytes.copyOf(reader.raw(AUDIT_KEY_BYTES))
            val count = reader.int()
            if (count !in 0..Limits.MAX_SECRETS) refuse(SecretFailure.Damaged)
            val entries = List(count) { entryOf(reader) }
            val anchor = anchorOf(reader)
            val leaving = reader.takeUnless { found -> found.isAtEnd }?.raw(VaultHeader.ID_BYTES)
            val byName = entries.associateBy { entry -> entry.description.name }
            val isSound = reader.isAtEnd && byName.size == count
            if (!isSound) refuse(SecretFailure.Damaged)
            return Directory(auditKey = auditKey, entries = byName, audit = anchor, leaving = leaving)
        }

        private fun anchorOf(reader: ByteReader): AuditAnchor? {
            if (reader.isAtEnd) return null
            return AuditAnchor(start = hashOf(reader), seal = hashOf(reader))
        }

        private fun hashOf(reader: ByteReader): String? {
            val bytes = reader.block(HASH_BYTES)
            if (bytes.size != HASH_BYTES && bytes.isNotEmpty()) refuse(SecretFailure.Damaged)
            return bytes.takeIf { found -> found.isNotEmpty() }?.toHexString()
        }

        private fun endOf(time: Long): Instant? =
            time.takeUnless { found -> found == NEVER }?.let(Instant::fromEpochMilliseconds)

        private fun entryOf(reader: ByteReader): DirectoryEntry {
            val text = reader.block(SecretName.MAX_LENGTH)
            val name = SecretName.parseOrNull(text.decodeToString()) ?: refuse(SecretFailure.Damaged)
            val id = reader.raw(VaultHeader.ID_BYTES)
            val description = SecretDescription(
                name = name,
                version = reader.long(),
                createdAt = Instant.fromEpochMilliseconds(reader.long()),
                changedAt = Instant.fromEpochMilliseconds(reader.long()),
                expiresAt = endOf(reader.long()),
            )
            return DirectoryEntry(id = id, description = description)
        }
    }
}
