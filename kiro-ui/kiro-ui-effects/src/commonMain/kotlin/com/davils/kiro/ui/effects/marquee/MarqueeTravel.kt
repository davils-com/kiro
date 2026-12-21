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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlin.math.ceil

private const val NANOS_PER_SECOND: Double = 1_000_000_000.0

@Stable
internal class MarqueeTravel {
    var extent: Float by mutableFloatStateOf(0f)

    var container: Float by mutableFloatStateOf(0f)

    val copies: Int
        get() = copiesOf(container = container, extent = extent)

    fun shiftOf(nanos: Long, speed: Float, isForward: Boolean): Float {
        if (extent <= 0f) return 0f
        val travelled = (nanos / NANOS_PER_SECOND * speed % extent).toFloat()
        return (-travelled).takeIf { isForward } ?: travelled - extent
    }
}

internal fun copiesOf(container: Float, extent: Float): Int {
    if (extent <= 0f) return 1
    return ceil(container / extent).toInt() + 1
}
