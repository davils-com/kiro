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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.audio.session.internal.SessionDisplay
import com.davils.kiro.platform.audio.tag.AudioCover
import kotlinx.io.bytestring.ByteString
import kotlin.io.encoding.Base64
import kotlin.time.Duration.Companion.seconds

internal object SystemSession {
    private const val DOT: String =
        "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="

    private val song: NowPlaying = NowPlaying(
        title = "Rain",
        artist = "Ada",
        album = "Weather",
        length = 60.seconds,
        cover = AudioCover(type = "image/png", bytes = ByteString(Base64.decode(DOT))),
    )

    val app: SessionApp = SessionApp(id = "kiro", name = "Kiro")

    val states: List<SessionState> = listOf(
        SessionState(now = song, isPlaying = true, position = 10.seconds),
        SessionState(now = song.copy(cover = null), position = 30.seconds, hasNext = true),
        SessionState(now = song.copy(length = null), isPlaying = true, speed = 2f, hasPrevious = true),
        SessionState(),
    )

    suspend fun play(display: SessionDisplay, clock: SessionClock, look: (SessionState) -> Unit = {}) {
        states.forEach { state ->
            display.show(clock.take(state))
            look(state)
        }
        display.close()
    }
}
