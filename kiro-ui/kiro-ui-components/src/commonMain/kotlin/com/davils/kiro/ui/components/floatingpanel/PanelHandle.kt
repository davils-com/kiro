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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.resizable.moveCursor
import com.davils.kiro.ui.components.resizable.resizeCursor
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.style.Border

private val arrows: Map<Key, Offset> = mapOf(
    Key.DirectionLeft to Offset(x = -1f, y = 0f),
    Key.DirectionRight to Offset(x = 1f, y = 0f),
    Key.DirectionUp to Offset(x = 0f, y = -1f),
    Key.DirectionDown to Offset(x = 0f, y = 1f),
)

private val alignments: Map<ResizeEdge, Alignment> = mapOf(
    ResizeEdge.Top to Alignment.TopCenter,
    ResizeEdge.Bottom to Alignment.BottomCenter,
    ResizeEdge.Start to Alignment.CenterStart,
    ResizeEdge.End to Alignment.CenterEnd,
    ResizeEdge.TopStart to Alignment.TopStart,
    ResizeEdge.TopEnd to Alignment.TopEnd,
    ResizeEdge.BottomStart to Alignment.BottomStart,
    ResizeEdge.BottomEnd to Alignment.BottomEnd,
)

@Composable
internal fun PanelHandle(state: FloatingPanelState, title: String, style: FloatingPanelStyle, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val towardsEnd = towardsEnd()
    val label = style.handleLabel(title)
    val keys = Modifier.onKeyEvent { event ->
        val isPlain = !event.isCtrlPressed && !event.isMetaPressed
        val arrow = arrows[event.key]?.takeIf { isPlain && event.type == KeyEventType.KeyDown }
        val direction = arrow?.run { copy(x = x * towardsEnd) }
        direction?.let { towards -> state.nudge(direction = towards, event = event, style = style) }
        arrow != null
    }
    Box(
        modifier = Modifier
            .then(keys)
            .semantics { contentDescription = label }
            .focusOutline(source = source, shape = style.handleShape)
            .focusAnchor()
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .padding(style.handlePadding),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = style.titleStyle,
            color = style.titleColor,
        )
    }
}

@Composable
internal fun BoxScope.ResizeHandles(state: FloatingPanelState, style: FloatingPanelStyle) {
    val towardsEnd = towardsEnd()
    Box(modifier = Modifier.matchParentSize()) {
        ResizeEdge.entries.forEach { edge ->
            val alignment = alignments.getValue(edge)
            val cursor = cursorOf(edge = edge, towardsEnd = towardsEnd)
            val drag = Modifier.dragged(
                key = edge to towardsEnd,
                state = state,
            ) { delta -> state.stretchTo(edge = edge, delta = delta.copy(x = delta.x * towardsEnd)) }
            val area = Modifier.align(alignment).extent(edge = edge, style = style)
            Box(modifier = area.pointerHoverIcon(cursor).then(drag))
        }
    }
}

@Composable
internal fun Modifier.panelDrag(state: FloatingPanelState): Modifier {
    val towardsEnd = towardsEnd()
    val drag = Modifier.dragged(
        key = towardsEnd,
        state = state,
    ) { delta -> state.dragTo(delta.copy(x = delta.x * towardsEnd)) }
    return this.pointerHoverIcon(moveCursor()).then(drag)
}

internal fun Modifier.bottomLine(border: Border?): Modifier = drawBehind {
    border?.let { line ->
        val stroke = line.width.toPx()
        drawLine(
            color = line.color,
            start = Offset(x = 0f, y = size.height - stroke / 2),
            end = Offset(x = size.width, y = size.height - stroke / 2),
            strokeWidth = stroke,
        )
    }
}

@Composable
private fun towardsEnd(): Float {
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) return -1f
    return 1f
}

private fun Modifier.dragged(key: Any, state: FloatingPanelState, onDrag: (Offset) -> Unit): Modifier =
    pointerInput(key1 = key, key2 = state) {
        var total = Offset.Zero
        try {
            detectDragGestures(
                onDragStart = {
                    total = Offset.Zero
                    state.begin()
                },
                onDragEnd = state::end,
                onDragCancel = state::end,
            ) { change, amount ->
                change.consume()
                total += amount
                onDrag(Offset(x = total.x.toDp().value, y = total.y.toDp().value))
            }
        } finally {
            state.end()
        }
    }

private fun Modifier.extent(edge: ResizeEdge, style: FloatingPanelStyle): Modifier {
    val row = fillMaxWidth().height(style.edgeArea)
    val column = fillMaxHeight().width(style.edgeArea)
    val strip = row.takeIf { edge.horizontal == 0 } ?: column
    return size(style.cornerArea).takeIf { edge.isCorner } ?: strip
}

private fun cursorOf(edge: ResizeEdge, towardsEnd: Float): PointerIcon {
    val strip = resizeCursor(isHorizontal = edge.vertical == 0)
    val corner = cornerCursor(isRising = edge.horizontal * edge.vertical * towardsEnd < 0)
    return corner.takeIf { edge.isCorner } ?: strip
}

private fun FloatingPanelState.nudge(direction: Offset, event: KeyEvent, style: FloatingPanelStyle) {
    val step = style.largeStep.takeIf { event.isShiftPressed } ?: style.step
    if (event.isAltPressed) {
        resizeBy(width = step * direction.x, height = step * direction.y)
        return
    }
    moveBy(x = step * direction.x, y = step * direction.y)
}
