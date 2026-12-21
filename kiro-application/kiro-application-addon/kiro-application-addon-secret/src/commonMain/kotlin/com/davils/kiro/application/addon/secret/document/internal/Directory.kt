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
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString
import kotlin.time.Instant

private const val NEVER: Long = Long.MIN_VALUE

internal class Directory(val auditKey: SecretBytes, val entries: Map<SecretName, DirectoryEntry>) {
    fun with(entry: DirectoryEntry): Directory =
        Directory(auditKey = auditKey, entries = entries + (entry.description.name to entry))

    fun without(name: SecretName): Directory = Directory(auditKey = auditKey, entries = entries - name)

    fun encoded(): ByteString {
        val writer = ByteWriter()
        auditKey.reveal { bytes -> writer.raw(bytes) }
        writer.int(entries.size)
        entries.values.forEach { entry -> write(writer, entry) }
        val written = writer.written()
        writer.wipe()
        return written
    }

    private fun write(writer: ByteWriter, entry: DirectoryEntry) {
        val description = entry.description
        writer.block(description.name.value.encodeToByteString())
        writer.raw(entry.id)
        writer.long(description.version)
        writer.long(description.createdAt.toEpochMilliseconds())
        writer.long(description.changedAt.toEpochMilliseconds())
        writer.long(description.expiresAt?.toEpochMilliseconds() ?: NEVER)
    }

    companion object {
        const val AUDIT_KEY_BYTES: Int = 48

        fun read(bytes: ByteString): Directory {
            val reader = ByteReader(bytes.toByteArray())
            val auditKey = SecretBytes.copyOf(reader.raw(AUDIT_KEY_BYTES))
            val count = reader.int()
            if (count !in 0..Limits.MAX_SECRETS) refuse(SecretFailure.Damaged)
            val entries = List(count) { entryOf(reader) }
            val byName = entries.associateBy { entry -> entry.description.name }
            val isSound = reader.isAtEnd && byName.size == count
            if (!isSound) refuse(SecretFailure.Damaged)
            return Directory(auditKey = auditKey, entries = byName)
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
