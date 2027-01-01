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

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import kotlin.math.max
import kotlin.math.roundToInt

private const val SAMPLE: Int = 64

private const val LINES_PER_FONT: Float = 15f

internal class CellMetrics(val width: Float, val height: Int, val baseline: Float, val line: Int) {
    fun left(column: Int): Float = (column * width).roundToInt().toFloat()

    fun top(row: Int): Float = (row * height).toFloat()

    fun boxOf(column: Int, columns: Int): SignBox =
        SignBox(width = (left(column + columns) - left(column)).toInt(), height = height, line = line)

    companion object {
        fun of(measurer: TextMeasurer, style: TextStyle, lineHeight: Float): CellMetrics {
            val sample = measurer.measure(text = "0".repeat(SAMPLE), style = style, softWrap = false, maxLines = 1)
            val width = max(a = 1f, b = sample.getLineRight(0) / SAMPLE)
            val own = sample.getLineBottom(0) - sample.getLineTop(0)
            val height = max(a = 1, b = (own * lineHeight).roundToInt())
            return CellMetrics(
                width = width,
                height = height,
                baseline = ((height - own) / 2 + sample.firstBaseline).roundToInt().toFloat(),
                line = max(a = 1, b = (own / LINES_PER_FONT).roundToInt()),
            )
        }
    }
}
