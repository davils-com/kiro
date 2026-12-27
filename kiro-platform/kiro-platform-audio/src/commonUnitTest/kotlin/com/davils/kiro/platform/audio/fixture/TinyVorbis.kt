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

package com.davils.kiro.platform.audio.fixture

internal object TinyVorbis {
    const val FRAMES: Int = 32
    private const val IDENTITY: Int = 1
    private const val TEXTS: Int = 3
    private const val SETUP: Int = 5
    private const val RATE: Long = 44_100L
    private const val SIZES: Int = 0x66
    private const val MARK: Long = 0x564342L
    private const val MINUS: Long = 1L shl 31
    private const val BIAS: Int = 788
    private const val MANTISSA_BITS: Int = 21
    private const val BITRATES: Int = 3 * Bytes.WORD

    val sane: ByteArray get() = setup(lowest = numberOf(-3) or MINUS, step = numberOf(-2))

    fun numberOf(power: Int): Long = (power + BIAS).toLong() shl MANTISSA_BITS or 1L

    fun file(
        setup: ByteArray = sane,
        texts: ByteArray = TagBytes.comments(),
        sounds: OggWriter.() -> Unit,
    ): ByteArray {
        val writer = OggWriter()
        writer.packet(content = identity(), place = 0L)
        writer.packet(content = headOf(TEXTS) + texts + 1, place = 0L)
        writer.packet(content = setup, place = 0L)
        writer.sounds()
        return writer.toByteArray()
    }

    fun sound(isLoud: Boolean): ByteArray = packed {
        bits(value = 0L, count = 1)
        bits(value = 1L, count = 1)
        bits(value = 0xFFFFL, count = 16)
        bits(value = 1L.takeIf { isLoud } ?: 0L, count = 1)
        bits(value = 0x55555555L.takeIf { isLoud } ?: 0L, count = 32)
    }

    fun setupOf(books: Int, block: PackedWriter.() -> Unit): ByteArray {
        val content = packed {
            bits(value = books - 1L, count = 8)
            block()
        }
        return headOf(SETUP) + content
    }

    fun setup(lowest: Long, step: Long, more: Int = 0, extra: PackedWriter.() -> Unit = {}): ByteArray =
        setupOf(2 + more) { body(lowest = lowest, step = step, extra = extra) }

    private fun PackedWriter.body(lowest: Long, step: Long, extra: PackedWriter.() -> Unit) {
        plainBook()
        bits(value = 0L, count = 4)
        plainBook()
        bits(value = 1L, count = 4)
        bits(value = lowest, count = 32)
        bits(value = step, count = 32)
        bits(value = 0L, count = 4)
        bits(value = 0L, count = 1)
        bits(value = 2L, count = 2)
        extra()
        bits(value = 0L, count = 6 + 16)
        floor()
        residue()
        bits(value = 0L, count = 6 + 16 + 1 + 1 + 2 + 3 * 8)
        bits(value = 0L, count = 6 + 1 + 32 + 8)
        bits(value = 1L, count = 1)
    }

    fun PackedWriter.plainBook(dimensions: Long = 1L) {
        bits(value = MARK, count = 24)
        bits(value = dimensions, count = 16)
        bits(value = 2L, count = 24)
        bits(value = 0L, count = 1 + 1 + 5 + 5)
    }

    fun PackedWriter.evenBook(entries: Long, size: Long, dimensions: Long = 1L) {
        bits(value = MARK, count = 24)
        bits(value = dimensions, count = 16)
        bits(value = entries, count = 24)
        bits(value = 1L, count = 1)
        bits(value = size - 1, count = 5)
        bits(value = entries, count = Long.SIZE_BITS - entries.countLeadingZeroBits())
        bits(value = 0L, count = 4)
    }

    private fun PackedWriter.floor() {
        bits(value = 0L, count = 6)
        bits(value = 1L, count = 16)
        bits(value = 0L, count = 5 + 2)
        bits(value = 5L, count = 4)
    }

    private fun PackedWriter.residue() {
        bits(value = 0L, count = 6)
        bits(value = 1L, count = 16)
        bits(value = 0L, count = 24)
        bits(value = FRAMES.toLong(), count = 24)
        bits(value = FRAMES - 1L, count = 24)
        bits(value = 1L, count = 6)
        bits(value = 0L, count = 8 + 3 + 1)
        bits(value = 1L, count = 3)
        bits(value = 0L, count = 1)
        bits(value = 1L, count = 8)
    }

    private fun identity(): ByteArray = bytes {
        add(headOf(IDENTITY))
        skip(Bytes.WORD)
        of(1)
        little(value = RATE, size = Bytes.WORD)
        skip(BITRATES)
        of(SIZES, 1)
    }

    private fun headOf(kind: Int): ByteArray = bytes {
        of(kind)
        latin("vorbis")
    }
}
