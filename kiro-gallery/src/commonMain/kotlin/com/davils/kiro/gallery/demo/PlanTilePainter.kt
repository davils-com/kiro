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

package com.davils.kiro.gallery.demo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter

private const val BLOCKS: Int = 4
private const val COLUMN_SEED: Int = 7
private const val ROW_SEED: Int = 13
private const val PARKS: Int = 5
private const val STREET: Float = 8f

internal class PlanTilePainter(
    private val x: Int,
    private val y: Int,
    private val land: Color,
    private val park: Color,
    private val street: Color,
) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(color = land)
        val block = size.width / BLOCKS
        val seed = (x * COLUMN_SEED + y * ROW_SEED).mod(PARKS)
        drawRect(color = park, topLeft = Offset(x = block * seed.mod(BLOCKS - 1), y = block), size = Size(block, block))
        repeat(BLOCKS) { line ->
            val position = block * line + block / 2f
            val downWidth = widthOf(street = x * BLOCKS + line, block = block)
            val acrossWidth = widthOf(street = y * BLOCKS + line, block = block)
            val down = Offset(x = position, y = size.height)
            val across = Offset(x = size.width, y = position)
            drawLine(color = street, start = Offset(x = position, y = 0f), end = down, strokeWidth = downWidth)
            drawLine(color = street, start = Offset(x = 0f, y = position), end = across, strokeWidth = acrossWidth)
        }
    }

    private fun widthOf(street: Int, block: Float): Float = block / STREET * (1 + street.mod(2))
}
