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

package com.davils.kiro.ui.components.guides

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private const val COLUMNS: Int = 12
private const val GAP_STEPS: Float = 4f
private const val HATCH_STEPS: Float = 1.5f
private const val MARK_STEPS: Float = 3f

/**
 * Draws layout guides over its content, to show how a page is built: the lines of columns and rows, their gutters
 * hatched or dotted, and a mark at each corner.
 *
 * The guides are decoration. They are drawn only, so they take no pointer and no focus and a screen reader does not
 * know them; the content below them works as before. The number of columns and rows, the gutters and the strokes are
 * values of the style, such as `guidesStyle().copy(columns = 4, rows = 3)`.
 *
 * @param modifier the modifier of the content with its guides.
 * @param style the columns, rows, gutters, marks and strokes of the guides.
 * @param content the content the guides lie over, in a box.
 * @since 1.0.0
 */
@Composable
public fun Guides(
    modifier: Modifier = Modifier,
    style: GuidesStyle = guidesStyle(),
    content: @Composable BoxScope.() -> Unit,
) {
    val guides = Modifier.drawWithContent {
        drawContent()
        drawGuides(style)
    }
    Box(modifier = modifier.then(guides), content = content)
}

private fun DrawScope.drawGuides(style: GuidesStyle) {
    val margin = style.margin.toPx()
    val frame = Rect(left = margin, top = margin, right = size.width - margin, bottom = size.height - margin)
    val columns = GuideTracks(length = size.width, count = style.columns, gap = style.columnGap.toPx(), margin = margin)
    val rows = GuideTracks(length = size.height, count = style.rows, gap = style.rowGap.toPx(), margin = margin)
    val stroke = style.lineWidth.toPx()
    columns.gutters.forEach { gutter ->
        drawGutter(area = frame.copy(left = gutter.start, right = gutter.endInclusive), style = style)
    }
    rows.gutters.forEach { gutter ->
        drawGutter(area = frame.copy(top = gutter.start, bottom = gutter.endInclusive), style = style)
    }
    columns.lines.forEach { x ->
        val start = Offset(x, frame.top)
        drawLine(color = style.lineColor, start = start, end = Offset(x, frame.bottom), strokeWidth = stroke)
    }
    rows.lines.forEach { y ->
        val start = Offset(frame.left, y)
        drawLine(color = style.lineColor, start = start, end = Offset(frame.right, y), strokeWidth = stroke)
    }
    listOf(frame.topLeft, frame.topRight, frame.bottomLeft, frame.bottomRight).forEach { corner ->
        drawMark(center = corner, style = style)
    }
}

private fun DrawScope.drawGutter(area: Rect, style: GuidesStyle) {
    when (style.gutter) {
        GuideGutter.None -> Unit
        GuideGutter.Hatched -> drawHatching(area = area, style = style)
        GuideGutter.Dotted -> drawDots(area = area, style = style)
    }
}

private fun DrawScope.drawHatching(area: Rect, style: GuidesStyle) {
    val spacing = style.gutterSpacing.toPx().coerceAtLeast(1f)
    val count = ((area.width + area.height) / spacing).toInt()
    clipRect(left = area.left, top = area.top, right = area.right, bottom = area.bottom) {
        repeat(count + 1) { index ->
            val x = area.left - area.height + index * spacing
            drawLine(
                color = style.gutterColor,
                start = Offset(x = x, y = area.bottom),
                end = Offset(x = x + area.height, y = area.top),
                strokeWidth = style.gutterStroke.toPx(),
            )
        }
    }
}

private fun DrawScope.drawDots(area: Rect, style: GuidesStyle) {
    val spacing = style.gutterSpacing.toPx().coerceAtLeast(1f)
    val across = (area.width / spacing).toInt().coerceAtLeast(1)
    val along = (area.height / spacing).toInt().coerceAtLeast(1)
    val first = Offset(x = area.left + (area.width - (across - 1) * spacing) / 2, y = area.top + spacing / 2)
    repeat(across * along) { index ->
        val place = Offset(x = index % across * spacing, y = index / across * spacing)
        drawCircle(color = style.gutterColor, radius = style.gutterStroke.toPx() / 2, center = first + place)
    }
}

private fun DrawScope.drawMark(center: Offset, style: GuidesStyle) {
    val half = style.markSize.toPx() / 2
    when (style.mark) {
        GuideMark.None -> Unit
        GuideMark.Plus -> drawPlus(center = center, half = half, style = style)
        GuideMark.Dot -> drawCircle(color = style.markColor, radius = half, center = center)
        GuideMark.Square -> drawSquare(center = center, half = half, style = style)
    }
}

private fun DrawScope.drawPlus(center: Offset, half: Float, style: GuidesStyle) {
    val stroke = style.markStroke.toPx()
    val across = Offset(x = half, y = 0f)
    val along = Offset(x = 0f, y = half)
    drawLine(color = style.markColor, start = center - across, end = center + across, strokeWidth = stroke)
    drawLine(color = style.markColor, start = center - along, end = center + along, strokeWidth = stroke)
}

private fun DrawScope.drawSquare(center: Offset, half: Float, style: GuidesStyle) {
    drawRect(
        color = style.markColor,
        topLeft = center - Offset(x = half, y = half),
        size = Size(width = half * 2, height = half * 2),
        style = Stroke(width = style.markStroke.toPx()),
    )
}

internal fun defaultGuidesStyle(theme: Theme): GuidesStyle {
    val colors = theme.colors
    return GuidesStyle(
        columns = COLUMNS,
        rows = 0,
        columnGap = theme.spacing(GAP_STEPS),
        rowGap = theme.spacing(GAP_STEPS),
        margin = theme.spacing(2f),
        lineColor = colors.stroke.default,
        lineWidth = theme.borders.thin,
        gutter = GuideGutter.Hatched,
        gutterColor = colors.stroke.default,
        gutterSpacing = theme.spacing(HATCH_STEPS),
        gutterStroke = theme.borders.thin,
        mark = GuideMark.Plus,
        markSize = theme.spacing(MARK_STEPS),
        markColor = colors.content.subtle,
        markStroke = theme.borders.thin,
    )
}
