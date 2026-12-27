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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.audio.source.MediaReader

internal class FilmBytes(private val reader: MediaReader) {
    val size: Long get() = reader.size ?: Long.MAX_VALUE

    suspend fun at(place: Long, count: Int): ByteArray {
        val bytes = ByteArray(count)
        var filled = 0
        var read = 1
        while (filled < count && read > 0) {
            read = readable {
                reader.read(at = place + filled, into = bytes, offset = filled, length = count - filled)
            }
            filled += maxOf(a = read, b = 0)
        }
        return bytes
    }

    suspend fun number(place: Long, count: Int): Long = numberIn(bytes = at(place = place, count = count))

    companion object {
        private const val BYTE: Long = 0xFF

        fun numberIn(bytes: ByteArray, from: Int = 0, to: Int = bytes.size): Long =
            (from until to).fold(0L) { number, index -> number shl Byte.SIZE_BITS or (bytes[index].toLong() and BYTE) }
    }
}
