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

package com.davils.kiro.ui.media.device

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.core.style.Border
import kotlin.math.roundToInt

@Composable
internal fun PhoneFrame(look: PhoneLook, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val shape = remember(look) { screenShapeOf(look) }
    val drawn = Modifier.drawWithCache {
        val geometry = PhoneGeometry(width = size.width, height = size.height, look = look)
        onDrawWithContent {
            drawBody(geometry = geometry, look = look)
            drawContent()
            drawFront(geometry = geometry, look = look)
        }
    }
    Layout(
        content = { Box(modifier = Modifier.clip(shape), propagateMinConstraints = true, content = content) },
        modifier = modifier.then(Modifier.width(look.width).aspectRatio(look.aspectRatio).then(drawn)),
    ) { measurables, constraints ->
        val width = constraints.maxWidth.takeIf { constraints.hasBoundedWidth } ?: look.width.roundToPx()
        val fitted = (width / look.aspectRatio).roundToInt()
        val height = constraints.maxHeight.takeIf { constraints.hasBoundedHeight } ?: fitted
        val screen = PhoneGeometry(width = width.toFloat(), height = height.toFloat(), look = look).screen
        val bounds = Constraints.fixed(width = screen.width.roundToInt(), height = screen.height.roundToInt())
        val placeable = measurables.first().measure(bounds)
        layout(width = width, height = height) {
            placeable.place(x = screen.left.roundToInt(), y = screen.top.roundToInt())
        }
    }
}

private fun DrawScope.drawBody(geometry: PhoneGeometry, look: PhoneLook) {
    look.buttons.forEach { button ->
        drawRounded(rect = geometry.button(button), radius = geometry.depth, color = look.buttonColor)
    }
    drawRounded(rect = geometry.body, radius = geometry.bodyRadius, color = look.bodyColor)
    drawEdge(rect = geometry.body, radius = geometry.bodyRadius, border = look.bodyBorder)
    drawRounded(rect = geometry.screen, radius = geometry.screenRadius, color = look.screenColor)
}

private fun DrawScope.drawFront(geometry: PhoneGeometry, look: PhoneLook) {
    drawEdge(rect = geometry.screen, radius = geometry.screenRadius, border = look.screenBorder)
    drawRounded(rect = geometry.cutout, radius = geometry.cutout.height / 2f, color = look.cutoutColor)
}

private fun DrawScope.drawRounded(rect: Rect, radius: Float, color: Color) {
    drawRoundRect(color = color, topLeft = rect.topLeft, size = rect.size, cornerRadius = CornerRadius(radius))
}

private fun DrawScope.drawEdge(rect: Rect, radius: Float, border: Border) {
    val width = border.width.toPx()
    if (width <= 0f) return
    val inner = rect.deflate(width / 2f)
    drawRoundRect(
        color = border.color,
        topLeft = inner.topLeft,
        size = inner.size,
        cornerRadius = CornerRadius((radius - width / 2f).coerceAtLeast(0f)),
        style = Stroke(width = width),
    )
}
