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

package com.davils.kiro.ui.math.tex.internal

private const val QUAD: Float = 1f
private const val PAIR_GAP: Float = 2f
private const val MATRIX_LEADING: Float = 1.2f
private const val LINES_LEADING: Float = 1.5f
private const val CASES_LEADING: Float = 1.35f
private const val SMALL_LEADING: Float = 0.8f
private const val SMALL_GAP: Float = 0.4f

private fun matrix(opening: Char? = null, closing: Char? = null): GridLook = GridLook(
    sides = listOf(ColumnSide.Center),
    gaps = listOf(QUAD),
    level = MathLevel.Text,
    leading = MATRIX_LEADING,
    opening = opening?.code,
    closing = closing?.code,
)

private val Aligned: GridLook = GridLook(
    sides = listOf(ColumnSide.End, ColumnSide.Start),
    gaps = listOf(0f, PAIR_GAP),
    level = MathLevel.Display,
    leading = LINES_LEADING,
    isPaired = true,
)

private val Gathered: GridLook = GridLook(
    sides = listOf(ColumnSide.Center),
    gaps = listOf(QUAD),
    level = MathLevel.Display,
    leading = LINES_LEADING,
)

internal val GridLooks: Map<String, GridLook> = mapOf(
    "matrix" to matrix(),
    "array" to matrix(),
    "pmatrix" to matrix(opening = '(', closing = ')'),
    "bmatrix" to matrix(opening = '[', closing = ']'),
    "Bmatrix" to matrix(opening = '{', closing = '}'),
    "vmatrix" to matrix(opening = '|', closing = '|'),
    "Vmatrix" to matrix(opening = '\u2016', closing = '\u2016'),
    "smallmatrix" to GridLook(
        sides = listOf(ColumnSide.Center),
        gaps = listOf(SMALL_GAP),
        level = MathLevel.Script,
        leading = SMALL_LEADING,
    ),
    "cases" to GridLook(
        sides = listOf(ColumnSide.Start),
        gaps = listOf(QUAD),
        level = MathLevel.Text,
        leading = CASES_LEADING,
        opening = '{'.code,
    ),
    "aligned" to Aligned,
    "align" to Aligned,
    "align*" to Aligned,
    "split" to Aligned,
    "alignedat" to Aligned,
    "gathered" to Gathered,
    "gather" to Gathered,
    "gather*" to Gathered,
    "equation" to Gathered,
    "equation*" to Gathered,
)
