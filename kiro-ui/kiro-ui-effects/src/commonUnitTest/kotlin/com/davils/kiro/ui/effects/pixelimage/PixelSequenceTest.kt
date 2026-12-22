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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val COLUMNS: Int = 3
private const val ROWS: Int = 2
private const val SEED: Int = 7
private const val HALF: Float = 0.5f

private fun PixelSequence.cells(): String = (0 until size).joinToString(separator = " ") { step ->
    "${columnOf(step)}${rowOf(step)}"
}

private fun sequenceOf(order: PixelOrder, seed: Int = SEED): PixelSequence =
    PixelSequence(columns = COLUMNS, rows = ROWS, order = order, seed = seed)

class PixelSequenceTest : FunSpec({
    test("rows go from the top, each from the start, and columns from the start, each from the top") {
        sequenceOf(PixelOrder.Rows).cells() shouldBe "00 10 20 01 11 21"
        sequenceOf(PixelOrder.Columns).cells() shouldBe "00 01 10 11 20 21"
    }

    test("the random order visits every block once and follows its seed") {
        val random = sequenceOf(PixelOrder.Random)
        val cells = random.cells()
        cells.split(" ").toSet().size shouldBe COLUMNS * ROWS
        sequenceOf(PixelOrder.Random).cells() shouldBe cells
        sequenceOf(order = PixelOrder.Random, seed = SEED + 1).cells() shouldNotBe cells
    }

    test("the count of shown blocks follows the fraction and stays within the grid") {
        val sequence = sequenceOf(PixelOrder.Rows)
        sequence.countAt(fraction = 0f) shouldBe 0
        sequence.countAt(fraction = HALF) shouldBe COLUMNS
        sequence.countAt(fraction = 1f + HALF) shouldBe COLUMNS * ROWS
        PixelSequence(columns = 0, rows = 0, order = PixelOrder.Rows, seed = SEED).cells() shouldBe "00"
        PixelSequence(columns = 0, rows = 0, order = PixelOrder.Columns, seed = SEED).cells() shouldBe "00"
    }
})
