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

package com.davils.kiro.ui.audio.timeline

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val steps: Map<Key, Int> = mapOf(Key.DirectionLeft to -1, Key.DirectionRight to 1)
private val closer: Set<Key> = setOf(Key.Plus, Key.Equals, Key.NumPadAdd)
private val farther: Set<Key> = setOf(Key.Minus, Key.NumPadSubtract)

internal class RulerKeys(private val state: TimelineState, private val style: TimeRulerStyle) {
    fun actionsOf(event: KeyEvent, shown: Duration): List<TimelineAction> {
        val isOther = event.type != KeyEventType.KeyDown || event.isAltPressed
        if (isOther || event.isCtrlPressed || event.isMetaPressed) return emptyList()
        val seeks = targetOf(event.key)?.let { position -> seekTo(position = position, shown = shown) }
        return seeks ?: listOfNotNull(zoomOf(event.key))
    }

    fun seekTo(position: Duration, shown: Duration): List<TimelineAction> {
        val inside = position.coerceIn(minimumValue = Duration.ZERO, maximumValue = state.duration)
        val isSeen = inside in state.scroll..state.scroll + shown
        return listOfNotNull(
            TimelineAction.Seek(inside),
            TimelineAction.Scroll((inside - shown / 2).coerceAtLeast(Duration.ZERO)).takeUnless { isSeen },
        )
    }

    private fun targetOf(key: Key): Duration? {
        val step = (style.keyStep.value / state.zoom).toDouble().seconds
        val moved = steps[key]?.let { direction -> state.playhead + step * direction }
        return moved ?: Duration.ZERO.takeIf { key == Key.MoveHome } ?: state.duration.takeIf { key == Key.MoveEnd }
    }

    private fun zoomOf(key: Key): TimelineAction? {
        val factor = style.zoomStep.takeIf { key in closer } ?: (1f / style.zoomStep).takeIf { key in farther }
        return factor?.let { by -> TimelineAction.Zoom(zoom = state.zoom * by, anchor = state.playhead) }
    }
}
