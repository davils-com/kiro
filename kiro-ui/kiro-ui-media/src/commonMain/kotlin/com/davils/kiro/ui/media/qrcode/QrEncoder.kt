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
private const val BYTE_MODE: Int = 0x4
private const val MODE_BITS: Int = 4
private const val TERMINATOR: Int = 4
private const val SHORT_COUNT: Int = 8
private const val LONG_COUNT: Int = 16
private const val LONG_COUNT_FROM: Int = 10
private const val FIRST_PAD: Int = 0xEC
private const val SECOND_PAD: Int = 0x11
private const val MODULES_PER_VERSION: Int = 16
private const val MODULES_BASE: Int = 128
private const val MODULES_OFFSET: Int = 64
private const val ALIGNMENT_PER: Int = 7
private const val ALIGNMENT_BASE: Int = 2
private const val ALIGNMENT_AREA: Int = 25
private const val ALIGNMENT_OVERLAP: Int = 10
private const val ALIGNMENT_SHARED: Int = 55
private const val VERSION_INFO_FROM: Int = 7
private const val VERSION_INFO_MODULES: Int = 36

internal object QrEncoder {
    fun encode(text: String, level: QrErrorCorrection): QrMatrix {
        val bytes = text.encodeToByteArray()
        val version = versionFor(length = bytes.size, level = level)
        val capacity = dataCodewords(version = version, level = level) * BYTE
        val buffer = BitBuffer()
        buffer.append(value = BYTE_MODE, length = MODE_BITS)
        buffer.append(value = bytes.size, length = countBits(version))
        bytes.forEach { byte -> buffer.append(value = byte.toInt() and 0xFF, length = BYTE) }
        buffer.append(value = 0, length = minOf(a = TERMINATOR, b = capacity - buffer.size))
        buffer.append(value = 0, length = (BYTE - buffer.size % BYTE) % BYTE)
        val pads = List(size = (capacity - buffer.size) / BYTE) { index ->
            FIRST_PAD.takeIf { index % 2 == 0 } ?: SECOND_PAD
        }
        val data = buffer.bytes() + pads
        val matrix = QrMatrix(version)
        matrix.drawFunctionPatterns(level)
        matrix.drawCodewords(interleaved(data = data, version = version, level = level))
        val best = QrMask.entries.minBy { mask -> penaltyWith(matrix = matrix, mask = mask, level = level) }
        matrix.applyMask(best)
        matrix.drawFormat(level = level, mask = best.ordinal)
        return matrix
    }

    fun dataCodewords(version: Int, level: QrErrorCorrection): Int =
        rawModules(version) / BYTE - QrTables.eccPerBlock(version, level) * QrTables.blocks(version, level)

    fun capacity(version: Int, level: QrErrorCorrection): Int {
        val bits = dataCodewords(version = version, level = level) * BYTE - MODE_BITS - countBits(version)
        return minOf(a = bits / BYTE, b = (1 shl countBits(version)) - 1)
    }

    fun rawModules(version: Int): Int {
        var result = (MODULES_PER_VERSION * version + MODULES_BASE) * version + MODULES_OFFSET
        if (version >= 2) {
            val count = version / ALIGNMENT_PER + ALIGNMENT_BASE
            result -= (ALIGNMENT_AREA * count - ALIGNMENT_OVERLAP) * count - ALIGNMENT_SHARED
        }
        if (version >= VERSION_INFO_FROM) result -= VERSION_INFO_MODULES
        return result
    }

    private fun versionFor(length: Int, level: QrErrorCorrection): Int {
        val versions = QrTables.MIN_VERSION..QrTables.MAX_VERSION
        val version = versions.firstOrNull { version -> capacity(version = version, level = level) >= length }
        return requireNotNull(version) { "The text of $length bytes is too long for a QR code at level $level." }
    }

    private fun countBits(version: Int): Int = SHORT_COUNT.takeIf { version < LONG_COUNT_FROM } ?: LONG_COUNT

    private fun penaltyWith(matrix: QrMatrix, mask: QrMask, level: QrErrorCorrection): Int {
        matrix.applyMask(mask)
        matrix.drawFormat(level = level, mask = mask.ordinal)
        val penalty = QrPenalty(matrix).total()
        matrix.applyMask(mask)
        return penalty
    }

    private fun interleaved(data: List<Int>, version: Int, level: QrErrorCorrection): List<Int> {
        val count = QrTables.blocks(version, level)
        val eccLength = QrTables.eccPerBlock(version, level)
        val raw = rawModules(version) / BYTE
        val shortBlocks = count - raw % count
        val shortLength = raw / count
        val solomon = ReedSolomon(eccLength)
        var offset = 0
        val blocks = List(count) { index ->
            val length = shortLength - eccLength + (0.takeIf { index < shortBlocks } ?: 1)
            val block = data.subList(fromIndex = offset, toIndex = offset + length)
            offset += length
            val padding = List(size = 1.takeIf { index < shortBlocks } ?: 0) { 0 }
            val ecc = solomon.remainder(block)
            block + padding + ecc
        }
        val result = mutableListOf<Int>()
        for (column in blocks.first().indices) {
            blocks.forEachIndexed { index, block ->
                if (column != shortLength - eccLength || index >= shortBlocks) result += block[column]
            }
        }
        return result
    }
}
