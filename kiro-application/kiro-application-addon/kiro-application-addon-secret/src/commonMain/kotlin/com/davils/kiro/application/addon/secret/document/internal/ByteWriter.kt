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

import kotlinx.io.bytestring.ByteString

private const val INITIAL: Int = 256

private const val BYTE_BITS: Int = 8

internal class ByteWriter {
    private var bytes: ByteArray = ByteArray(INITIAL)
    private var size: Int = 0

    fun byte(value: Int) {
        raw(byteArrayOf(value.toByte()))
    }

    fun int(value: Int) {
        raw(ByteArray(Int.SIZE_BYTES) { index -> (value ushr shiftOf(Int.SIZE_BYTES, index)).toByte() })
    }

    fun long(value: Long) {
        raw(ByteArray(Long.SIZE_BYTES) { index -> (value ushr shiftOf(Long.SIZE_BYTES, index)).toByte() })
    }

    fun raw(value: ByteArray) {
        if (size + value.size > bytes.size) grow(size + value.size)
        value.copyInto(destination = bytes, destinationOffset = size)
        size += value.size
    }

    fun raw(value: ByteString) {
        raw(value.toByteArray())
    }

    fun block(value: ByteString) {
        int(value.size)
        raw(value)
    }

    fun written(): ByteString = ByteString(data = bytes, startIndex = 0, endIndex = size)

    fun wipe() {
        bytes.fill(0)
        size = 0
    }

    private fun grow(needed: Int) {
        val old = bytes
        bytes = old.copyOf(maxOf(a = needed, b = old.size * 2))
        old.fill(0)
    }

    private fun shiftOf(width: Int, index: Int): Int = (width - 1 - index) * BYTE_BITS
}
