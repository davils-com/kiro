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

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.davils.kiro.ui.terminal.screen.LineScale
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenCursorShape
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.screen.ScreenPictureLayer
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.screen.UnderlineLook
import com.davils.kiro.ui.terminal.view.TerminalMarkColors
import com.davils.kiro.ui.terminal.view.TerminalViewStyle

internal class ScreenPainter(val metrics: CellMetrics, book: GlyphBook, private val style: TerminalViewStyle) {
    private val colors = style.colors
    private val painter = LinePainter(metrics = metrics, book = book, foreground = colors.foreground)
    private val rules = RulePainter(metrics)
    private val layers = LayerPainter(metrics = metrics, book = book, foreground = colors.foreground)
    private val covered = TerminalMarkColors(background = colors.cursor, foreground = colors.cursorText)
    private val selected = TerminalMarkColors(background = colors.selection, foreground = colors.selectionText)

    fun DrawScope.screen(screen: TerminalScreen, marks: List<ScreenMark>, isBlinkOff: Boolean) {
        with(layers) { pictures(screen, ScreenPictureLayer.BelowBackground) }
        screen.lines.forEachIndexed { row, line ->
            inLine(row = row, line = line) { with(painter) { backgrounds(line) } }
        }
        with(layers) { pictures(screen, ScreenPictureLayer.BelowText) }
        screen.lines.forEachIndexed { row, line ->
            inLine(row = row, line = line) { texts(line = line, tint = null, isBlinkOff = isBlinkOff) }
        }
        marks.forEach { mark -> mark(screen = screen, mark = mark, isBlinkOff = isBlinkOff) }
        with(layers) {
            texts(screen, isBlinkOff)
            pictures(screen, ScreenPictureLayer.AboveText)
        }
        badges(screen)
    }

    private fun DrawScope.badges(screen: TerminalScreen) {
        screen.badges.forEach { badge ->
            val width = style.padding.toPx() / BADGE_PARTS
            drawRoundRect(
                color = style.badges.of(badge.kind),
                topLeft = Offset(x = -width * 2, y = metrics.top(badge.row) + metrics.line),
                size = Size(width = width, height = (metrics.height - metrics.line * 2).toFloat()),
                cornerRadius = CornerRadius(width / 2),
            )
        }
    }

    fun DrawScope.cursor(screen: TerminalScreen, cursor: ScreenCursor, isFocused: Boolean) {
        val line = screen.lines.getOrNull(cursor.row) ?: return
        val place = placeOf(row = cursor.row, columns = cursor.column until cursor.column + cursor.columns, line = line)
        val thickness = style.cursorWidth.toPx()
        val colors = cursor.colors ?: covered
        if (!isFocused) return outline(place, colors.background)
        when (cursor.shape) {
            ScreenCursorShape.Block -> block(line = line, row = cursor.row, place = place, colors = colors)
            ScreenCursorShape.Underline -> filled(place.copy(top = place.bottom - thickness), colors.background)
            ScreenCursorShape.Bar -> filled(place.copy(right = place.left + thickness), colors.background)
        }
    }

    private fun DrawScope.block(line: ScreenLine, row: Int, place: Rect, colors: TerminalMarkColors) {
        tinted(line = line, row = row, place = place, colors = colors, isBlinkOff = false)
    }

    private fun DrawScope.filled(place: Rect, color: Color) {
        drawRect(color = color, topLeft = place.topLeft, size = place.size)
    }

    fun DrawScope.draft(text: String, cursor: ScreenCursor) {
        val run = ScreenRun(column = cursor.column, columns = text.length, text = text)
        val line = ScreenLine(listOf(run))
        val place = placeOf(row = cursor.row, columns = run.column until run.end, line = line)
        drawRect(color = colors.background, topLeft = place.topLeft, size = place.size)
        inLine(row = cursor.row, line = line) {
            texts(line = line, tint = null, isBlinkOff = false)
            with(rules) {
                underline(
                    kind = UnderlineLook.Straight,
                    color = colors.foreground,
                    left = place.left,
                    width = place.width,
                )
            }
        }
    }

    private fun DrawScope.texts(line: ScreenLine, tint: Color?, isBlinkOff: Boolean) {
        with(painter) { texts(line = line, tint = tint, isBlinkOff = isBlinkOff) }
    }

    private fun DrawScope.outline(place: Rect, color: Color) {
        val inset = metrics.line / 2f
        drawRect(
            color = color,
            topLeft = place.topLeft + Offset(x = inset, y = inset),
            size = Size(width = place.width - metrics.line, height = place.height - metrics.line),
            style = Stroke(metrics.line.toFloat()),
        )
    }

    private fun DrawScope.mark(screen: TerminalScreen, mark: ScreenMark, isBlinkOff: Boolean) {
        val line = screen.lines.getOrNull(mark.row) ?: return
        val place = placeOf(row = mark.row, columns = mark.columns, line = line)
        val colors = when (mark.kind) {
            ScreenMarkKind.Match -> style.match
            ScreenMarkKind.CurrentMatch -> style.currentMatch
            ScreenMarkKind.Selection -> selected
            ScreenMarkKind.Link -> return link(place)
        }
        tinted(line = line, row = mark.row, place = place, colors = colors, isBlinkOff = isBlinkOff)
    }

    private fun DrawScope.link(place: Rect) {
        translate(top = place.top) {
            with(rules) {
                underline(
                    kind = UnderlineLook.Straight,
                    color = colors.foreground,
                    left = place.left,
                    width = place.width,
                )
            }
        }
    }

    private fun DrawScope.tinted(
        line: ScreenLine,
        row: Int,
        place: Rect,
        colors: TerminalMarkColors,
        isBlinkOff: Boolean,
    ) {
        clipRect(left = place.left, top = place.top, right = place.right, bottom = place.bottom) {
            drawRect(color = colors.background, topLeft = place.topLeft, size = place.size)
            inLine(row = row, line = line) { texts(line = line, tint = colors.foreground, isBlinkOff = isBlinkOff) }
        }
    }

    private fun placeOf(row: Int, columns: IntRange, line: ScreenLine): Rect {
        val factor = 1.takeIf { line.scale == LineScale.Single } ?: 2
        val top = metrics.top(row)
        return Rect(
            left = metrics.left(columns.first) * factor,
            top = top,
            right = metrics.left(columns.last + 1) * factor,
            bottom = top + metrics.height,
        )
    }

    private fun DrawScope.inLine(row: Int, line: ScreenLine, block: DrawScope.() -> Unit) {
        val top = metrics.top(row)
        val height = metrics.height.toFloat()
        when (line.scale) {
            LineScale.Single -> translate(top = top, block = block)
            LineScale.Wide -> larger(top = top, clip = top, down = 1f, block = block)
            LineScale.UpperHalf -> larger(top = top, clip = top, down = 2f, block = block)
            LineScale.LowerHalf -> larger(top = top - height, clip = top, down = 2f, block = block)
        }
    }

    private fun DrawScope.larger(top: Float, clip: Float, down: Float, block: DrawScope.() -> Unit) {
        clipRect(left = 0f, top = clip, right = size.width, bottom = clip + metrics.height) {
            translate(top = top) { scale(scaleX = 2f, scaleY = down, pivot = Offset.Zero, block = block) }
        }
    }

    private companion object {
        const val BADGE_PARTS: Int = 4
    }
}
