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

import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.refuse
import kotlinx.io.bytestring.ByteString

private const val MAX_PARAMETERS: Int = 1_024

private val magic: ByteArray = "KIRV".encodeToByteArray()

internal class VaultHeader(
    val vaultId: ByteString,
    val protection: Protection,
    val parameters: ByteString,
    val revision: Long,
    private val format: Int = FORMAT,
) {
    val isFormer: Boolean get() = format < FORMAT

    fun encoded(): ByteString {
        val writer = ByteWriter()
        writer.raw(magic)
        writer.byte(format)
        writer.raw(vaultId)
        writer.byte(ProtectionCodes.of(protection))
        writer.block(parameters)
        writer.long(revision)
        return writer.written()
    }

    fun next(parameters: ByteString = this.parameters): VaultHeader =
        at(revision = revision + 1, parameters = parameters)

    fun at(revision: Long, parameters: ByteString = this.parameters): VaultHeader =
        VaultHeader(vaultId = vaultId, protection = protection, parameters = parameters, revision = revision)

    fun same(): VaultHeader = at(revision = revision)

    companion object {
        const val ID_BYTES: Int = 16

        const val FORMAT: Int = 2

        private const val FIRST_FORMAT: Int = 1

        fun read(reader: ByteReader): VaultHeader {
            reader.expect(magic)
            val format = reader.byte()
            if (format !in FIRST_FORMAT..FORMAT) refuse(SecretFailure.Damaged)
            val vaultId = reader.raw(ID_BYTES)
            val protection = ProtectionCodes.protectionOf(reader.byte())
            val parameters = reader.block(MAX_PARAMETERS)
            val revision = reader.long()
            if (protection == null || revision < 1) refuse(SecretFailure.Damaged)
            return VaultHeader(
                vaultId = vaultId,
                protection = protection,
                parameters = parameters,
                revision = revision,
                format = format,
            )
        }
    }
}
