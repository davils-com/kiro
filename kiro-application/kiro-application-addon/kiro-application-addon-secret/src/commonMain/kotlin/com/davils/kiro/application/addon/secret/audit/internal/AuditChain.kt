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
package com.davils.kiro.application.addon.secret.audit.internal

import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.algorithm.DigestAlgorithm
import com.davils.krypt.core.algorithm.MacAlgorithm
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.primitive.key.SecretKey
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.toHexString

private const val HASH_LENGTH: Int = 96

internal class AuditChain(private val crypto: Crypto) {
    suspend fun linked(body: String, previous: String): String {
        val digest = crypto.digests.digest(
            data = "$previous $body".encodeToByteString(),
            algorithm = DigestAlgorithm.Sha384,
        )
        return "$body ${digest.toHexString()}"
    }

    suspend fun sealOf(previous: String, key: SecretBytes): String {
        val secret = SecretKey.of(key)
        val mac = crypto.macs.mac(
            key = secret,
            data = previous.encodeToByteString(),
            algorithm = MacAlgorithm.HmacSha384,
        )
        secret.destroy()
        return mac.toHexString()
    }

    fun hashOf(line: String?): String {
        val hash = line.orEmpty().substringAfterLast(' ')
        return hash.takeIf { found -> found.length == HASH_LENGTH } ?: GENESIS
    }

    companion object {
        val GENESIS: String = "0".repeat(HASH_LENGTH)
    }
}
