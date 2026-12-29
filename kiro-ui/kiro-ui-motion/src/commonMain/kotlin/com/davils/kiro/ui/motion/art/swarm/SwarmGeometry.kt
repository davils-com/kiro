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

import com.davils.kiro.ui.motion.time.ArtTime
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration

internal const val TAU: Float = (PI * 2).toFloat()

private const val FULL_TURN: Float = 360f
private const val HALF_TURN: Float = 180f

internal fun shareOf(time: ArtTime, period: Duration): Float {
    val share = time.phase(period).mod(1.0)
    return share.toFloat()
}

internal fun degreesOf(time: ArtTime, period: Duration): Float = shareOf(time = time, period = period) * FULL_TURN

internal fun waveOf(time: ArtTime, period: Duration): Float = sin(shareOf(time = time, period = period) * TAU)

internal fun shortestTurn(from: Float, to: Float): Float {
    val turn = (to - from).mod(FULL_TURN)
    if (turn > HALF_TURN) return turn - FULL_TURN
    return turn
}

internal fun Float.toRadians(): Float = this / FULL_TURN * TAU
