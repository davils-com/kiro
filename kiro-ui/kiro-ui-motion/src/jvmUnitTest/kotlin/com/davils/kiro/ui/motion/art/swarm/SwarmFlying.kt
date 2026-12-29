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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

internal const val FLIGHT_MILLIS: Int = 1_000

private const val NANOS: Long = 1_000_000L

internal suspend fun SwarmState.flyHalfway(to: SwarmFigure) {
    flyFor(figure = to, millis = FLIGHT_MILLIS / 2)
}

internal suspend fun SwarmState.flyFor(figure: SwarmFigure, millis: Int): Unit = coroutineScope {
    val clock = BroadcastFrameClock()
    val flight = launch(context = clock, start = CoroutineStart.UNDISPATCHED) {
        flyTo(figure = figure, animation = tween(durationMillis = FLIGHT_MILLIS, easing = LinearEasing))
    }
    clock.sendFrame(timeNanos = 0L)
    yield()
    clock.sendFrame(timeNanos = millis * NANOS)
    yield()
    flight.cancel()
}
