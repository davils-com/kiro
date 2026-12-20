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

import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.toHexString

internal class BrowserKeyService(private val store: String, private val id: String) : KeyManagementService {
    override val keyUri: String get() = "webcrypto://$id"

    override suspend fun encrypt(plaintext: SecretBytes, associatedData: ByteString): ByteString {
        val text = plaintext.reveal { bytes -> bytes.toHexString() }
        val sealed = BrowserKeys.encrypt(store = store, id = id, text = text, context = associatedData.toHexString())
        return ByteString(sealed.hexToByteArray())
    }

    override suspend fun decrypt(ciphertext: ByteString, associatedData: ByteString): SecretBytes? {
        val opened = BrowserKeys.decrypt(
            store = store,
            id = id,
            sealed = ciphertext.toHexString(),
            context = associatedData.toHexString(),
        )
        return opened?.let { text -> SecretBytes.adopt(text.hexToByteArray()) }
    }

    override fun toString(): String = "BrowserKeyService"
}
