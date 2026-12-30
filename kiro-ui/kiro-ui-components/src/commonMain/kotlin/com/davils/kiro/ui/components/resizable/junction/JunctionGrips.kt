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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.resizable.ResizableStyle
import com.davils.kiro.ui.components.resizable.moveCursor
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.focus.focusAnchor
import kotlin.math.roundToInt

@Composable
internal fun BoxScope.JunctionGrips(coordinator: ResizableCoordinator, isGripShown: Boolean, style: ResizableStyle) {
    val ranges = with(LocalDensity.current) {
        JunctionRanges(
            meeting = style.hitArea.toPx(),
            joining = style.thickness.toPx(),
            snapping = style.snapDistance.toPx(),
        )
    }
    val standing = coordinator.standing
    SideEffect {
        coordinator.ranges = ranges
        coordinator.settle(standing)
    }
    coordinator.junctions.forEach { junction ->
        key(junction.key) {
            JunctionGrip(
                junction = junction,
                coordinator = coordinator,
                isGripShown = isGripShown,
                style = style,
                modifier = Modifier.align(AbsoluteAlignment.TopLeft),
            )
        }
    }
}

@Composable
private fun JunctionGrip(
    junction: Junction,
    coordinator: ResizableCoordinator,
    isGripShown: Boolean,
    style: ResizableStyle,
    modifier: Modifier,
) {
    val latest = rememberUpdatedState(junction)
    val mover = remember(coordinator) { JunctionMover(coordinator) }
    val keys = remember(mover) { JunctionKeys(mover) }
    val hit = maxOf(a = style.hitArea, b = style.gripThickness) * 2
    val label = style.junctionLabel
    val isToggled = mover.canToggle(junction)
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.then(
            Modifier
                .absoluteOffset { centered(point = latest.value.point, size = hit.roundToPx()) }
                .size(hit)
                .semantics { describe(label = label, isToggled = isToggled) { mover.toggle(latest.value) } }
                .pointerHoverIcon(moveCursor())
                .junctionDrag(mover = mover, junction = latest)
                .junctionTap(mover = mover, junction = latest)
                .onKeyEvent { event -> keys.handle(event = event, junction = latest.value) }
                .onFocusChanged { keys.clear() }
                .focusOutline(source = source, shape = style.gripShape)
                .focusAnchor()
                .focusable(interactionSource = source),
        ),
        contentAlignment = Alignment.Center,
    ) {
        JunctionDot(isAimed = coordinator.aimed.containsAll(junction.lines), isGripShown = isGripShown, style = style)
    }
}

@Composable
private fun JunctionDot(isAimed: Boolean, isGripShown: Boolean, style: ResizableStyle) {
    val rest = style.gripColor.takeIf { isGripShown } ?: Color.Transparent
    val color by animateColor(
        targetValue = style.hoverColor.takeIf { isAimed } ?: rest,
        animationSpec = theme.colorTransition(),
    )
    if (!isGripShown && !isAimed) return
    Box(modifier = Modifier.size(style.gripThickness * 2).background(color = color, shape = style.gripShape))
}

private fun SemanticsPropertyReceiver.describe(label: String, isToggled: Boolean, action: () -> Unit) {
    contentDescription = label
    if (!isToggled) return
    onClick {
        action()
        true
    }
}

private fun Modifier.junctionDrag(mover: JunctionMover, junction: State<Junction>): Modifier = pointerInput(mover) {
    try {
        detectDragGestures(
            onDragStart = { mover.begin(junction.value) },
            onDragEnd = { mover.end() },
            onDragCancel = { mover.release() },
        ) { change, amount ->
            change.consume()
            mover.drag(amount)
        }
    } finally {
        mover.release()
    }
}

private fun Modifier.junctionTap(mover: JunctionMover, junction: State<Junction>): Modifier {
    if (junction.value.isJoined) {
        return pointerInput(mover, true) { detectTapGestures(onDoubleTap = { mover.part(junction.value) }) }
    }
    return pointerInput(mover, false) { detectTapGestures(onTap = { mover.join(junction.value) }) }
}

private fun centered(point: Offset, size: Int): IntOffset =
    IntOffset(x = point.x.roundToInt() - size / 2, y = point.y.roundToInt() - size / 2)
