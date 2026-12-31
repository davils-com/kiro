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

package com.davils.kiro.ui.components.scrollarea.scrollbar

import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.scrollarea.ScrollAreaStyle
import com.davils.kiro.ui.core.layout.edgeGrip

@Composable
internal fun ScrollFrame(
    vertical: ScrollbarAdapter?,
    horizontal: ScrollbarAdapter?,
    modifier: Modifier,
    style: ScrollAreaStyle,
    viewport: @Composable (gutter: Modifier) -> Unit,
) {
    val end = style.thickness.takeIf { vertical != null } ?: 0.dp
    val bottom = style.thickness.takeIf { horizontal != null } ?: 0.dp
    val bar = barStyleOf(style)
    val isStopped = style.isContained && (vertical != null || horizontal != null)
    val scope = rememberCoroutineScope()
    val leftover = remember(scope) { LeftoverStop(scope) }
    val stop = Modifier.stops(leftover).takeIf { isStopped } ?: Modifier
    Box(modifier = modifier.then(stop)) {
        viewport(gutterOf(end = end, bottom = bottom, style = style))
        vertical?.let { adapter ->
            VerticalScrollbar(
                adapter = adapter,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .then(ScrollbarSizeElement)
                    .fillMaxHeight()
                    .padding(bottom = bottom)
                    .width(style.thickness)
                    .padding(style.inset)
                    .edgeGrip(),
                style = bar,
            )
        }
        horizontal?.let { adapter ->
            HorizontalScrollbar(
                adapter = adapter,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .then(ScrollbarSizeElement)
                    .fillMaxWidth()
                    .padding(end = end)
                    .height(style.thickness)
                    .padding(style.inset)
                    .edgeGrip(),
                style = bar,
            )
        }
    }
}

private fun gutterOf(end: Dp, bottom: Dp, style: ScrollAreaStyle): Modifier {
    if (style.isOverlaid) return Modifier
    return Modifier.padding(end = end, bottom = bottom)
}

private fun Modifier.stops(leftover: LeftoverStop): Modifier {
    val contained = nestedScroll(leftover).moves(leftover)
    return contained.wheelStop()
}

private fun Modifier.moves(leftover: LeftoverStop): Modifier = pointerInput(leftover) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val isMoving = event.type == PointerEventType.Scroll || event.changes.any { change -> change.pressed }
            if (isMoving) leftover.move()
        }
    }
}

private fun Modifier.wheelStop(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val isWheel = event.type == PointerEventType.Scroll
            val turned = event.changes.filter { change -> isWheel && change.scrollDelta != Offset.Zero }
            turned.forEach(PointerInputChange::consume)
        }
    }
}

private fun barStyleOf(style: ScrollAreaStyle): ScrollbarStyle = ScrollbarStyle(
    minimalHeight = style.minimalThumbLength,
    thickness = style.thickness - style.inset * 2,
    shape = style.thumbShape,
    hoverDurationMillis = style.hoverDurationMillis,
    unhoverColor = style.thumbColor,
    hoverColor = style.thumbHoverColor,
)
