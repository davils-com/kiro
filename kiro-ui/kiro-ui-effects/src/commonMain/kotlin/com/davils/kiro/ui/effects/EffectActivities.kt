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

package com.davils.kiro.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize

@Composable
internal fun rememberEffectActivity(): EffectActivity = remember { EffectActivity() }

@Composable
internal fun EffectActivity.isRunning(playback: EffectPlayback, isRestedWhenEngaged: Boolean): Boolean {
    val isAwake = LocalWindowInfo.current.isWindowFocused && playback.isPlaying
    return isRunning(isPlaying = isAwake, isReduced = theme.motion.isReduced, isRestedWhenEngaged = isRestedWhenEngaged)
}

@Composable
internal fun Modifier.effectActivity(activity: EffectActivity, isWatchingPointer: Boolean = true): Modifier {
    val window = LocalWindowInfo.current
    val placed: (LayoutCoordinates) -> Unit = { coordinates ->
        activity.isVisible = isShown(bounds = coordinates.boundsInWindow(), window = window.containerSize)
    }
    val tracking = Modifier
        .onGloballyPositioned(onGloballyPositioned = placed)
        .onFocusEvent { state -> activity.isFocused = state.hasFocus }
    if (!isWatchingPointer) return this.then(tracking)
    return this.then(tracking.pointerInput(activity) { watchPointer(activity) })
}

private suspend fun PointerInputScope.watchPointer(activity: EffectActivity) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            activity.isHovered = isOver(type = event.type, wasOver = activity.isHovered)
        }
    }
}

internal fun isOver(type: PointerEventType, wasOver: Boolean): Boolean {
    if (type == PointerEventType.Enter) return true
    return type != PointerEventType.Exit && wasOver
}

internal fun isShown(bounds: Rect, window: IntSize): Boolean {
    val area = windowAreaOf(bounds = bounds, window = window)
    val visible = bounds.intersect(area)
    return visible.width > 0f && visible.height > 0f
}

private fun windowAreaOf(bounds: Rect, window: IntSize): Rect {
    if (window.width <= 0 || window.height <= 0) return bounds
    return Rect(offset = Offset.Zero, size = window.toSize())
}
