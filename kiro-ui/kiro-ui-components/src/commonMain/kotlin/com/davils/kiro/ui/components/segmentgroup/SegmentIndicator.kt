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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.isSpecified
import com.davils.kiro.ui.components.Orientation

internal fun DrawScope.drawIndicator(start: Float, end: Float, orientation: Orientation, style: SegmentGroupStyle) {
    val extent = (end - start).coerceAtLeast(minimumValue = 0f)
    val inset = style.padding.toPx()
    val thickness = style.indicatorThickness.takeIf { length -> length.isSpecified }?.toPx()
    val isMirrored = layoutDirection == LayoutDirection.Rtl
    val area = when (orientation) {
        Orientation.Horizontal -> Size(width = extent, height = thickness ?: size.height - inset * 2)
        Orientation.Vertical -> Size(width = thickness ?: size.width - inset * 2, height = extent)
    }
    val leading = inset + start
    val trailing = size.width - inset - area.width
    val origin = when (orientation) {
        Orientation.Horizontal -> {
            Offset(x = (trailing - start).takeIf { isMirrored } ?: leading, y = size.height - inset - area.height)
        }

        Orientation.Vertical -> {
            Offset(x = inset.takeIf { isMirrored } ?: trailing, y = leading)
        }
    }
    val outline = style.indicatorShape.createOutline(size = area, layoutDirection = layoutDirection, density = this)
    val border = style.indicatorBorder.width.toPx()
    translate(left = origin.x, top = origin.y) {
        drawOutline(outline = outline, color = style.indicatorColor)
        if (border > 0f) {
            drawOutline(outline = outline, color = style.indicatorBorder.color, style = Stroke(width = border))
        }
    }
}
