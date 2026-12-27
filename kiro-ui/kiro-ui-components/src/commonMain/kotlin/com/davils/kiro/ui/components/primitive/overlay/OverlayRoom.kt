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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints

@Stable
internal class OverlayRoom {
    var height: Int by mutableIntStateOf(Constraints.Infinity)
}

internal val LocalOverlayRoom: ProvidableCompositionLocal<OverlayRoom> = compositionLocalOf { OverlayRoom() }

internal fun Modifier.within(room: OverlayRoom): Modifier = layout { measurable, constraints ->
    val height = minOf(a = constraints.maxHeight, b = room.height)
    val placeable = measurable.measure(
        constraints.copy(minHeight = minOf(a = constraints.minHeight, b = height), maxHeight = height),
    )
    layout(width = placeable.width, height = placeable.height) { placeable.place(x = 0, y = 0) }
}
