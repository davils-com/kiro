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

package com.davils.kiro.platform.audio.decode.internal

internal class Checksum(private val width: Int, polynomial: Int) {
    private val top = 1 shl width - 1
    private val mask = -1 ushr Int.SIZE_BITS - width
    private val table = IntArray(ENTRIES) { entry ->
        (0..<BYTE_BITS).fold(entry shl width - BYTE_BITS) { value, _ ->
            val shifted = value shl 1
            (shifted xor polynomial).takeIf { value and top != 0 } ?: shifted
        }
    }

    fun of(bytes: ByteArray, start: Int, end: Int, initial: Int = 0): Int {
        var value = initial
        for (index in start..<end) {
            val entry = value ushr width - BYTE_BITS xor bytes[index].toInt() and BYTE_MASK
            value = value shl BYTE_BITS xor table[entry]
        }
        return value and mask
    }

    companion object {
        private const val ENTRIES: Int = 256
        private const val BYTE_BITS: Int = 8
        private const val BYTE_MASK: Int = 0xFF

        val FlacHeader: Checksum = Checksum(width = 8, polynomial = 0x07)
        val FlacFrame: Checksum = Checksum(width = 16, polynomial = 0x8005)
        val OggPage: Checksum = Checksum(width = 32, polynomial = 0x04C11DB7)
    }
}
