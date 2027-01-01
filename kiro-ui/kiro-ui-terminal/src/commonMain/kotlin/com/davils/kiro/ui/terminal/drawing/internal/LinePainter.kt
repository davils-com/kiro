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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun
import kotlin.math.abs

private const val CENTRE: Float = 0.5f

private const val CLOSE: Float = 1.5f

internal class LinePainter(
    private val metrics: CellMetrics,
    private val book: GlyphBook,
    private val foreground: Color,
) {
    private val rules = RulePainter(metrics)
    private val parts = RecentMap<Pair<ScreenRun, Boolean>, List<SignPart>>(MOST_RUNS)

    fun DrawScope.backgrounds(line: ScreenLine) {
        line.runs.filter { run -> run.look.background.isSpecified }.forEach { run ->
            val left = metrics.left(run.column)
            drawRect(
                color = run.look.background,
                topLeft = Offset(x = left, y = 0f),
                size = Size(width = metrics.left(run.end) - left, height = metrics.height.toFloat()),
            )
        }
    }

    fun DrawScope.texts(line: ScreenLine, tint: Color?, isBlinkOff: Boolean) {
        line.runs.forEachIndexed { index, run ->
            if (isBlinkOff && run.look.isBlinking) return@forEachIndexed
            val color = tint ?: run.look.foreground.takeOrElse { foreground }
            val key = run to isFreeBehind(run, line.runs.getOrNull(index + 1))
            val signs = parts.getOrPut(key) { [of, isFree] -> SignParts.of(of, isFree) }
            signs.forEach { part -> sign(run = run, part = part, color = color) }
            if (!run.look.isPlain) with(rules) { rules(run = run, color = color, tint = tint) }
        }
    }

    private fun isFreeBehind(run: ScreenRun, next: ScreenRun?): Boolean =
        next != null && (next.column > run.end || next.text.startsWith(' '))

    private fun DrawScope.sign(run: ScreenRun, part: SignPart, color: Color) {
        if (part.kind == SignKind.Shape) return shape(part, color)
        val layout = book.textOf(keyOf(run = run, part = part, text = part.text, color = color))
        when (part.kind) {
            SignKind.Shape -> Unit
            SignKind.Row -> row(run = run, part = part, layout = layout, color = color)
            SignKind.Single -> fitted(layout = layout, column = part.column, columns = part.columns)
            SignKind.Symbol -> fitted(layout = layout, column = part.column, columns = part.columns, side = 0f)
        }
    }

    private fun DrawScope.row(run: ScreenRun, part: SignPart, layout: TextLayoutResult, color: Color) {
        val excess = layout.getLineRight(0) - part.columns * metrics.width
        val isMixed = part.text.any(::isRightToLeft)
        when {
            abs(excess) <= CLOSE -> text(layout = layout, left = part.column * metrics.width, scale = 1f)
            isMixed -> stretched(layout, part)
            !isMixed -> apart(run = run, part = part, color = color)
        }
    }

    private fun keyOf(run: ScreenRun, part: SignPart, text: String, color: Color): GlyphKey = GlyphKey(
        text = text,
        isBold = run.look.isBold,
        isItalic = run.look.isItalic,
        isSymbol = part.kind == SignKind.Symbol,
        color = color,
    )

    private fun DrawScope.apart(run: ScreenRun, part: SignPart, color: Color) {
        part.text.forEachIndexed { index, char ->
            if (char == ' ') return@forEachIndexed
            val layout = book.textOf(keyOf(run = run, part = part, text = char.toString(), color = color))
            fitted(layout = layout, column = part.column + index, columns = 1)
        }
    }

    private fun DrawScope.stretched(layout: TextLayoutResult, part: SignPart) {
        val scale = part.columns * metrics.width / maxOf(a = 1f, b = layout.getLineRight(0))
        translate(left = part.column * metrics.width) {
            scale(scaleX = scale, scaleY = 1f, pivot = Offset.Zero) { text(layout = layout, left = 0f, scale = 1f) }
        }
    }

    private fun DrawScope.fitted(layout: TextLayoutResult, column: Int, columns: Int, side: Float = CENTRE) {
        val room = columns * metrics.width
        val own = maxOf(a = 1f, b = layout.getLineRight(0))
        val scale = minOf(a = 1f, b = room / own)
        text(layout = layout, left = column * metrics.width + (room - own * scale) * side, scale = scale)
    }

    private fun DrawScope.text(layout: TextLayoutResult, left: Float, scale: Float) {
        val top = metrics.baseline - layout.firstBaseline
        if (scale == 1f) return drawText(textLayoutResult = layout, topLeft = Offset(x = left, y = top))
        translate(left = left, top = metrics.baseline - layout.firstBaseline * scale) {
            scale(scale = scale, pivot = Offset.Zero) { drawText(layout) }
        }
    }

    private fun DrawScope.shape(part: SignPart, color: Color) {
        val shape = book.shapeOf(code = part.code, box = metrics.boxOf(column = part.column, columns = part.columns))
        translate(left = metrics.left(part.column)) {
            val stroke = shape.stroke
            if (stroke == null) drawPath(path = shape.path, color = color, alpha = shape.alpha)
            if (stroke != null) drawPath(path = shape.path, color = color, style = Stroke(stroke))
        }
    }

    private fun isRightToLeft(char: Char): Boolean = char in '\u0590'..'\u08FF' || char in '\uFB1D'..'\uFEFC'

    private companion object {
        const val MOST_RUNS: Int = 2_048
    }
}
