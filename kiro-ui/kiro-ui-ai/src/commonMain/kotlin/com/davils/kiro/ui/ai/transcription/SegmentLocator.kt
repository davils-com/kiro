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

package com.davils.kiro.ui.ai.transcription

import kotlin.time.Duration

internal class SegmentLocator(private val segments: List<TranscriptSegment>) {
    private val reach: List<Duration> = segments.runningFold(Duration.ZERO) { reach, segment ->
        maxOf(a = reach, b = segment.end)
    }

    fun indexAt(time: Duration): Int {
        var low = 0
        var high = segments.lastIndex
        var found = -1
        while (low <= high) {
            val middle = (low + high) / 2
            val segment = segments[middle]
            val isAfter = segment.start <= time
            if (isAfter) found = middle
            if (isAfter) low = middle + 1
            if (!isAfter) high = middle - 1
        }
        while (found >= 0 && time >= segments[found].end) found = (found - 1).takeIf { time < reach[found] } ?: -1
        return found
    }
}
