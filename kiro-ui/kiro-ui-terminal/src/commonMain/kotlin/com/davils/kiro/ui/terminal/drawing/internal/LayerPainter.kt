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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.terminal.screen.ScreenPicture
import com.davils.kiro.ui.terminal.screen.ScreenPictureLayer
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.ScreenText
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import kotlin.math.ceil
import kotlin.math.roundToInt

internal class LayerPainter(
    private val metrics: CellMetrics,
    private val book: GlyphBook,
    private val foreground: Color,
) {
    private val rules = RulePainter(metrics)

    fun DrawScope.pictures(screen: TerminalScreen, layer: ScreenPictureLayer) {
        screen.pictures.filter { picture -> picture.layer == layer }.forEach { picture -> picture(picture) }
    }

    fun DrawScope.texts(screen: TerminalScreen, isBlinkOff: Boolean) {
        val shown = screen.texts.filterNot { text -> isBlinkOff && text.look.isBlinking }
        shown.forEach { text -> inside(rows = text.rows, columns = text.columns) { text(text) } }
    }

    private fun DrawScope.picture(picture: ScreenPicture) {
        val [left, right] = edges(from = picture.area.left, length = picture.area.width, cell = metrics.width)
        val [top, bottom] =
            edges(from = picture.area.top, length = picture.area.height, cell = metrics.height.toFloat())
        inside(rows = picture.rows, columns = picture.columns) {
            drawImage(
                image = picture.image,
                srcOffset = picture.cut.topLeft,
                srcSize = picture.cut.size,
                dstOffset = IntOffset(x = left, y = top),
                dstSize = IntSize(width = right - left, height = bottom - top),
                filterQuality = FilterQuality.Medium,
            )
        }
    }

    private fun edges(from: Float, length: Float, cell: Float): Pair<Int, Int> {
        val start = (from * cell).roundToInt()
        return start to maxOf(a = start + 1, b = ((from + length) * cell).roundToInt())
    }

    private fun DrawScope.inside(rows: IntRange, columns: IntRange, block: DrawScope.() -> Unit) {
        clipRect(
            left = metrics.left(columns.first),
            top = metrics.top(rows.first),
            right = metrics.left(columns.last + 1),
            bottom = metrics.top(rows.last + 1),
            block = block,
        )
    }

    private fun DrawScope.text(text: ScreenText) {
        val color = text.look.foreground.takeOrElse { foreground }
        val width = text.area.width * metrics.width
        val rest = text.area.height * metrics.height - metrics.height * text.scale
        translate(left = text.area.left * metrics.width, top = text.area.top * metrics.height + rest * text.down) {
            sign(text = text, color = color, width = width)
            val columns = ceil(text.area.width / text.scale).toInt()
            val run = ScreenRun(column = 0, columns = columns, text = " ", look = text.look, isCluster = true)
            if (!text.look.isPlain) {
                scale(scale = text.scale, pivot = Offset.Zero) {
                    with(rules) { rules(run = run, color = color, tint = null) }
                }
            }
        }
    }

    private fun DrawScope.sign(text: ScreenText, color: Color, width: Float) {
        val key = GlyphKey(
            text = text.text,
            isBold = text.look.isBold,
            isItalic = text.look.isItalic,
            isSymbol = SignParts.isSymbol(text.text),
            color = color,
            scale = text.scale,
        )
        val layout = book.textOf(key)
        val own = maxOf(a = 1f, b = layout.getLineRight(0))
        val squeeze = minOf(a = 1f, b = width / own)
        val top = metrics.baseline * text.scale - layout.firstBaseline
        translate(left = (width - own * squeeze) * text.across, top = top) {
            scale(scaleX = squeeze, scaleY = 1f, pivot = Offset.Zero) { drawText(layout) }
        }
    }
}
