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

import kotlinx.io.bytestring.ByteString

private const val BYTE_BITS: Int = 8

private const val INITIAL_SIZE: Int = 64

internal class WireWriter {
    private var bytes: ByteArray = ByteArray(INITIAL_SIZE)
    private var size: Int = 0

    fun byte(value: Int) {
        ensure(1)
        bytes[size] = value.toByte()
        size += 1
    }

    fun short(value: Int) {
        number(value.toLong(), Short.SIZE_BYTES)
    }

    fun long(value: Long) {
        number(value, Long.SIZE_BYTES)
    }

    fun raw(value: ByteString) {
        ensure(value.size)
        value.copyInto(bytes, destinationOffset = size)
        size += value.size
    }

    fun text(value: String) {
        val encoded = value.encodeToByteArray()
        short(encoded.size)
        ensure(encoded.size)
        encoded.copyInto(bytes, destinationOffset = size)
        size += encoded.size
    }

    fun texts(values: List<String>) {
        short(values.size)
        values.forEach(::text)
    }

    fun toByteString(): ByteString = ByteString(bytes, startIndex = 0, endIndex = size)

    private fun number(value: Long, width: Int) {
        ensure(width)
        for (index in 0 until width) {
            bytes[size + index] = (value shr (width - 1 - index) * BYTE_BITS).toByte()
        }
        size += width
    }

    private fun ensure(extra: Int) {
        if (size + extra <= bytes.size) return
        bytes = bytes.copyOf(newSize = maxOf(a = bytes.size * 2, b = size + extra))
    }
}
