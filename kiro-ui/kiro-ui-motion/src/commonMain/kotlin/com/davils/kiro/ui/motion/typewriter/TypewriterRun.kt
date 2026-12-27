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

package com.davils.kiro.ui.motion.typewriter

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.MutableLongState

private const val NANOS_PER_MILLI: Double = 1_000_000.0

internal class TypewriterRun(
    private val timeline: Lazy<TypewriterTimeline>,
    isRepeating: Boolean,
    private val elapsed: MutableLongState,
    private val onFinished: () -> Unit,
) {
    private var isReported: Boolean = isRepeating

    fun report() {
        if (isReported) return
        isReported = true
        onFinished()
    }

    suspend fun play(speed: Float, isEndless: Boolean) {
        val timeline = timeline.value
        var last = -1L
        var played = elapsed.longValue * NANOS_PER_MILLI
        while (isEndless || !timeline.isFinished(elapsed.longValue)) {
            withInfiniteAnimationFrameNanos { nanos ->
                if (last >= 0L) played += (nanos - last) * speed.toDouble()
                last = nanos
                elapsed.longValue = (played / NANOS_PER_MILLI).toLong()
            }
            if (timeline.isFinished(elapsed.longValue)) report()
        }
        report()
    }
}
