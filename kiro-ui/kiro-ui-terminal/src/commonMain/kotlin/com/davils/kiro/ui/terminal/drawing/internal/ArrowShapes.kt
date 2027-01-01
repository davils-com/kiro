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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path

private const val FIRST: Int = 0xE0B0

private const val LAST: Int = 0xE0BF

private const val FIRST_ROUND: Int = 4

private const val FIRST_CORNER: Int = 8

private const val TURN: Float = 180f

private const val TO_LEFT: Int = 2

internal object ArrowShapes {
    private val MISSING: List<Int> = listOf(1, 0, 2, 3)

    fun of(code: Int, box: SignBox): SignShape? {
        if (code !in FIRST..LAST) return null
        val index = code - FIRST
        val isOutline = index % 2 != 0
        return SignShape(path = pathOf(index, box, isOutline), stroke = box.line.toFloat().takeIf { isOutline })
    }

    private fun pathOf(index: Int, box: SignBox, isOutline: Boolean): Path {
        val isLeft = index % FIRST_ROUND >= TO_LEFT
        if (index >= FIRST_CORNER) return corner(box = box, index = (index - FIRST_CORNER) / 2, isOutline = isOutline)
        val isPoint = index < FIRST_ROUND
        return point(box = box, isLeft = isLeft, isOutline = isOutline).takeIf { isPoint }
            ?: round(box = box, isLeft = isLeft)
    }

    private fun point(box: SignBox, isLeft: Boolean, isOutline: Boolean): Path {
        val inset = (box.line / 2f).takeIf { isOutline } ?: 0f
        val tip = inset.takeIf { isLeft } ?: (box.width - inset)
        val base = box.width.toFloat().takeIf { isLeft } ?: 0f
        val corners = listOf(
            Offset(x = base, y = 0f),
            Offset(x = tip, y = box.height / 2f),
            Offset(x = base, y = box.height.toFloat()),
        )
        return pathOf(corners = corners, isClosed = !isOutline)
    }

    private fun round(box: SignBox, isLeft: Boolean): Path {
        val width = box.width.toFloat()
        val left = 0f.takeIf { isLeft } ?: -width
        val bounds = Rect(left = left, top = 0f, right = left + width * 2, bottom = box.height.toFloat())
        val path = Path()
        path.arcTo(
            rect = bounds,
            startAngleDegrees = -TURN / 2,
            sweepAngleDegrees = (-TURN).takeIf { isLeft } ?: TURN,
            forceMoveTo = true,
        )
        return path
    }

    private fun corner(box: SignBox, index: Int, isOutline: Boolean): Path {
        val width = box.width.toFloat()
        val height = box.height.toFloat()
        val corners = listOf(
            Offset(x = 0f, y = 0f),
            Offset(x = width, y = 0f),
            Offset(x = width, y = height),
            Offset(x = 0f, y = height),
        )
        val kept = corners.filterIndexed { place, _ -> place != MISSING[index] }
        val isFalling = index == 0 || index == corners.lastIndex
        val line = corners.filterIndexed { place, _ -> place % 2 == (0.takeIf { isFalling } ?: 1) }
        return pathOf(corners = line.takeIf { isOutline } ?: kept, isClosed = !isOutline)
    }

    private fun pathOf(corners: List<Offset>, isClosed: Boolean): Path {
        val path = Path()
        path.moveTo(x = corners.first().x, y = corners.first().y)
        corners.drop(1).forEach { corner -> path.lineTo(x = corner.x, y = corner.y) }
        if (isClosed) path.close()
        return path
    }
}
