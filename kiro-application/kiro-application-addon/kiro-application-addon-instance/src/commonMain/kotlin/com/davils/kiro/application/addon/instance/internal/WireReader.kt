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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kore.core.failure.isolated
import kotlinx.io.bytestring.ByteString

private const val BYTE_BITS: Int = 8

private const val BYTE_MASK: Long = 0xFF

private const val MAX_BYTES_PER_CHARACTER: Int = 4

internal class WireReader(private val bytes: ByteString) {
    private var position: Int = 0

    var problem: ForwardRejection? = null
        private set

    fun fail(rejection: ForwardRejection) {
        problem = problem ?: rejection
    }

    fun finish() {
        if (position != bytes.size) fail(ForwardRejection.Malformed)
    }

    fun byte(): Int = number(1).toInt()

    fun short(): Int = number(Short.SIZE_BYTES).toInt()

    fun long(): Long = number(Long.SIZE_BYTES)

    fun raw(size: Int): ByteString {
        val isInside = problem == null && size in 0..bytes.size - position
        if (!isInside) fail(ForwardRejection.Malformed)
        val start = position
        position += size.takeIf { _ -> isInside } ?: 0
        return bytes.substring(startIndex = start, endIndex = position)
    }

    fun text(maxLength: Int): String {
        val size = short()
        if (size > maxLength * MAX_BYTES_PER_CHARACTER) fail(ForwardRejection.TooLarge)
        val encoded = raw(size.takeIf { _ -> problem == null } ?: 0)
        val decoded = isolated { encoded.toByteArray().decodeToString(throwOnInvalidSequence = true) }
        val text = decoded.getOrNull()
        if (text == null) fail(ForwardRejection.Malformed)
        if (text != null && text.length > maxLength) fail(ForwardRejection.TooLarge)
        return text.orEmpty()
    }

    fun texts(maxCount: Int, maxLength: Int): List<String> {
        val count = short()
        if (count > maxCount) fail(ForwardRejection.TooLarge)
        val wanted = count.takeIf { _ -> problem == null } ?: 0
        val read = mutableListOf<String>()
        while (problem == null && read.size < wanted) {
            read += text(maxLength)
        }
        return read
    }

    private fun number(width: Int): Long {
        val taken = raw(width).toByteArray()
        return taken.fold(0L) { value, byte -> value shl BYTE_BITS or (byte.toLong() and BYTE_MASK) }
    }
}
