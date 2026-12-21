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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.animation.core.Easing

internal class CursorScript(
    private val stops: List<CursorStop>,
    private val travel: Long,
    private val dwell: Long,
    private val click: Long,
    private val easing: Easing,
) {
    private val leg: Long = (travel + dwell).coerceAtLeast(minimumValue = 1L)

    var x: Float = stops.firstOrNull()?.x ?: 0f
        private set

    var y: Float = stops.firstOrNull()?.y ?: 0f
        private set

    var ring: Float = 0f
        private set

    fun indexAt(nanos: Long): Int {
        if (stops.isEmpty()) return 0
        val time = nanos.mod(leg * stops.size)
        val index = (time / leg).toInt()
        val isResting = time % leg < dwell
        return index.takeIf { isResting } ?: (index + 1).mod(stops.size)
    }

    fun update(nanos: Long) {
        if (stops.isEmpty()) return
        val time = nanos.mod(leg * stops.size)
        val index = (time / leg).toInt()
        val local = time % leg
        val from = stops[index]
        if (local < dwell) {
            rest(at = from, local = local)
            return
        }
        val to = stops[(index + 1) % stops.size]
        val fraction = easing.transform((local - dwell).toFloat() / travel.coerceAtLeast(minimumValue = 1L))
        x = from.x + (to.x - from.x) * fraction
        y = from.y + (to.y - from.y) * fraction
        ring = 0f
    }

    private fun rest(at: CursorStop, local: Long) {
        x = at.x
        y = at.y
        val isClicking = at.isClick && click > 0L && local < click
        ring = (local.toFloat() / click).takeIf { isClicking } ?: 0f
    }
}
