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

import com.davils.kiro.application.addon.secret.document.internal.ByteReader
import com.davils.kiro.application.addon.secret.document.internal.ByteWriter
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.hexToByteString
import kotlinx.io.bytestring.toHexString

private const val SEAL_BYTES: Int = 48

internal class RevisionNote(val vaultId: ByteString, val revision: Long, val seal: String? = null) {
    fun packed(): SecretBytes {
        val writer = ByteWriter()
        writer.raw(vaultId)
        writer.long(revision)
        seal?.let { hash -> writer.raw(hash.hexToByteString()) }
        return SecretBytes.copyOf(writer.written())
    }

    companion object {
        fun read(note: SecretBytes): RevisionNote {
            val reader = note.use { secret -> secret.reveal { bytes -> ByteReader(bytes.copyOf()) } }
            val vaultId = reader.raw(VaultHeader.ID_BYTES)
            val revision = reader.long()
            val seal = reader.takeUnless { found -> found.isAtEnd }?.raw(SEAL_BYTES)
            return RevisionNote(vaultId = vaultId, revision = revision, seal = seal?.toHexString())
        }
    }
}
