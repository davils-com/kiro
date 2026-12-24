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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class VorbisShape(packet: ByteArray) {
    val format: AudioFormat
    val shortSize: Int
    val longSize: Int

    init {
        ensure(packet.size >= SIZE && packet.little(index = VERSION, size = WORD) == 0L)
        format = formatOf(
            rate = packet.little(index = RATE, size = WORD),
            channels = packet.unsigned(CHANNELS),
            position = 0L,
        )
        val sizes = packet.unsigned(SIZES)
        shortSize = 1 shl (sizes and NIBBLE)
        longSize = 1 shl (sizes shr NIBBLE_BITS)
        ensure(shortSize in SMALLEST..longSize && longSize <= LARGEST)
    }

    fun sizeOf(mode: VorbisMode): Int = longSize.takeIf { mode.isLong } ?: shortSize

    private companion object {
        const val SIZE: Int = 30
        const val WORD: Int = 4
        const val VERSION: Int = 7
        const val CHANNELS: Int = 11
        const val RATE: Int = 12
        const val SIZES: Int = 28
        const val NIBBLE: Int = 0x0F
        const val NIBBLE_BITS: Int = 4
        const val SMALLEST: Int = 64
        const val LARGEST: Int = 8_192
    }
}
