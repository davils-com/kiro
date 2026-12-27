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
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString

private const val FORMAT: Int = 1

private const val MAX_SERVICE: Int = 256

private val magic: ByteArray = "KIRM".encodeToByteArray()

private val printable: CharRange = '!'..'~'

internal class VaultMark(val vaultId: ByteString, val protection: Protection, val service: String) {
    fun isOf(header: VaultHeader, service: String): Boolean =
        vaultId == header.vaultId && protection == header.protection && this.service == service

    fun encoded(): ByteString {
        val writer = ByteWriter()
        writer.raw(magic)
        writer.byte(FORMAT)
        writer.raw(vaultId)
        writer.byte(ProtectionCodes.of(protection))
        writer.block(service.encodeToByteString())
        return writer.written()
    }

    companion object {
        const val MAX_BYTES: Int = 512

        fun read(bytes: ByteString): VaultMark {
            val reader = ByteReader(bytes.toByteArray())
            reader.expect(magic)
            val format = reader.byte()
            val vaultId = reader.raw(VaultHeader.ID_BYTES)
            val protection = ProtectionCodes.protectionOf(reader.byte())
            val service = reader.block(MAX_SERVICE).decodeToString()
            val isNamed = service.isNotEmpty() && service.all { character -> character in printable }
            val isSound = format == FORMAT && isNamed && reader.isAtEnd
            if (protection == null || !isSound) refuse(SecretFailure.Damaged)
            return VaultMark(vaultId = vaultId, protection = protection, service = service)
        }
    }
}
