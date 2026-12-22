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

package com.davils.kiro.ui.effects.pixelimage

internal class PixelSequence(columns: Int, rows: Int, order: PixelOrder, seed: Int) {
    val columns: Int = columns.coerceAtLeast(minimumValue = 1)
    val rows: Int = rows.coerceAtLeast(minimumValue = 1)
    val size: Int = this.columns * this.rows

    private val blocks: IntArray = blocksOf(order = order, seed = seed)

    fun countAt(fraction: Float): Int {
        val share = fraction.coerceIn(minimumValue = 0f, maximumValue = 1f)
        return (share * size).toInt()
    }

    fun columnOf(step: Int): Int = blocks[step] % columns

    fun rowOf(step: Int): Int = blocks[step] / columns

    private fun blocksOf(order: PixelOrder, seed: Int): IntArray {
        val inRows = IntArray(size) { index -> index }
        return when (order) {
            PixelOrder.Rows -> inRows
            PixelOrder.Columns -> IntArray(size) { index -> index % rows * columns + index / rows }
            PixelOrder.Random -> shuffled(blocks = inRows, seed = seed)
        }
    }
}

private fun shuffled(blocks: IntArray, seed: Int): IntArray {
    val steps = SeededSteps(seed)
    for (index in blocks.lastIndex downTo 1) {
        val other = steps.nextBelow(bound = index + 1)
        val kept = blocks[index]
        blocks[index] = blocks[other]
        blocks[other] = kept
    }
    return blocks
}
