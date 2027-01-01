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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.graphics.Path
import kotlin.math.roundToInt

private const val EIGHTHS: Float = 8f

private const val UPPER_HALF: Int = 0x2580

private const val FULL: Int = 0x2588

private const val RIGHT_HALF: Int = 0x2590

private const val FIRST_SHADE: Int = 0x2591

private const val LAST_SHADE: Int = 0x2593

private const val UPPER_EIGHTH: Int = 0x2594

private const val RIGHT_EIGHTH: Int = 0x2595

private const val FIRST_QUARTER: Int = 0x2596

private const val LAST_QUARTER: Int = 0x259F

private const val FIRST_SIXTH: Int = 0x1FB00

private const val LAST_SIXTH: Int = 0x1FB3B

private const val LEFT_COLUMN: Int = 0b010101

private const val RIGHT_COLUMN: Int = 0b101010

private const val QUARTER: Float = 0.25f

internal object BlockShapes {
    private const val SIXTH_ROWS: Int = 3

    private val quarters: List<Int> = listOf(
        0b0100,
        0b1000,
        0b0001,
        0b1101,
        0b1001,
        0b0111,
        0b1011,
        0b0010,
        0b0110,
        0b1110,
    )

    private val singles: Map<Int, (SignBox) -> SignShape> = mapOf(
        UPPER_HALF to { box -> part(box = box, bottom = EIGHTHS / 2) },
        RIGHT_HALF to { box -> part(box = box, left = EIGHTHS / 2) },
        UPPER_EIGHTH to { box -> part(box = box, bottom = 1f) },
        RIGHT_EIGHTH to { box -> part(box = box, left = EIGHTHS - 1) },
    )

    private val ranges: Map<IntRange, (Int, SignBox) -> SignShape> = mapOf(
        UPPER_HALF + 1..FULL to { index, box -> part(box = box, top = EIGHTHS - 1 - index) },
        FULL + 1..<RIGHT_HALF to { index, box -> part(box = box, right = EIGHTHS - 1 - index) },
        FIRST_SHADE..LAST_SHADE to { index, box -> part(box = box, alpha = (index + 1) * QUARTER) },
        FIRST_QUARTER..LAST_QUARTER to { index, box -> grid(bits = quarters[index], rows = 2, box = box) },
        FIRST_SIXTH..LAST_SIXTH to { index, box -> grid(bits = sixthsOf(index + 1), rows = SIXTH_ROWS, box = box) },
    )

    fun of(code: Int, box: SignBox): SignShape? {
        val single = singles[code]
        if (single != null) return single(box)
        val found = ranges.entries.firstOrNull { [codes, _] -> code in codes }
        return found?.let { [codes, draw] -> draw(code - codes.first, box) }
    }

    private fun sixthsOf(number: Int): Int {
        val beside = (number + 1).takeIf { number >= LEFT_COLUMN } ?: number
        return (beside + 1).takeIf { beside >= RIGHT_COLUMN } ?: beside
    }

    private fun part(
        box: SignBox,
        left: Float = 0f,
        top: Float = 0f,
        right: Float = EIGHTHS,
        bottom: Float = EIGHTHS,
        alpha: Float = 1f,
    ): SignShape {
        val path = Path()
        path.box(
            left = (box.width * left / EIGHTHS).roundToInt(),
            top = (box.height * top / EIGHTHS).roundToInt(),
            right = (box.width * right / EIGHTHS).roundToInt(),
            bottom = (box.height * bottom / EIGHTHS).roundToInt(),
        )
        return SignShape(path = path, alpha = alpha)
    }

    private fun grid(bits: Int, rows: Int, box: SignBox): SignShape {
        val path = Path()
        val fields = (0 until rows * 2).filter { field -> bits shr field and 1 != 0 }
        fields.forEach { field ->
            val row = field / 2
            val isRight = field % 2 != 0
            path.box(
                left = box.middleX.takeIf { isRight } ?: 0,
                top = (box.height * row.toFloat() / rows).roundToInt(),
                right = box.width.takeIf { isRight } ?: box.middleX,
                bottom = (box.height * (row + 1f) / rows).roundToInt(),
            )
        }
        return SignShape(path)
    }
}
