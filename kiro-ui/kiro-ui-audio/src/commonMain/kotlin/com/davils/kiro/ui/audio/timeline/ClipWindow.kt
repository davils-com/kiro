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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.constrainWidth
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private const val WIDEST: Float = 100_000f

@Stable
internal class ClipWindow {
    var shift: Float by mutableFloatStateOf(0f)
        private set

    var shown: Int = 0
        private set

    fun pointOf(position: Offset): Offset = position.copy(x = position.x + shift)

    fun modifier(width: Density.() -> Float, start: Density.() -> Float): Modifier =
        Modifier.layout { measurable, constraints ->
            val whole = width()
            val left = start()
            val room = constraints.maxWidth.takeIf { constraints.hasBoundedWidth }?.toFloat() ?: WIDEST
            val from = floor((-left).coerceIn(minimumValue = 0f, maximumValue = whole))
            val to = (room - left).coerceIn(minimumValue = from, maximumValue = maxOf(a = whole, b = from))
            val part = ceil(to - from).coerceAtMost(WIDEST)
            val columns = constraints.constrainWidth(part.toInt())
            shift = from
            shown = part.toInt()
            val placeable = measurable.measure(constraints.copy(minWidth = columns, maxWidth = columns))
            layout(width = columns, height = placeable.height) { placeable.place(x = xOf(left + from, room), y = 0) }
        }

    private fun xOf(left: Float, room: Float): Int = left.coerceIn(minimumValue = -1f, maximumValue = room).roundToInt()
}
