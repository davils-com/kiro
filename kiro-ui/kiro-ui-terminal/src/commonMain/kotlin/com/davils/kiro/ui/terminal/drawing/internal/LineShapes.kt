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

private const val FIRST_DASH: Int = 0x2504

private const val LAST_DASH: Int = 0x250B

private const val FIRST_SHORT_DASH: Int = 0x254C

private const val LAST_SHORT_DASH: Int = 0x254F

private const val FIRST_ARC: Int = 0x256D

private const val LAST_ARC: Int = 0x2570

private const val RISING: Int = 0x2571

private const val FALLING: Int = 0x2572

private const val CROSSED: Int = 0x2573

private const val FEW: Int = 3

private const val MANY: Int = 4

private const val UPRIGHT: Int = 2

internal object LineShapes {
    private const val ROUND: Float = 0.5523f

    private val ranges: Map<IntRange, (Int, SignBox) -> SignShape> = mapOf(
        FIRST_DASH..<FIRST_DASH + MANY to { index, box -> dashes(index = index, parts = FEW, box = box) },
        FIRST_DASH + MANY..LAST_DASH to { index, box -> dashes(index = index, parts = MANY, box = box) },
        FIRST_SHORT_DASH..LAST_SHORT_DASH to { index, box -> dashes(index = index, parts = 2, box = box) },
        FIRST_ARC..LAST_ARC to ::arc,
        RISING..CROSSED to { index, box ->
            diagonals(box = box, isRising = index + RISING != FALLING, isFalling = index > 0)
        },
    )

    fun of(code: Int, box: SignBox): SignShape? {
        val found = ranges.entries.firstOrNull { [codes, _] -> code in codes }
        return found?.let { [codes, draw] -> draw(code - codes.first, box) }
    }

    private fun dashes(index: Int, parts: Int, box: SignBox): SignShape {
        val isUpright = index and UPRIGHT != 0
        val weight = HEAVY.takeIf { index and 1 != 0 } ?: LIGHT
        val length = (box.height.takeIf { isUpright } ?: box.width).toFloat() / parts
        val middle = box.middleX.takeIf { isUpright } ?: box.middleY
        val across = CrossBand(middle = middle, box = box).startOf(weight)
        val beyond = across + box.thicknessOf(weight)
        val gap = length / FEW
        val path = Path()
        repeat(parts) { part ->
            val from = part * length + gap / 2
            val to = from + length - gap
            if (isUpright) path.box(left = across, top = from, right = beyond, bottom = to)
            if (!isUpright) path.box(left = from, top = across, right = to, bottom = beyond)
        }
        return SignShape(path)
    }

    private fun arc(index: Int, box: SignBox): SignShape {
        val isDown = index < 2
        val isRight = index == 0 || index == FEW
        val centre = box.line.toFloat() / 2 - box.line / 2
        val x = box.middleX + centre
        val y = box.middleY + centre
        val radius = minOf(a = box.middleX, b = box.middleY).toFloat()
        val down = radius.takeIf { isDown } ?: -radius
        val side = radius.takeIf { isRight } ?: -radius
        val path = Path()
        path.moveTo(x = x, y = box.height.toFloat().takeIf { isDown } ?: 0f)
        path.lineTo(x = x, y = y + down)
        path.cubicTo(
            x1 = x,
            y1 = y + down * (1 - ROUND),
            x2 = x + side * (1 - ROUND),
            y2 = y,
            x3 = x + side,
            y3 = y,
        )
        path.lineTo(x = box.width.toFloat().takeIf { isRight } ?: 0f, y = y)
        return SignShape(path = path, stroke = box.line.toFloat())
    }

    private fun diagonals(box: SignBox, isRising: Boolean, isFalling: Boolean): SignShape {
        val path = Path()
        val width = box.width.toFloat()
        val height = box.height.toFloat()
        if (isRising) path.line(fromX = 0f, fromY = height, toX = width, toY = 0f)
        if (isFalling) path.line(fromX = 0f, fromY = 0f, toX = width, toY = height)
        return SignShape(path = path, stroke = box.line.toFloat())
    }
}

internal fun Path.line(fromX: Float, fromY: Float, toX: Float, toY: Float) {
    moveTo(x = fromX, y = fromY)
    lineTo(x = toX, y = toY)
}
