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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.flow.collectLatest

@Stable
internal class LabelTrail(private val track: PointerTrack) {
    var label: IntSize by mutableStateOf(IntSize.Zero)
    var area: IntSize by mutableStateOf(IntSize.Zero)
    var distance: Float by mutableStateOf(0f)

    private val place = Animatable(initialValue = Offset.Zero, typeConverter = Offset.VectorConverter)
    private val visits: Int get() = track.visits.takeIf { label != IntSize.Zero } ?: 0
    private val target: Offset
        get() = labelPlaceOf(
            pointer = Offset(x = track.x, y = track.y),
            label = label,
            area = area,
            distance = distance,
        )

    val x: Float get() = place.value.x
    val y: Float get() = place.value.y

    suspend fun follow(spec: AnimationSpec<Offset>) {
        var visit = 0
        snapshotFlow { visits to target }.collectLatest { [visits, target] ->
            if (visits != visit) place.snapTo(target)
            visit = visits
            place.animateTo(targetValue = target, animationSpec = spec)
        }
    }
}

internal fun labelPlaceOf(pointer: Offset, label: IntSize, area: IntSize, distance: Float): Offset = Offset(
    x = placeOf(pointer = pointer.x, length = label.width, room = area.width, distance = distance),
    y = placeOf(pointer = pointer.y, length = label.height, room = area.height, distance = distance),
)

private fun placeOf(pointer: Float, length: Int, room: Int, distance: Float): Float {
    val after = pointer + distance
    val before = pointer - length
    if (after + length <= room || length > room) return after
    return before.takeIf { start -> start >= 0f } ?: (room - length).toFloat()
}
