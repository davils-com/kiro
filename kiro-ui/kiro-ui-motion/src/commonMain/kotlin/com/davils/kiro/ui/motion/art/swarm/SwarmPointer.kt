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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.davils.kiro.ui.motion.art.ArtFrame
import kotlin.time.Duration.Companion.nanoseconds

internal class SwarmPointer(private val style: SwarmArtStyle) {
    private var place = Offset.Zero
    private var presence = 0f
    private var last: Long? = null

    fun follow(frame: ArtFrame) {
        val pointer = frame.inputs.pointer
        val goal = pointer?.let { 1f } ?: 0f
        val step = stepOf(frame.time.nanos)
        if (pointer != null) place = pointer
        presence += (goal - presence).coerceIn(minimumValue = -step, maximumValue = step)
        last = frame.time.nanos
    }

    fun DrawScope.pushed(position: Offset): Offset {
        val reach = style.pointerReach.toPx()
        val away = position - place
        val distance = away.getDistance()
        if (presence <= 0f || distance <= 0f || distance >= reach) return position
        val closeness = 1f - distance / reach
        return position + away / distance * (closeness * closeness * presence * style.pointerStrength.toPx())
    }

    private fun stepOf(nanos: Long): Float {
        val previous = last
        if (previous == null || !style.pointerSettle.isPositive()) return 1f
        val passed = (nanos - previous).coerceAtLeast(minimumValue = 0L).nanoseconds
        return (passed / style.pointerSettle).toFloat()
    }
}
