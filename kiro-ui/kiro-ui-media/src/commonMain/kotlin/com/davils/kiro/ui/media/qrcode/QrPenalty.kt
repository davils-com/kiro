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

private const val RUN: Int = 3
private const val BLOCK: Int = 3
private const val FINDER_LIKE: Int = 40
private const val BALANCE: Int = 10
private const val RUN_LENGTH: Int = 5
private const val HISTORY: Int = 7
private const val CORE: Int = 3
private const val BORDER: Int = 4
private const val TWENTY: Int = 20

internal class QrPenalty(private val matrix: QrMatrix) {
    private val size: Int = matrix.size

    fun total(): Int = lines(isRow = true) + lines(isRow = false) + blocks() + balance()

    private fun lines(isRow: Boolean): Int {
        var result = 0
        for (line in 0 until size) {
            var isDarkRun = false
            var run = 0
            val history = IntArray(HISTORY)
            for (along in 0 until size) {
                val isDark = matrix[along.takeIf { isRow } ?: line, line.takeIf { isRow } ?: along]
                if (isDark == isDarkRun) {
                    run++
                    result += RUN.takeIf { run == RUN_LENGTH } ?: 1.takeIf { run > RUN_LENGTH } ?: 0
                    continue
                }
                remember(run = run, history = history)
                if (!isDarkRun) result += finderLike(history) * FINDER_LIKE
                isDarkRun = isDark
                run = 1
            }
            result += terminate(isDark = isDarkRun, run = run, history = history) * FINDER_LIKE
        }
        return result
    }

    private fun blocks(): Int {
        var result = 0
        for (y in 0 until size - 1) {
            for (x in 0 until size - 1) {
                val isDark = matrix[x, y]
                val isBlock = isDark == matrix[x + 1, y] && isDark == matrix[x, y + 1] && isDark == matrix[x + 1, y + 1]
                if (isBlock) result += BLOCK
            }
        }
        return result
    }

    private fun balance(): Int {
        var dark = 0
        for (y in 0 until size) {
            for (x in 0 until size) if (matrix[x, y]) dark++
        }
        val total = size * size
        val steps = (abs(dark * TWENTY - total * BALANCE) + total - 1) / total - 1
        return steps * BALANCE
    }

    private fun finderLike(history: IntArray): Int {
        val unit = history[1]
        val isCore = unit > 0 &&
            history[2] == unit &&
            history[CORE] == unit * CORE &&
            history[BORDER] == unit &&
            history[RUN_LENGTH] == unit
        if (!isCore) return 0
        val before = 1.takeIf { history[0] >= unit * BORDER && history[HISTORY - 1] >= unit } ?: 0
        val after = 1.takeIf { history[HISTORY - 1] >= unit * BORDER && history[0] >= unit } ?: 0
        return before + after
    }

    private fun terminate(isDark: Boolean, run: Int, history: IntArray): Int {
        var length = run
        if (isDark) {
            remember(run = length, history = history)
            length = 0
        }
        remember(run = length + size, history = history)
        return finderLike(history)
    }

    private fun remember(run: Int, history: IntArray) {
        val length = (run + size).takeIf { history[0] == 0 } ?: run
        history.copyInto(destination = history, destinationOffset = 1, startIndex = 0, endIndex = HISTORY - 1)
        history[0] = length
    }
}
