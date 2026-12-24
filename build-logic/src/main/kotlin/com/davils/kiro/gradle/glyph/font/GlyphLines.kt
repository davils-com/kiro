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

package com.davils.kiro.gradle.glyph.font

private const val CURVE: Int = 6
private const val SHORT_CURVE: Int = 4

internal class GlyphLines(private val pen: OutlinePen) {
    fun draw(operator: GlyphOperator, values: List<Int>) {
        when (operator) {
            GlyphOperator.Move -> pen.move(stepAt(values = values, index = values.size - 2))
            GlyphOperator.HorizontalMove -> pen.move(Step(x = values.last(), y = 0))
            GlyphOperator.VerticalMove -> pen.move(Step(x = 0, y = values.last()))
            GlyphOperator.Line -> lines(values)
            GlyphOperator.HorizontalLine -> alternating(values = values, isHorizontal = true)
            GlyphOperator.VerticalLine -> alternating(values = values, isHorizontal = false)
            GlyphOperator.Curve -> curves(values)
            GlyphOperator.CurvesThenLine -> {
                curves(values.dropLast(2))
                lines(values.takeLast(2))
            }

            GlyphOperator.LinesThenCurve -> {
                lines(values.dropLast(CURVE))
                curves(values.takeLast(CURVE))
            }

            GlyphOperator.VerticalCurves -> straight(values = values, isHorizontal = false)
            GlyphOperator.HorizontalCurves -> straight(values = values, isHorizontal = true)
            GlyphOperator.VerticalStart -> turning(values = values, isHorizontal = false)
            GlyphOperator.HorizontalStart -> turning(values = values, isHorizontal = true)
            else -> curves(GlyphFlex.curves(operator = operator, values = values))
        }
    }

    private fun lines(values: List<Int>) {
        values.chunked(2).forEach { (x, y) -> pen.line(Step(x = x, y = y)) }
    }

    private fun alternating(values: List<Int>, isHorizontal: Boolean) {
        values.forEachIndexed { index, value ->
            pen.line(stepOf(length = value, isHorizontal = (index % 2 == 0) == isHorizontal))
        }
    }

    private fun curves(values: List<Int>) {
        values.chunked(CURVE).forEach { curve ->
            val (first, second, third) = curve.chunked(2).map { (x, y) -> Step(x = x, y = y) }
            pen.curve(first = first, second = second, third = third)
        }
    }

    private fun straight(values: List<Int>, isHorizontal: Boolean) {
        val isShifted = values.size % 2 == 1
        val shift = values.first().takeIf { isShifted } ?: 0
        values.drop(1.takeIf { isShifted } ?: 0).chunked(SHORT_CURVE).forEachIndexed { index, (start, x, y, end) ->
            val side = stepOf(length = shift.takeIf { index == 0 } ?: 0, isHorizontal = !isHorizontal)
            pen.curve(
                first = stepOf(length = start, isHorizontal = isHorizontal) + side,
                second = Step(x = x, y = y),
                third = stepOf(length = end, isHorizontal = isHorizontal),
            )
        }
    }

    private fun turning(values: List<Int>, isHorizontal: Boolean) {
        val count = values.size / SHORT_CURVE
        val rest = values.last().takeIf { values.size % SHORT_CURVE == 1 } ?: 0
        values.take(count * SHORT_CURVE).chunked(SHORT_CURVE).forEachIndexed { index, (start, x, y, end) ->
            val isAcross = (index % 2 == 0) == isHorizontal
            val side = stepOf(length = rest.takeIf { index == count - 1 } ?: 0, isHorizontal = isAcross)
            pen.curve(
                first = stepOf(length = start, isHorizontal = isAcross),
                second = Step(x = x, y = y),
                third = stepOf(length = end, isHorizontal = !isAcross) + side,
            )
        }
    }

    private fun stepAt(values: List<Int>, index: Int): Step = Step(x = values[index], y = values[index + 1])

    private fun stepOf(length: Int, isHorizontal: Boolean): Step {
        val across = Step(x = length, y = 0)
        return across.takeIf { isHorizontal } ?: Step(x = 0, y = length)
    }
}
