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

import com.davils.kiro.platform.audio.AudioFailureReason

internal class BitReader(private val bytes: ByteArray, start: Int, private val end: Int) : BitSource {
    private var index = start * BYTE_BITS

    val bitsLeft: Int get() = end * BYTE_BITS - index

    val position: Int get() = index

    override fun bit(): Int {
        if (index >= end * BYTE_BITS) throw AudioException(AudioFailureReason.Damaged)
        val value = bytes[index shr BYTE_SHIFT].toInt() shr LAST_BIT - (index and LAST_BIT) and 1
        index++
        return value
    }

    fun bits(count: Int): Int = long(count).toInt()

    fun long(count: Int): Long {
        if (count > bitsLeft) throw AudioException(AudioFailureReason.Damaged)
        var value = 0L
        var left = count
        while (left > 0) {
            val within = index and LAST_BIT
            val taken = minOf(a = left, b = BYTE_BITS - within)
            val byte = bytes[index shr BYTE_SHIFT].toInt() and BYTE_MASK
            val part = byte shr BYTE_BITS - within - taken and (1 shl taken) - 1
            value = value shl taken or part.toLong()
            index += taken
            left -= taken
        }
        return value
    }

    fun signed(count: Int): Long {
        if (count == 0) return 0L
        val unused = Long.SIZE_BITS - count
        return long(count) shl unused shr unused
    }

    fun unary(): Int {
        var count = 0
        while (bit() == 0) count++
        return count
    }

    fun skip(count: Int) {
        if (count > bitsLeft) throw AudioException(AudioFailureReason.Damaged)
        index += count
    }

    fun moveTo(position: Int) {
        index = position
    }

    fun align() {
        index = index + LAST_BIT and LAST_BIT.inv()
    }

    private companion object {
        const val BYTE_BITS: Int = 8
        const val BYTE_SHIFT: Int = 3
        const val LAST_BIT: Int = 7
        const val BYTE_MASK: Int = 0xFF
    }
}
