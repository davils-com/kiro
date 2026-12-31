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

package com.davils.kiro.ui.components.resizable

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.resizable.junction.HandleMoves
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor

@Composable
internal fun ResizableHandle(
    orientation: Orientation,
    isGripShown: Boolean,
    moves: HandleMoves,
    style: ResizableStyle,
    modifier: Modifier = Modifier,
    lean: Dp = 0.dp,
    onPlaced: (LayoutCoordinates) -> Unit = {},
) {
    val latest = rememberUpdatedState(moves)
    val source = remember { MutableInteractionSource() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val isHorizontal = orientation == Orientation.Horizontal
    val isHovered by source.collectIsHoveredAsState()
    var isDragged by remember { mutableStateOf(false) }
    val isLit = isHovered || isDragged
    val line by animateColor(
        targetValue = colorOf(isFocusVisible = isFocusVisible, isLit = isLit, rest = style.color, style = style),
        animationSpec = theme.colorTransition(),
    )
    val grip by animateColor(
        targetValue = colorOf(isFocusVisible = false, isLit = isLit, rest = style.gripColor, style = style),
        animationSpec = theme.colorTransition(),
    )
    val cursor = resizeCursor(isHorizontal = isHorizontal)
    val divider = Modifier.drawBehind {
        val stroke = (style.thickness + style.focusWidth * focusSteps(isFocusVisible)).toPx()
        val place = style.thickness.roundToPx()
        val middle = place / 2f - shiftOf(place = place, hit = hitOf(style), lean = lean)
        val start = Offset(x = middle, y = 0f).takeIf { isHorizontal } ?: Offset(x = 0f, y = middle)
        val end = Offset(x = middle, y = size.height).takeIf { isHorizontal } ?: Offset(x = size.width, y = middle)
        drawLine(color = line, start = start, end = end, strokeWidth = stroke)
    }
    Box(
        modifier = Modifier
            .onGloballyPositioned(onPlaced)
            .expandedHitArea(isHorizontal = isHorizontal, style = style, lean = lean)
            .then(modifier)
            .then(divider)
            .pointerHoverIcon(cursor)
            .hoverable(interactionSource = source)
            .handleDrag(isHorizontal = isHorizontal, moves = latest) { dragged -> isDragged = dragged }
            .handleKeys(isHorizontal = isHorizontal, moves = latest)
            .focusAnchor()
            .focusable(interactionSource = source),
        contentAlignment = Alignment.Center,
    ) {
        if (isGripShown) {
            Box(
                modifier = gripSizeOf(
                    isHorizontal = isHorizontal,
                    style = style,
                ).background(color = grip, shape = style.gripShape),
            )
        }
    }
}

private fun Modifier.handleDrag(
    isHorizontal: Boolean,
    moves: State<HandleMoves>,
    onDrag: (Boolean) -> Unit,
): Modifier = pointerInput(isHorizontal) {
    var total = 0f
    try {
        detectDragGestures(
            onDragStart = {
                total = 0f
                onDrag(true)
                moves.value.begin()
            },
            onDragEnd = {
                onDrag(false)
                moves.value.end()
            },
            onDragCancel = {
                onDrag(false)
                moves.value.end()
            },
        ) { change, amount ->
            change.consume()
            total += amount.x.takeIf { isHorizontal } ?: amount.y
            moves.value.dragTo(total)
        }
    } finally {
        onDrag(false)
        moves.value.end()
    }
}

private fun Modifier.handleKeys(isHorizontal: Boolean, moves: State<HandleMoves>): Modifier = onKeyEvent { event ->
    val step = keyStepOf(key = event.key, isHorizontal = isHorizontal)
        .takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
    step?.let(moves.value.nudge)
    step != null
}

private fun Modifier.expandedHitArea(isHorizontal: Boolean, style: ResizableStyle, lean: Dp): Modifier = layout {
        measurable,
        constraints,
    ->
    val main = hitOf(style)
    val stretched = Constraints.fixed(width = main, height = constraints.maxHeight).takeIf { isHorizontal }
        ?: Constraints.fixed(width = constraints.maxWidth, height = main)
    val placeable = measurable.measure(stretched)
    layout(width = constraints.maxWidth, height = constraints.maxHeight) {
        val place = constraints.maxWidth.takeIf { isHorizontal } ?: constraints.maxHeight
        val shift = shiftOf(place = place, hit = main, lean = lean)
        placeable.place(x = shift.takeIf { isHorizontal } ?: 0, y = shift.takeUnless { isHorizontal } ?: 0)
    }
}

private fun Density.hitOf(style: ResizableStyle): Int =
    maxOf(a = style.hitArea.roundToPx(), b = style.gripThickness.roundToPx())

private fun Density.shiftOf(place: Int, hit: Int, lean: Dp): Int = (place - hit) / 2 + lean.roundToPx()

private val horizontalKeys: Map<Key, Float> = mapOf(Key.DirectionRight to 1f, Key.DirectionLeft to -1f)
private val verticalKeys: Map<Key, Float> = mapOf(Key.DirectionDown to 1f, Key.DirectionUp to -1f)

private fun keyStepOf(key: Key, isHorizontal: Boolean): Float? {
    if (isHorizontal) return horizontalKeys[key]
    return verticalKeys[key]
}

private fun gripSizeOf(isHorizontal: Boolean, style: ResizableStyle): Modifier {
    if (isHorizontal) return Modifier.size(width = style.gripThickness, height = style.gripLength)
    return Modifier.size(width = style.gripLength, height = style.gripThickness)
}

private fun colorOf(isFocusVisible: Boolean, isLit: Boolean, rest: Color, style: ResizableStyle): Color {
    if (isFocusVisible) return style.focusColor
    return style.hoverColor.takeIf { isLit } ?: rest
}

private fun focusSteps(isFocusVisible: Boolean): Int {
    if (isFocusVisible) return 2
    return 0
}
