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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.BitSource

internal class PackedBits(private val bytes: ByteArray, start: Int = 0) : BitSource {
    private val end = bytes.size * BYTE_BITS
    private var index = start * BYTE_BITS

    val isOver: Boolean get() = index > end

    override fun bit(): Int {
        val place = index++
        if (place >= end) return 0
        return bytes[place shr BYTE_SHIFT].toInt() shr (place and LAST_BIT) and 1
    }

    fun isSet(): Boolean = bit() == 1

    fun bits(count: Int): Int {
        var value = 0
        var done = 0
        while (done < count && index < end) {
            val within = index and LAST_BIT
            val taken = minOf(a = count - done, b = BYTE_BITS - within)
            val byte = bytes[index shr BYTE_SHIFT].toInt() and BYTE_MASK
            val part = byte shr within and (1 shl taken) - 1
            value = value or (part shl done)
            index += taken
            done += taken
        }
        index += count - done
        return value
    }

    fun check() {
        if (isOver) throw AudioException(AudioFailureReason.Damaged)
    }

    private companion object {
        const val BYTE_BITS: Int = 8
        const val BYTE_SHIFT: Int = 3
        const val LAST_BIT: Int = 7
        const val BYTE_MASK: Int = 0xFF
    }
}
