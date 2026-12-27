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

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.MediaControls
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

internal class DisplayControls(
    private val dispatcher: CoroutineDispatcher,
    private val time: TimeSource.WithComparableMarks = TimeSource.Monotonic,
    private val opener: DisplayOpener,
) : MediaControls {
    override suspend fun present(
        app: SessionApp,
        states: Flow<SessionState>,
        onCommand: (MediaCommand) -> Unit,
    ): Boolean = withContext(dispatcher) {
        val clock = SessionClock(time)
        val guarded = { command: MediaCommand ->
            val _ = isolated { onCommand(command) }
        }
        val opened = attempted { opener.open(app = app, clock = clock, onCommand = guarded) }
        val display = opened.getOrNull()
        display?.let { shown -> follow(display = shown, clock = clock, states = states) }
        display != null
    }

    private suspend fun follow(display: SessionDisplay, clock: SessionClock, states: Flow<SessionState>) {
        try {
            coroutineScope {
                val showing = launch { show(display = display, clock = clock, states = states) }
                val watching = launch {
                    display.awaitLoss()
                    showing.cancel()
                }
                showing.join()
                watching.cancel()
            }
        } finally {
            withContext(NonCancellable) {
                val _ = attempted { display.close() }
            }
        }
    }

    private suspend fun show(display: SessionDisplay, clock: SessionClock, states: Flow<SessionState>) {
        states.conflate().collect { state ->
            val change = clock.take(state.copy(now = state.now?.let(::plain)))
            if (change.isAny) {
                val _ = attempted { display.show(change) }
            }
        }
    }

    private fun plain(now: NowPlaying): NowPlaying = now.copy(
        title = plain(now.title),
        artist = now.artist?.let(::plain),
        album = now.album?.let(::plain),
        cover = now.cover?.takeIf { cover -> cover.bytes.size in 1..COVER },
    )

    private fun plain(text: String): String {
        val printable = text.take(TEXT).filterNot(Char::isISOControl)
        return printable.dropLastWhile(Char::isHighSurrogate)
    }

    private companion object {
        const val TEXT: Int = 500
        const val COVER: Int = 8 * 1024 * 1024
    }
}
