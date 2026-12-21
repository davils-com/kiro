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

package com.davils.kiro.ui.ai.persona

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DISC: Float = 0.56f
private const val BREATH: Float = 0.03f
private const val BEAT: Float = 0.1f
private const val SHRINK: Float = 0.2f
private const val RING: Float = 0.74f
private const val RING_REACH: Float = 0.12f
private const val HALF: Float = 0.5f
private const val TURN: Float = (2 * PI).toFloat()

internal class PersonaFrame(
    private val radius: Float,
    private val ringWidth: Float,
    private val dotRadius: Float,
    private val dotCount: Int,
    private val breathSeconds: Float,
    private val pulseSeconds: Float,
    private val orbitSeconds: Float,
) {
    fun discRadius(seconds: Float, mix: PersonaMix): Float {
        val awake = 1f - mix.asleep
        val breath = sin(TURN * seconds / breathSeconds) * BREATH * awake
        val beat = wave(seconds = seconds, period = pulseSeconds) * BEAT * mix.speaking
        return radius * (DISC * (1f - SHRINK * mix.asleep) + breath + beat)
    }

    fun ringRadius(seconds: Float, mix: PersonaMix): Float {
        val reach = wave(seconds = seconds, period = pulseSeconds) * RING_REACH * mix.listening
        val outer = radius - ringWidth / 2f
        return (radius * (RING + reach)).coerceAtMost(outer)
    }

    fun ringWidth(mix: PersonaMix): Float = ringWidth * (1f - mix.asleep)

    fun dotRadius(mix: PersonaMix): Float = dotRadius * mix.thinking

    fun dot(index: Int, seconds: Float, center: Offset): Offset {
        val count = dotCount.coerceAtLeast(minimumValue = 1)
        val angle = TURN * (seconds / orbitSeconds + index.toFloat() / count)
        val orbit = radius - dotRadius
        return Offset(x = center.x + orbit * cos(angle), y = center.y + orbit * sin(angle))
    }

    private fun wave(seconds: Float, period: Float): Float = HALF + HALF * sin(TURN * seconds / period)
}
