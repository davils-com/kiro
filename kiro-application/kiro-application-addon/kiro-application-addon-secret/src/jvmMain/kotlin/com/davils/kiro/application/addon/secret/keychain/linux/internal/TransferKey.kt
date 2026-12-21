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
package com.davils.kiro.application.addon.secret.keychain.linux.internal

import java.math.BigInteger
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val AES: String = "AES"

private const val CIPHER: String = "AES/CBC/PKCS5Padding"

private const val MAC: String = "HmacSHA256"

private const val HASH_BYTES: Int = 32

private const val KEY_BYTES: Int = 16

private const val PRIME_BYTES: Int = 128

private const val HEX: Int = 16

internal class TransferKey private constructor(private val key: ByteArray) {
    fun encrypted(value: ByteArray, parameters: ByteArray): ByteArray =
        cipherOf(Cipher.ENCRYPT_MODE, parameters).doFinal(value)

    fun decrypted(value: ByteArray, parameters: ByteArray): ByteArray =
        cipherOf(Cipher.DECRYPT_MODE, parameters).doFinal(value)

    fun wipe() {
        key.fill(0)
    }

    private fun cipherOf(mode: Int, parameters: ByteArray): Cipher {
        val cipher = Cipher.getInstance(CIPHER)
        cipher.init(mode, SecretKeySpec(key, AES), IvParameterSpec(parameters))
        return cipher
    }

    class Offer(random: SecureRandom) {
        private val secret: BigInteger = BigInteger(PRIME_BYTES * Byte.SIZE_BITS - 1, random)

        val publicKey: ByteArray = padded(BigInteger.TWO.modPow(secret, prime))

        fun agreed(peer: ByteArray): TransferKey {
            val other = BigInteger(1, peer)
            val isSound = other > BigInteger.ONE && other < prime - BigInteger.ONE
            require(isSound) { "The service offers a key that protects nothing" }
            val shared = padded(other.modPow(secret, prime))
            val extracted = mac(key = ByteArray(HASH_BYTES), data = shared)
            val expanded = mac(key = extracted, data = byteArrayOf(1))
            listOf(shared, extracted).forEach { bytes -> bytes.fill(0) }
            return TransferKey(expanded.copyOf(KEY_BYTES))
        }
    }

    companion object {
        const val ALGORITHM: String = "dh-ietf1024-sha256-aes128-cbc-pkcs7"

        const val PARAMETER_BYTES: Int = 16

        private val prime: BigInteger = BigInteger(
            "FFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD129024E088A67CC74" +
                "020BBEA63B139B22514A08798E3404DDEF9519B3CD3A431B302B0A6DF25F1437" +
                "4FE1356D6D51C245E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED" +
                "EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE65381FFFFFFFFFFFFFFFF",
            HEX,
        )

        private fun padded(number: BigInteger): ByteArray {
            val bytes = number.toByteArray()
            val significant = bytes.dropWhile { byte -> byte == 0.toByte() }
            return ByteArray(PRIME_BYTES - significant.size) + significant.toByteArray()
        }

        private fun mac(key: ByteArray, data: ByteArray): ByteArray {
            val mac = Mac.getInstance(MAC)
            mac.init(SecretKeySpec(key, MAC))
            return mac.doFinal(data)
        }
    }
}
