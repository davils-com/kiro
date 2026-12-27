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

package com.davils.kiro.platform.video.fixture

internal object MatroskaFile {
    private const val LONG_SIZE: Int = 0x01
    private const val SIZE_BYTES: Int = 7
    private const val TRACK_MARK: Int = 0x80
    private const val LETTERS: Int = 2
    private const val HEX: Int = 16

    const val SEGMENT: String = "18538067"
    const val CLUSTER: String = "1F43B675"
    const val BLOCK: String = "A3"

    fun part(id: String, vararg content: ByteArray): ByteArray {
        val inside = content.fold(ByteArray(0)) { bytes, part -> bytes + part }
        val size = Mp4File.longs(inside.size.toLong()).copyOfRange(fromIndex = 1, toIndex = SIZE_BYTES + 1)
        return idOf(id) + LONG_SIZE.toByte() + size + inside
    }

    fun endless(id: String, vararg content: ByteArray): ByteArray =
        content.fold(idOf(id) + (-1).toByte()) { bytes, part -> bytes + part }

    fun number(id: String, value: Int): ByteArray = part(id, Mp4File.words(value))

    fun track(number: Int, kind: Int, vararg more: ByteArray): ByteArray =
        part("AE", number(id = "D7", value = number), number(id = "83", value = kind), *more)

    fun block(track: Int, shift: Int, id: String = BLOCK): ByteArray {
        val time = Mp4File.words(shift).copyOfRange(fromIndex = 2, toIndex = Int.SIZE_BYTES)
        return part(id, byteArrayOf((TRACK_MARK or track).toByte()) + time + ByteArray(HEX))
    }

    fun of(vararg content: ByteArray): ByteArray = part("1A45DFA3", ByteArray(HEX)) + endless(SEGMENT, *content)

    private fun idOf(id: String): ByteArray {
        val letters = id.chunked(LETTERS)
        return ByteArray(letters.size) { index -> letters[index].toInt(HEX).toByte() }
    }
}
