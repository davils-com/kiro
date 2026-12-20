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
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.refuse
import kotlinx.io.bytestring.ByteString

private const val MAX_KEYSET: Int = 65_536

private const val SEAL_OVERHEAD: Int = 256

internal class VaultDocument(
    val header: VaultHeader,
    val keyset: ByteString,
    val directory: ByteString,
    val values: Map<ByteString, ByteString>,
) {
    fun encoded(): ByteString {
        val writer = ByteWriter()
        writer.raw(header.encoded())
        writer.block(keyset)
        writer.block(directory)
        writer.int(values.size)
        values.forEach { [id, value] ->
            writer.raw(id)
            writer.block(value)
        }
        return writer.written()
    }

    companion object {
        fun read(bytes: ByteString): VaultDocument {
            val reader = ByteReader(bytes.toByteArray())
            val document = VaultDocument(
                header = VaultHeader.read(reader),
                keyset = reader.block(MAX_KEYSET),
                directory = reader.block(Limits.MAX_VAULT_BYTES),
                values = valuesOf(reader),
            )
            if (!reader.isAtEnd) refuse(SecretFailure.Damaged)
            return document
        }

        private fun valuesOf(reader: ByteReader): Map<ByteString, ByteString> {
            val count = reader.int()
            if (count !in 0..Limits.MAX_SECRETS) refuse(SecretFailure.Damaged)
            val values = LinkedHashMap<ByteString, ByteString>()
            repeat(count) {
                val id = reader.raw(VaultHeader.ID_BYTES)
                val replaced = values.put(id, reader.block(Limits.MAX_SECRET_BYTES + SEAL_OVERHEAD))
                if (replaced != null) refuse(SecretFailure.Damaged)
            }
            return values
        }
    }
}
