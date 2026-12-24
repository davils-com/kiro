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

package com.davils.kiro.platform.audio.output.internal

import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class FrameClock(
    private val sampleRate: Int,
    private val largest: Int,
    private val time: TimeSource = TimeSource.Monotonic,
) {
    private val moment = AtomicReference(Moment(done = 0L, part = 0L, since = time.markNow()))

    val played: Long get() = moment.get().let { now -> now.done + partOf(now) }

    fun complete(frames: Int) {
        val _ = moment.updateAndGet { now -> now.next(done = now.done + frames, part = 0L) }
    }

    fun pause() {
        val _ = moment.updateAndGet { now -> Moment(done = now.done, part = partOf(now), since = null) }
    }

    fun resume() {
        val _ = moment.updateAndGet { now -> resumed(now) }
    }

    fun reset() {
        val _ = moment.updateAndGet { now -> now.next(done = 0L, part = 0L) }
    }

    private fun resumed(moment: Moment): Moment =
        moment.takeIf { it.since != null } ?: Moment(done = moment.done, part = moment.part, since = time.markNow())

    private fun Moment.next(done: Long, part: Long): Moment =
        Moment(done = done, part = part, since = since?.let { time.markNow() })

    private fun partOf(moment: Moment): Long {
        val passed = moment.since?.elapsedNow() ?: Duration.ZERO
        val seconds = passed.toDouble(DurationUnit.SECONDS)
        return (moment.part + (seconds * sampleRate).toLong()).coerceAtMost(largest.toLong())
    }

    private class Moment(val done: Long, val part: Long, val since: TimeMark?)
}
