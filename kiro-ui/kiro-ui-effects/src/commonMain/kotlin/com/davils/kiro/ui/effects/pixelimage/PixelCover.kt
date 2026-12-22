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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt

internal fun DrawScope.drawCover(sequence: PixelSequence, shown: Int, color: Color) {
    val width = size.width / sequence.columns
    val height = size.height / sequence.rows
    val isRtl = layoutDirection == LayoutDirection.Rtl
    for (step in shown until sequence.size) {
        val place = sequence.columnOf(step)
        val column = place.takeUnless { isRtl } ?: sequence.columns - 1 - place
        val row = sequence.rowOf(step)
        val left = (column * width).roundToInt().toFloat()
        val top = (row * height).roundToInt().toFloat()
        val right = ((column + 1) * width).roundToInt().toFloat()
        val bottom = ((row + 1) * height).roundToInt().toFloat()
        val corner = Offset(x = left, y = top)
        drawRect(color = color, topLeft = corner, size = Size(width = right - left, height = bottom - top))
    }
}
