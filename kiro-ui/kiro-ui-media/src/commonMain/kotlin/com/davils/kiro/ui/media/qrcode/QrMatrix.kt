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

import kotlin.math.abs
import kotlin.math.max

private const val SIZE_STEP: Int = 4
private const val SIZE_BASE: Int = 17
private const val FINDER_CENTER: Int = 3
private const val FINDER_REACH: Int = 4
private const val FINDER_RING: Int = 2
private const val ALIGNMENT_REACH: Int = 2
private const val TIMING: Int = 6
private const val FORMAT_LINE: Int = 8
private const val FORMAT_BITS: Int = 15
private const val FORMAT_FIRST_RUN: Int = 6
private const val FORMAT_SKIP: Int = 7
private const val FORMAT_SECOND_COPY: Int = 8
private const val FORMAT_DATA_SHIFT: Int = 10
private const val FORMAT_GENERATOR: Int = 0x537
private const val FORMAT_MASK: Int = 0x5412
private const val FORMAT_LEVEL_SHIFT: Int = 3
private const val FORMAT_REMAINDER_TOP: Int = 9
private const val VERSION_INFO_FROM: Int = 7
private const val VERSION_BITS: Int = 18
private const val VERSION_DATA_SHIFT: Int = 12
private const val VERSION_GENERATOR: Int = 0x1F25
private const val VERSION_REMAINDER_TOP: Int = 11
private const val VERSION_EDGE: Int = 11
private const val VERSION_ROW: Int = 3
private const val BYTE: Int = 8
private const val ALIGNMENT_PER: Int = 7
private const val ALIGNMENT_BASE: Int = 2
private const val ALIGNMENT_FIRST: Int = 6
private const val ALIGNMENT_LAST: Int = 7
private const val SPECIAL_VERSION: Int = 32
private const val SPECIAL_STEP: Int = 26

internal class QrMatrix(val version: Int) {
    val size: Int = version * SIZE_STEP + SIZE_BASE
    private val modules: BooleanArray = BooleanArray(size * size)
    private val functions: BooleanArray = BooleanArray(size * size)

    operator fun get(x: Int, y: Int): Boolean = modules[y * size + x]

    fun isFunction(x: Int, y: Int): Boolean = functions[y * size + x]

    fun drawFunctionPatterns(level: QrErrorCorrection) {
        for (index in 0 until size) {
            setFunction(x = TIMING, y = index, isDark = index % 2 == 0)
            setFunction(x = index, y = TIMING, isDark = index % 2 == 0)
        }
        drawFinder(x = FINDER_CENTER, y = FINDER_CENTER)
        drawFinder(x = size - FINDER_REACH, y = FINDER_CENTER)
        drawFinder(x = FINDER_CENTER, y = size - FINDER_REACH)
        val positions = alignmentPositions(version)
        val last = positions.lastIndex
        val corners = setOf(0 to 0, 0 to last, last to 0)
        positions.forEachIndexed { row, y ->
            positions.forEachIndexed { column, x ->
                if (row to column !in corners) drawAlignment(x = x, y = y)
            }
        }
        drawFormat(level = level, mask = 0)
        drawVersion()
    }

    fun drawCodewords(data: List<Int>) {
        var bit = 0
        var right = size - 1
        while (right >= 1) {
            if (right == TIMING) right = TIMING - 1
            val isUpward = right + 1 and 2 == 0
            for (step in 0 until size) {
                val y = (size - 1 - step).takeIf { isUpward } ?: step
                for (x in right downTo right - 1) {
                    if (isFunction(x = x, y = y) || bit >= data.size * BYTE) continue
                    modules[y * size + x] = data[bit / BYTE] ushr BYTE - 1 - bit % BYTE and 1 == 1
                    bit++
                }
            }
            right -= 2
        }
    }

    fun applyMask(mask: QrMask) {
        for (y in 0 until size) {
            for (x in 0 until size) {
                val index = y * size + x
                if (!functions[index] && mask.inverts(x = x, y = y)) modules[index] = !modules[index]
            }
        }
    }

    fun drawFormat(level: QrErrorCorrection, mask: Int) {
        val data = QrTables.formatBits(level) shl FORMAT_LEVEL_SHIFT or mask
        var remainder = data
        repeat(FORMAT_DATA_SHIFT) {
            remainder = remainder shl 1 xor (remainder ushr FORMAT_REMAINDER_TOP) * FORMAT_GENERATOR
        }
        val bits = data shl FORMAT_DATA_SHIFT or remainder xor FORMAT_MASK
        for (index in 0 until FORMAT_BITS) {
            val isDark = bits ushr index and 1 == 1
            setFunction(x = FORMAT_LINE, y = firstCopyRow(index), isDark = isDark, isFlipped = index > FORMAT_SKIP)
            val [x, y] = secondCopyOf(index)
            setFunction(x = x, y = y, isDark = isDark)
        }
        setFunction(x = FORMAT_LINE, y = size - FORMAT_LINE, isDark = true)
    }

    private fun firstCopyRow(index: Int): Int {
        val shifted = index + (0.takeIf { index < FORMAT_FIRST_RUN } ?: 1)
        if (index <= FORMAT_LINE) return FORMAT_SKIP.takeIf { index == FORMAT_LINE } ?: shifted
        return FORMAT_BITS - 1 - index
    }

    private fun secondCopyOf(index: Int): Pair<Int, Int> {
        if (index < FORMAT_SECOND_COPY) return size - 1 - index to FORMAT_LINE
        return FORMAT_LINE to size - FORMAT_BITS + index
    }

    private fun drawVersion() {
        if (version < VERSION_INFO_FROM) return
        var remainder = version
        repeat(VERSION_DATA_SHIFT) {
            remainder = remainder shl 1 xor (remainder ushr VERSION_REMAINDER_TOP) * VERSION_GENERATOR
        }
        val bits = version shl VERSION_DATA_SHIFT or remainder
        for (index in 0 until VERSION_BITS) {
            val isDark = bits ushr index and 1 == 1
            val along = size - VERSION_EDGE + index % VERSION_ROW
            val across = index / VERSION_ROW
            setFunction(x = along, y = across, isDark = isDark)
            setFunction(x = across, y = along, isDark = isDark)
        }
    }

    private fun drawFinder(x: Int, y: Int) {
        for (dy in -FINDER_REACH..FINDER_REACH) {
            for (dx in -FINDER_REACH..FINDER_REACH) {
                val distance = max(a = abs(dx), b = abs(dy))
                val isInside = x + dx in 0 until size && y + dy in 0 until size
                val isDark = distance != FINDER_RING && distance != FINDER_REACH
                if (isInside) setFunction(x = x + dx, y = y + dy, isDark = isDark)
            }
        }
    }

    private fun drawAlignment(x: Int, y: Int) {
        for (dy in -ALIGNMENT_REACH..ALIGNMENT_REACH) {
            for (dx in -ALIGNMENT_REACH..ALIGNMENT_REACH) {
                setFunction(x = x + dx, y = y + dy, isDark = max(a = abs(dx), b = abs(dy)) != 1)
            }
        }
    }

    private fun setFunction(x: Int, y: Int, isDark: Boolean, isFlipped: Boolean = false) {
        val [column, row] = (y to x).takeIf { isFlipped } ?: x to y
        modules[row * size + column] = isDark
        functions[row * size + column] = true
    }

    companion object {
        fun alignmentPositions(version: Int): List<Int> {
            if (version == 1) return emptyList()
            val count = version / ALIGNMENT_PER + ALIGNMENT_BASE
            val computed = (version * SIZE_STEP + count * 2 + 1) / (count * 2 - 2) * 2
            val step = SPECIAL_STEP.takeIf { version == SPECIAL_VERSION } ?: computed
            val last = version * SIZE_STEP + SIZE_BASE - ALIGNMENT_LAST
            return listOf(ALIGNMENT_FIRST) + List(count - 1) { index -> last - step * index }.reversed()
        }
    }
}
