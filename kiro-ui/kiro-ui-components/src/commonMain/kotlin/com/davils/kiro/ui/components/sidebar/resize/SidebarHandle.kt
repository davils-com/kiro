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

package com.davils.kiro.ui.components.sidebar.resize

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.resizable.ResizableHandle
import com.davils.kiro.ui.components.resizable.junction.HandleMoves
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.sidebar.SidebarStyle

@Composable
internal fun BoxScope.SidebarHandle(state: SidebarState, reach: SidebarReach, side: Side, style: SidebarStyle) {
    val isLeading = side == Side.Start
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val sign = 1f.takeIf { isLeading != isReversed } ?: -1f
    val density = LocalDensity.current
    val moves = HandleMoves(
        begin = { state.grab(reach.current) },
        dragTo = { pixels ->
            val distance = with(density) { (pixels * sign).toDp() }
            state.grabbed?.let { start -> reach.resize(state = state, width = start + distance) }
        },
        end = state::release,
        nudge = { direction -> reach.nudge(state = state, direction = direction * sign) },
    )
    val inside = minOf(a = style.railWidth / 2, b = style.section)
    val lean = style.railWidth / 2 - inside + style.handle.thickness / 2
    val alignment = Alignment.CenterEnd.takeIf { isLeading } ?: Alignment.CenterStart
    Box(modifier = Modifier.align(alignment).fillMaxHeight().width(style.handle.thickness)) {
        ResizableHandle(
            orientation = Orientation.Horizontal,
            isGripShown = false,
            moves = moves,
            style = style.handle,
            modifier = Modifier
                .spoken(state = state, reach = reach, label = style.resizeLabel)
                .pointerInput(state) { detectTapGestures(onDoubleTap = { state.resize(null) }) }
                .toggled(state = state, isCollapsible = reach.collapsed != null),
            lean = lean * sign,
        )
    }
}

private fun Modifier.spoken(state: SidebarState, reach: SidebarReach, label: String): Modifier = semantics {
    contentDescription = label
    progressBarRangeInfo = ProgressBarRangeInfo(
        current = reach.current.value,
        range = (reach.collapsed ?: reach.least).value..reach.most.value,
    )
    setProgress { width ->
        reach.resize(state = state, width = width.dp)
        true
    }
}

private fun Modifier.toggled(state: SidebarState, isCollapsible: Boolean): Modifier = onKeyEvent { event ->
    val isToggle = isCollapsible && event.type == KeyEventType.KeyDown && event.key == Key.Enter
    if (isToggle) state.toggle()
    isToggle
}
