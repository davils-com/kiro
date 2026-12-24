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

package com.davils.kiro.ui.math.layout.internal

import com.davils.kiro.ui.math.tex.internal.ColumnSide
import com.davils.kiro.ui.math.tex.internal.GridLook
import com.davils.kiro.ui.math.tex.internal.MathNode

private const val STRUT_ABOVE: Float = 0.7f
private const val STRUT_BELOW: Float = 0.3f
private const val HALF: Float = 0.5f
private const val LINE_GAP: Float = 0.1f

internal class GridLayout(private val layout: MathLayout) {
    fun grid(node: MathNode.Grid, style: MathStyle): MathBox {
        val look = node.look
        val own = MathStyle(level = maxOf(a = look.level, b = style.level))
        val rows = node.rows.map { row -> row.map { cell -> layout.layout(node = cell, style = own) } }
        val columns = rows.maxOf { row -> row.size }
        val widths = List(columns) { column -> rows.maxOf { row -> row.getOrNull(column)?.width ?: 0f } }
        val lefts = leftsOf(widths = widths, look = look, scale = own.scale)
        val baselines = baselinesOf(rows = rows, look = look, scale = own.scale)
        val placed = rows.flatMapIndexed { index, row ->
            row.mapIndexed { column, cell ->
                val free = widths[column] - cell.width
                val x = lefts[column] + free * shareOf(look.sideOf(column))
                PlacedBox(box = cell, x = x, y = baselines[index])
            }
        }
        val inner = MathBox.of(children = placed, width = lefts.last() + widths.last())
        val shift = own.of(MathConstant.AxisHeight) - (inner.height - inner.depth) / 2
        val body = MathBox.of(children = listOf(PlacedBox(box = inner, x = 0f, y = shift)), width = inner.width)
        return fenced(body = body, look = look, style = own)
    }

    private fun fenced(body: MathBox, look: GridLook, style: MathStyle): MathBox {
        val signs = { code: Int? ->
            code?.let { found -> Stretching.centered(code = found, size = body.total, style = style) }
        }
        val gap = MathBox.space(SIGN_GAP * style.scale)
        val boxes = listOfNotNull(signs(look.opening), gap, body, gap, signs(look.closing))
        return MathBox.row(boxes)
    }

    private fun leftsOf(widths: List<Float>, look: GridLook, scale: Float): List<Float> {
        var x = 0f
        return widths.mapIndexed { column, width ->
            val left = x
            x += width + look.gapAfter(column) * scale
            left
        }
    }

    private fun baselinesOf(rows: List<List<MathBox>>, look: GridLook, scale: Float): List<Float> {
        var baseline = 0f
        var depth = 0f
        return rows.mapIndexed { index, row ->
            val height = maxOf(a = row.maxOf { cell -> cell.height }, b = STRUT_ABOVE * scale)
            val step = maxOf(a = look.leading * scale, b = depth + height + LINE_GAP * scale)
            if (index > 0) baseline -= step
            depth = maxOf(a = row.maxOf { cell -> cell.depth }, b = STRUT_BELOW * scale)
            baseline
        }
    }

    private fun shareOf(side: ColumnSide): Float = when (side) {
        ColumnSide.Start -> 0f
        ColumnSide.Center -> HALF
        ColumnSide.End -> 1f
    }

    private companion object {
        private const val SIGN_GAP: Float = 0.12f
    }
}
