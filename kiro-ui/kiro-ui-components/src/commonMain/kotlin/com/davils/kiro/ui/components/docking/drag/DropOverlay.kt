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
package com.davils.kiro.ui.components.docking.drag

import androidx.compose.animation.core.animateRectAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.style.DockDropStyle
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

@Composable
internal fun DropOverlay(scene: DockScene) {
    val drag = scene.state.drag
    val held = drag.held ?: return
    val style = scene.style.drop
    val spot = drag.drop?.takeIf { found -> found.area === scene.area }?.spot
    val strips = scene.area.hiddenStripes(layout = scene.layout, view = held.view)
    Canvas(modifier = Modifier.fillMaxSize().clearAndSetSemantics {}) {
        strips.forEach { strip -> drawRect(color = style.stripContainer, topLeft = strip.topLeft, size = strip.size) }
    }
    spot?.let { found -> Place(spot = found, style = style) }
    val position = scene.area.localOf(drag.pointer)
    if (position.isSpecified) Ghost(item = held.item, position = position, scene = scene)
}

@Composable
private fun Place(spot: DropSpot, style: DockDropStyle) {
    val bounds by animateRectAsState(targetValue = spot.bounds, animationSpec = style.animation)
    Canvas(modifier = Modifier.fillMaxSize().clearAndSetSemantics {}) {
        drawPlace(bounds = bounds, style = style)
        spot.line?.let { line -> drawInsertion(line = line, style = style) }
    }
}

@Composable
private fun Ghost(item: DockItem, position: Offset, scene: DockScene) {
    val style = scene.style.drop
    val panel = style.ghost
    val body = Modifier
        .besidePointer(pointer = position, gap = style.ghostOffset)
        .clearAndSetSemantics {}
        .boxShadow(shape = panel.shape, shadow = panel.shadow)
        .surface(shape = panel.shape, color = panel.container, ring = panel.ring)
        .padding(panel.padding)
    Row(
        modifier = body,
        horizontalArrangement = Arrangement.spacedBy(scene.style.tabs.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides panel.content,
            LocalIconStyle provides IconStyle(size = scene.style.tabs.iconSize),
        ) {
            item.icon?.let { icon -> Icon(icon = icon, contentDescription = null) }
            Text(
                text = item.title,
                modifier = Modifier.widthIn(max = scene.style.tabs.maxWidth),
                style = style.ghostTextStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun Modifier.besidePointer(pointer: Offset, gap: Dp): Modifier = layout { measurable, constraints ->
    val ghost = measurable.measure(constraints.copyMaxDimensions())
    val area = IntSize(width = constraints.maxWidth, height = constraints.maxHeight)
    layout(width = area.width, height = area.height) {
        val wanted = (pointer + Offset(x = gap.toPx(), y = gap.toPx())).round()
        val isInside = pointer in area.toSize().toRect()
        val kept = IntOffset(
            x = wanted.x.coerceAtMost((area.width - ghost.width).coerceAtLeast(0)),
            y = wanted.y.coerceAtMost((area.height - ghost.height).coerceAtLeast(0)),
        )
        ghost.place(kept.takeIf { isInside } ?: wanted)
    }
}

private fun DrawScope.drawPlace(bounds: Rect, style: DockDropStyle) {
    val outline = style.shape.createOutline(size = bounds.size, layoutDirection = layoutDirection, density = this)
    val stroke = Stroke(style.border.width.toPx())
    translate(left = bounds.left, top = bounds.top) {
        drawOutline(outline = outline, color = style.container)
        drawOutline(outline = outline, color = style.border.color, style = stroke)
    }
}

private fun DrawScope.drawInsertion(line: Rect, style: DockDropStyle) {
    drawLine(
        color = style.line.color,
        start = line.topLeft,
        end = line.bottomRight,
        strokeWidth = style.line.width.toPx(),
    )
}
