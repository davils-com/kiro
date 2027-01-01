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

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path

private const val FIRST: Int = 0x2800

private const val LAST: Int = 0x28FF

private const val ROWS: Int = 4

private const val SIZE: Float = 0.3f

internal object DotShapes {
    private const val HALF: Float = 0.5f

    private val rows: List<Int> = listOf(0, 1, 2, 0, 1, 2, 3, 3)

    private val columns: List<Int> = listOf(0, 0, 0, 1, 1, 1, 0, 1)

    fun of(code: Int, box: SignBox): SignShape? {
        if (code !in FIRST..LAST) return null
        val path = Path()
        val bits = code - FIRST
        val radius = minOf(a = box.width / 2f, b = box.height.toFloat() / ROWS) * SIZE
        val dots = rows.indices.filter { dot -> bits shr dot and 1 != 0 }
        dots.forEach { dot ->
            val x = box.width * (columns[dot] + HALF) / 2
            val y = box.height * (rows[dot] + HALF) / ROWS
            path.addOval(Rect(left = x - radius, top = y - radius, right = x + radius, bottom = y + radius))
        }
        return SignShape(path)
    }
}
