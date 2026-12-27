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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.frame.VideoFrame
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

private val NEAR: Duration = 100.milliseconds
private val ROOM: Duration = 500.milliseconds
private val LONGEST: Duration = 1_000.hours

internal suspend fun VideoDecoder.pictureAt(place: Duration): VideoFrame? {
    seek(place).orThrow()
    return read().orThrow() ?: lastBefore(place)
}

private suspend fun VideoDecoder.lastBefore(place: Duration): VideoFrame? {
    var empty = minOf(a = place, b = LONGEST)
    var filled = Duration.ZERO
    var guess = empty - NEAR
    while (empty - filled > ROOM) {
        seek(guess).orThrow()
        val found = read().orThrow()
        found?.release()
        filled = guess.takeIf { found != null } ?: filled
        empty = guess.takeIf { found == null } ?: empty
        guess = filled + (empty - filled) / 2
    }
    seek(filled).orThrow()
    return last()
}

private suspend fun VideoDecoder.last(): VideoFrame? {
    var last: VideoFrame? = null
    var next = read().orThrow()
    while (next != null) {
        last?.release()
        last = next
        next = read().orThrow()
    }
    return last
}
