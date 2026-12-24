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

import kotlin.math.abs

private const val CURVE: Int = 6
private const val FULL: Int = 12

internal object GlyphFlex {
    fun curves(operator: GlyphOperator, values: List<Int>): List<Int> = when (operator) {
        GlyphOperator.HorizontalFlex -> horizontal(values)
        GlyphOperator.Flex -> values.take(FULL)
        GlyphOperator.ShortFlex -> short(values)
        GlyphOperator.CornerFlex -> corner(values)
        else -> error("The font uses the operator $operator")
    }

    private fun horizontal(values: List<Int>): List<Int> {
        val (first, second, rise, third) = values
        val (fourth, fifth, sixth) = values.takeLast(CURVE / 2)
        return listOf(first, 0, second, rise, third, 0, fourth, 0, fifth, -rise, sixth, 0)
    }

    private fun short(values: List<Int>): List<Int> {
        val (x1, y1, x2, y2, x3) = values
        val (x4, x5, y5, x6) = values.takeLast(CURVE - 2)
        return listOf(x1, y1, x2, y2, x3, 0, x4, 0, x5, y5, x6, -(y1 + y2 + y5))
    }

    private fun corner(values: List<Int>): List<Int> {
        val steps = values.dropLast(1).chunked(2)
        val x = steps.sumOf { step -> step.first() }
        val y = steps.sumOf { step -> step.last() }
        val end = listOf(values.last(), -y).takeIf { abs(x) > abs(y) } ?: listOf(-x, values.last())
        return values.dropLast(1) + end
    }
}
