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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated

/**
 * The bounds and the encoding of keys, names and values of the registry, as `winreg.h` and the limits of the
 * registry describe them.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object RegistryFormat {
    /**
     * `REG_SZ`.
     *
     * @since 1.0.0
     */
    public const val TEXT: Int = 1

    /**
     * `REG_EXPAND_SZ`.
     *
     * @since 1.0.0
     */
    public const val EXPANDABLE_TEXT: Int = 2

    /**
     * `REG_BINARY`.
     *
     * @since 1.0.0
     */
    public const val BINARY: Int = 3

    /**
     * `REG_DWORD`.
     *
     * @since 1.0.0
     */
    public const val NUMBER: Int = 4

    /**
     * The most bytes of a value Kiro reads or writes.
     *
     * @since 1.0.0
     */
    public const val MAX_DATA: Int = 65_536

    /**
     * The most characters of the path of a key.
     *
     * @since 1.0.0
     */
    public const val MAX_KEY: Int = 512

    /**
     * The most characters of one part of the path of a key.
     *
     * @since 1.0.0
     */
    public const val MAX_KEY_PART: Int = 255

    /**
     * The most characters of the name of a value.
     *
     * @since 1.0.0
     */
    public const val MAX_NAME: Int = 16_383

    internal const val SUCCESS: Int = 0

    internal const val NOT_FOUND: Int = 2

    internal const val MORE_DATA: Int = 234

    internal const val UNSUPPORTED_TYPE: Int = 1_630

    private const val NUMBER_SIZE: Int = 4

    private const val BYTE_BITS: Int = 8

    private const val BYTE_MASK: Int = 0xFF

    private val Unfit: Set<Int> = setOf(MORE_DATA, UNSUPPORTED_TYPE)

    private val decoders: Map<Int, (ByteArray) -> RegistryValue> = mapOf(
        TEXT to { bytes -> RegistryValue.Text(decodedText(bytes)) },
        EXPANDABLE_TEXT to { bytes -> RegistryValue.Text(decodedText(bytes)) },
        NUMBER to { bytes -> RegistryValue.Number(numberOf(bytes)) },
        BINARY to { bytes -> RegistryValue.Binary(bytes) },
    )

    /**
     * Checks a key and a name.
     *
     * @param key the path of the key.
     * @param name the name of the value.
     * @throws IllegalArgumentException if either breaks a bound or holds a null character.
     * @since 1.0.0
     */
    public fun check(key: String, name: String) {
        val parts = key.split('\\')
        val isKey = key.length in 1..MAX_KEY && parts.all { part -> part.length in 1..MAX_KEY_PART }
        require(isKey && '\u0000' !in key) { "A key of the registry breaks its bounds" }
        require(name.length <= MAX_NAME && '\u0000' !in name) { "A name of the registry breaks its bounds" }
    }

    /**
     * Encodes a value as the registry stores it.
     *
     * @param value the value.
     * @return the kind and the bytes.
     * @throws IllegalArgumentException if a text holds a null character, the bytes are larger than [MAX_DATA] or the
     *   value is [RegistryValue.Unreadable].
     * @since 1.0.0
     */
    public fun encoded(value: RegistryValue): Pair<Int, ByteArray> {
        val encoded = when (value) {
            is RegistryValue.Text -> TEXT to textOf(value.value)
            is RegistryValue.Number -> NUMBER to bytesOf(value.value)
            is RegistryValue.Binary -> BINARY to value.bytes
            RegistryValue.Unreadable -> throw IllegalArgumentException("A value of the registry cannot be read")
        }
        require(encoded.second.size <= MAX_DATA) { "A value of the registry is too large" }
        return encoded
    }

    /**
     * Decodes a value the registry returned.
     *
     * @param type the kind.
     * @param bytes the bytes.
     * @return the value.
     * @throws IllegalStateException if the kind is none of the four or the bytes do not fit it.
     * @since 1.0.0
     */
    public fun decoded(type: Int, bytes: ByteArray): RegistryValue {
        check(bytes.size <= MAX_DATA) { "A value of the registry is too large" }
        val decode = decoders[type] ?: error("A value of the registry has another kind")
        return decode(bytes)
    }

    internal fun found(status: Int, type: Int, bytes: () -> ByteArray): RegistryValue? {
        if (status == NOT_FOUND) return null
        check(status == SUCCESS || status in Unfit) { "The registry refused to read a value" }
        val read = isolated { bytes.takeIf { status == SUCCESS }?.let { found -> decoded(type, found()) } }
        return read.getOrNull() ?: RegistryValue.Unreadable
    }

    private fun bytesOf(number: Int): ByteArray =
        ByteArray(NUMBER_SIZE) { index -> (number ushr index * BYTE_BITS).toByte() }

    private fun textOf(text: String): ByteArray {
        require('\u0000' !in text) { "A text of the registry holds a null character" }
        return (text + '\u0000').toByteArray(Charsets.UTF_16LE)
    }

    private fun decodedText(bytes: ByteArray): String {
        check(bytes.size % Char.SIZE_BYTES == 0) { "A text of the registry has an odd size" }
        val text = bytes.toString(Charsets.UTF_16LE).trimEnd('\u0000')
        check('\u0000' !in text) { "A text of the registry holds a null character" }
        return text
    }

    private fun numberOf(bytes: ByteArray): Int {
        check(bytes.size == NUMBER_SIZE) { "A number of the registry has another size" }
        return bytes.foldIndexed(0) { index, found, byte ->
            found or (byte.toInt() and BYTE_MASK shl index * BYTE_BITS)
        }
    }
}
