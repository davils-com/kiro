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

package com.davils.kiro.ui.media.qrcode

private const val BYTE: Int = 8
private const val FORMAT_LINE: Int = 8
private const val FORMAT_BITS: Int = 15
private const val FORMAT_MASK: Int = 0x5412
private const val MASK_SHIFT: Int = 10
private const val MASK_BITS: Int = 7
private const val MODE_BITS: Int = 4
private const val LONG_COUNT_FROM: Int = 10
private const val SHORT_COUNT: Int = 8
private const val LONG_COUNT: Int = 16
private const val TIMING: Int = 6

internal class QrReader(private val matrix: QrMatrix, private val level: QrErrorCorrection) {
    private val size: Int = matrix.size

    fun format(): Int {
        var bits = 0
        for (index in 0 until FORMAT_BITS) {
            val isFirst = index < FORMAT_LINE
            val isDarkFirst = matrix[size - 1 - index, FORMAT_LINE]
            val isDark = isDarkFirst.takeIf { isFirst } ?: matrix[FORMAT_LINE, size - FORMAT_BITS + index]
            if (isDark) bits = bits or (1 shl index)
        }
        return bits
    }

    fun read(): String {
        val mask = QrMask.entries[format() xor FORMAT_MASK ushr MASK_SHIFT and MASK_BITS]
        val codewords = codewords(mask)
        val data = deinterleaved(codewords)
        val bits = data.flatMap { byte ->
            (BYTE - 1 downTo 0).map { shift -> byte ushr shift and 1 }
        }
        val countBits = SHORT_COUNT.takeIf { matrix.version < LONG_COUNT_FROM } ?: LONG_COUNT
        val mode = numberOf(bits.subList(fromIndex = 0, toIndex = MODE_BITS))
        check(mode == MODE_BITS) { "The code is not in byte mode." }
        val length = numberOf(bits.subList(fromIndex = MODE_BITS, toIndex = MODE_BITS + countBits))
        val start = MODE_BITS + countBits
        val bytes = List(length) { index ->
            numberOf(bits.subList(fromIndex = start + index * BYTE, toIndex = start + (index + 1) * BYTE)).toByte()
        }
        return bytes.toByteArray().decodeToString()
    }

    private fun numberOf(bits: List<Int>): Int = bits.fold(0) { number, bit -> number shl 1 or bit }

    private fun codewords(mask: QrMask): List<Int> {
        val bits = mutableListOf<Int>()
        var right = size - 1
        while (right >= 1) {
            if (right == TIMING) right = TIMING - 1
            val isUpward = right + 1 and 2 == 0
            for (step in 0 until size) {
                val y = (size - 1 - step).takeIf { isUpward } ?: step
                for (x in right downTo right - 1) {
                    if (matrix.isFunction(x = x, y = y)) continue
                    val isDark = matrix[x, y] != mask.inverts(x = x, y = y)
                    bits += 1.takeIf { isDark } ?: 0
                }
            }
            right -= 2
        }
        val count = QrEncoder.rawModules(matrix.version) / BYTE
        return bits.take(count * BYTE).chunked(BYTE) { chunk -> numberOf(chunk) }
    }

    private fun deinterleaved(codewords: List<Int>): List<Int> {
        val count = QrTables.blocks(matrix.version, level)
        val eccLength = QrTables.eccPerBlock(matrix.version, level)
        val shortBlocks = count - codewords.size % count
        val shortLength = codewords.size / count
        val blocks = List(count) { mutableListOf<Int>() }
        var next = 0
        for (column in 0..shortLength) {
            blocks.forEachIndexed { index, block ->
                if (column != shortLength - eccLength || index >= shortBlocks) {
                    if (next < codewords.size) block += codewords[next]
                    next++
                }
            }
        }
        val solomon = ReedSolomon(eccLength)
        return blocks.flatMap { block ->
            val data = block.dropLast(eccLength)
            check(solomon.remainder(data) == block.takeLast(eccLength)) { "A block of the code is damaged." }
            data
        }
    }
}
