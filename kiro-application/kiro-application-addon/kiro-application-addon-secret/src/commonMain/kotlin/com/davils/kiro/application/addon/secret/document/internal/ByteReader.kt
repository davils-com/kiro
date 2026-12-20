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

import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.refuse
import kotlinx.io.bytestring.ByteString

private const val BYTE_BITS: Int = 8

private const val BYTE_MASK: Long = 0xFF

internal class ByteReader(private val bytes: ByteArray) {
    private var position: Int = 0

    val isAtEnd: Boolean get() = position == bytes.size

    fun byte(): Int = number(1).toInt()

    fun int(): Int = number(Int.SIZE_BYTES).toInt()

    fun long(): Long = number(Long.SIZE_BYTES)

    fun raw(size: Int): ByteString = ByteString(taken(size))

    fun block(limit: Int): ByteString {
        val size = int()
        if (size > limit) refuse(SecretFailure.Damaged)
        return raw(size)
    }

    fun expect(expected: ByteArray) {
        val found = taken(expected.size)
        if (!found.contentEquals(expected)) refuse(SecretFailure.Damaged)
    }

    private fun number(size: Int): Long =
        taken(size).fold(0L) { value, byte -> value shl BYTE_BITS or (byte.toLong() and BYTE_MASK) }

    private fun taken(size: Int): ByteArray {
        val isInside = size in 0..bytes.size - position
        if (!isInside) refuse(SecretFailure.Damaged)
        val start = position
        position += size
        return bytes.copyOfRange(fromIndex = start, toIndex = position)
    }
}
