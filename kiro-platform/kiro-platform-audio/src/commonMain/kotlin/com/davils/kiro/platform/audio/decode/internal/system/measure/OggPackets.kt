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

package com.davils.kiro.platform.audio.decode.internal.system.measure

import com.davils.kiro.platform.audio.decode.internal.unsigned

internal object OggPackets {
    private const val MARK: String = "OggS"
    private const val HEAD: Int = 27
    private const val FLAGS: Int = 5
    private const val FULL: Int = 255
    private const val OPUS: String = "OpusHead"
    private const val CHANNELS: Int = 9

    fun measure(bytes: ByteArray): Measure? {
        if (!bytes.names(at = 0, name = MARK)) return null
        var seconds = 0.0
        var channels = 1
        for (at in 0..bytes.size - HEAD) {
            if (bytes.names(at = at, name = MARK)) seconds += pageOf(bytes = bytes, at = at)
            if (bytes.names(at = at, name = OPUS)) channels = maxOf(a = channels, b = bytes.unsigned(at + CHANNELS))
        }
        return Measure(seconds = seconds, channels = channels)
    }

    private fun pageOf(bytes: ByteArray, at: Int): Double {
        val table = at + HEAD
        val count = minOf(a = bytes.unsigned(table - 1), b = bytes.size - table)
        var place = table + count
        var isStart = bytes.unsigned(at + FLAGS) and 1 == 0
        var seconds = 0.0
        for (index in table..<table + count) {
            val size = bytes.unsigned(index)
            val isPacket = isStart && size > 0 && place < bytes.size
            if (isPacket) seconds += secondsAt(bytes = bytes, at = place)
            isStart = size < FULL
            place += size
        }
        return seconds
    }
}

internal fun secondsAt(bytes: ByteArray, at: Int): Double {
    val second = at + 1
    return OpusPacket.secondsOf(first = bytes.unsigned(at), second = bytes.getOrElse(second) { -1 }.toInt())
}
