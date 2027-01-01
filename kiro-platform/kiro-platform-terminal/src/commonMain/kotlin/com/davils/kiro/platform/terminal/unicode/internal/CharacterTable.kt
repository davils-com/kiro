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

package com.davils.kiro.platform.terminal.unicode.internal

private const val CODE_POINTS: Int = 0x11_0000

private const val BLOCK_BITS: Int = 8

private const val BLOCK: Int = 1 shl BLOCK_BITS

private const val BLOCK_MASK: Int = BLOCK - 1

private const val RADIX: Int = 36

private const val WIDTH_MASK: Int = 3

private const val PICTOGRAPHIC: Int = 4

private const val ASCII: Int = 0x7F

private const val JOINER: Int = 0x200D

private const val FIRST_REGION: Int = 0x1F1E6

private const val LAST_REGION: Int = 0x1F1FF

private const val FIRST_TONE: Int = 0x1F3FB

private const val LAST_TONE: Int = 0x1F3FF

internal object CharacterTable {
    const val NARROW: Int = 0
    const val WIDE: Int = 1
    const val ZERO: Int = 2
    const val AMBIGUOUS: Int = 3
    const val EMOJI_LOOK: Int = 0xFE0F
    const val TEXT_LOOK: Int = 0xFE0E

    private val blocks: Array<ByteArray> = blocksOf()

    fun kindOf(codePoint: Int): Int = valueOf(codePoint) and WIDTH_MASK

    fun isPictographic(codePoint: Int): Boolean = valueOf(codePoint) and PICTOGRAPHIC != 0

    fun isRegion(codePoint: Int): Boolean = codePoint in FIRST_REGION..LAST_REGION

    fun isJoined(last: Int, next: Int, hasOpenRegion: Boolean): Boolean {
        val isToned = next in FIRST_TONE..LAST_TONE && isPictographic(last)
        val isFlag = hasOpenRegion && isRegion(next)
        val isLinked = last == JOINER && next > ASCII && isPictographic(next)
        return kindOf(next) == ZERO || isToned || isFlag || isLinked
    }

    private fun valueOf(codePoint: Int): Int = blocks[codePoint shr BLOCK_BITS][codePoint and BLOCK_MASK].toInt()

    private fun blocksOf(): Array<ByteArray> {
        val values = ByteArray(CODE_POINTS)
        mark(values = values, data = UnicodeData.AMBIGUOUS, bits = AMBIGUOUS)
        mark(values = values, data = UnicodeData.WIDE, bits = WIDE)
        mark(values = values, data = UnicodeData.ZERO, bits = ZERO)
        mark(values = values, data = UnicodeData.PICTOGRAPHIC, bits = PICTOGRAPHIC)
        val shared = mutableListOf<ByteArray>()
        return Array(CODE_POINTS shr BLOCK_BITS) { index ->
            val start = index shl BLOCK_BITS
            val block = values.copyOfRange(fromIndex = start, toIndex = start + BLOCK)
            shared.firstOrNull { known -> known.contentEquals(block) } ?: block.also(shared::add)
        }
    }

    private fun mark(values: ByteArray, data: String, bits: Int) {
        var last = 0
        data.split(' ').forEach { range ->
            val parts = range.split('-')
            val first = last + parts.first().toInt(RADIX)
            last = first + (parts.getOrNull(1)?.toInt(RADIX) ?: 0)
            for (codePoint in first..last) values[codePoint] = merged(values[codePoint].toInt(), bits)
        }
    }

    private fun merged(old: Int, bits: Int): Byte {
        if (bits == PICTOGRAPHIC) return (old or bits).toByte()
        return bits.toByte()
    }
}
