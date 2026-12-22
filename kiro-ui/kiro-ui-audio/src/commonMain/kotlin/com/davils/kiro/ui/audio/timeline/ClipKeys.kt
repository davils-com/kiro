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
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.audio.signal.Decibels
import kotlin.time.Duration

private val sideways: Map<Key, Int> = mapOf(Key.DirectionLeft to -1, Key.DirectionRight to 1)
private val upright: Map<Key, Int> = mapOf(Key.DirectionDown to -1, Key.DirectionUp to 1)
private val choosing: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Spacebar)

internal class ClipKeys(private val clip: Clip, private val step: Duration, private val gain: Decibels) {
    fun actionOf(event: KeyEvent): TimelineAction? {
        val isOther = event.type != KeyEventType.KeyDown || event.isCtrlPressed || event.isMetaPressed
        if (isOther) return null
        val edge = edgeOf(event)
        val along = sideways[event.key]?.let { direction -> alongOf(edge = edge, by = step * direction) }
        val change = along ?: upright[event.key]?.let { direction -> upOf(edge = edge, direction = direction) }
        return TimelineAction.Select(clip.id).takeIf { event.key in choosing } ?: change?.takeUnless { clip.isLocked }
    }

    private fun edgeOf(event: KeyEvent): ClipEdge? =
        ClipEdge.End.takeIf { event.isShiftPressed } ?: ClipEdge.Start.takeIf { event.isAltPressed }

    private fun alongOf(edge: ClipEdge?, by: Duration): TimelineAction = when (edge) {
        null -> TimelineAction.Move(clip = clip.id, start = clip.start + by)
        ClipEdge.Start -> TimelineAction.Trim(clip = clip.id, edge = edge, at = clip.start + by)
        ClipEdge.End -> TimelineAction.Trim(clip = clip.id, edge = edge, at = clip.end + by)
    }

    private fun upOf(edge: ClipEdge?, direction: Int): TimelineAction = when (edge) {
        null -> TimelineAction.Gain(clip = clip.id, gain = Decibels(clip.gain.value + gain.value * direction))
        ClipEdge.Start -> TimelineAction.Fade(clip = clip.id, edge = edge, length = clip.fadeIn + step * direction)
        ClipEdge.End -> TimelineAction.Fade(clip = clip.id, edge = edge, length = clip.fadeOut + step * direction)
    }
}
