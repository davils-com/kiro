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

package com.davils.kiro.platform.audio.session.internal

import com.davils.kiro.platform.audio.session.SessionState
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal class SessionClock(private val time: TimeSource.WithComparableMarks = TimeSource.Monotonic) {
    @Volatile
    private var latest: SessionPlace = placeOf(SessionState())
    private var told: SessionPlace? = null

    val state: SessionState get() = latest.state

    val position: Duration get() = latest.position

    fun take(state: SessionState): SessionChange {
        latest = placeOf(state)
        val before = told
        val change = SessionChange(
            isContent = before?.run { this.state.copy(position = state.position) } != state,
            isJump = before != null && (before.position - state.position).absoluteValue > DRIFT,
            isDue = before != null && state.isPlaying && before.age >= PAUSE,
        )
        if (change.isAny) told = latest
        return change
    }

    override fun toString(): String = "SessionClock(state=$state)"

    private fun placeOf(state: SessionState): SessionPlace = SessionPlace(state = state, since = time.markNow())

    private companion object {
        val DRIFT: Duration = 1.seconds
        val PAUSE: Duration = 5.seconds
    }
}
