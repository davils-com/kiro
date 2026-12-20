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
import com.davils.krypt.keyset.kms.LocalKms
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.primitive.key.SecretKey

private const val URI: String = "kiro-vault"

internal class RootKey(val key: SecretKey, crypto: Crypto) {
    val service: KeyManagementService = LocalKms(crypto = crypto, key = key, keyUri = URI)

    companion object {
        const val BYTES: Int = 32

        fun of(bytes: SecretBytes, crypto: Crypto): RootKey = RootKey(key = SecretKey.of(bytes), crypto = crypto)
    }
}
