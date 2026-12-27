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

internal object Mp4File {
    private const val WORD: Int = 4
    private const val HANDLER: Int = 8
    private const val PADDING: Int = 40
    private const val EDIT: Int = 3
    private const val BITS: Int = 16

    const val SCALE: Int = 1_000

    val header: ByteArray = box("mvhd", words(0, 0, 0, SCALE, SCALE))

    fun box(name: String, vararg content: ByteArray): ByteArray {
        val inside = content.fold(ByteArray(0)) { bytes, part -> bytes + part }
        return words(inside.size + 2 * WORD) + name.encodeToByteArray() + inside
    }

    fun long(name: String, size: Long, vararg content: ByteArray): ByteArray =
        words(1) + name.encodeToByteArray() + longs(size) + content.fold(ByteArray(0)) { bytes, part -> bytes + part }

    fun words(vararg numbers: Int): ByteArray = numbers.fold(ByteArray(0)) { bytes, number ->
        bytes + ByteArray(WORD) { index -> (number ushr (WORD - 1 - index) * Byte.SIZE_BITS).toByte() }
    }

    fun longs(vararg numbers: Long): ByteArray = numbers.fold(ByteArray(0)) { bytes, number ->
        bytes + words((number ushr Int.SIZE_BITS).toInt(), number.toInt())
    }

    fun track(kind: String, edits: ByteArray = ByteArray(0), size: Pair<Int, Int> = 0 to 0): ByteArray {
        val [width, height] = size
        val entry = ByteArray(PADDING) + words(width shl BITS or height)
        val table = box("minf", box("stbl", box("stsd", entry)))
        val handler = box("hdlr", ByteArray(HANDLER) + kind.encodeToByteArray() + ByteArray(HANDLER))
        return box("trak", box("edts", edits), box("mdia", handler, table))
    }

    fun edits(vararg numbers: Int): ByteArray = box("elst", words(0, numbers.size / EDIT, *numbers))

    fun of(vararg content: ByteArray): ByteArray =
        box("ftyp", "isom".encodeToByteArray()) + box("mdat", ByteArray(PADDING)) + box("moov", *content)
}
