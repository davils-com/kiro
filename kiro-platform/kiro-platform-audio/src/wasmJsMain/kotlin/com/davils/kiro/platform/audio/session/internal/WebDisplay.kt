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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.platform.audio.session.internal

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.tag.AudioCover
import kotlin.io.encoding.Base64
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

internal class WebDisplay private constructor(private val clock: SessionClock) : SessionDisplay {
    override suspend fun show(change: SessionChange) {
        val state = clock.state
        val now = state.now
        if (change.isContent) describe(now)
        val status = "playing".takeIf { state.isPlaying } ?: "paused"
        showStatus(status.takeIf { now != null } ?: "none")
        showPlace(
            length = now?.length?.toDouble(DurationUnit.SECONDS) ?: 0.0,
            position = clock.position.toDouble(DurationUnit.SECONDS),
            speed = state.speed.toDouble(),
        )
    }

    override suspend fun close() {
        describe(null)
        showStatus("none")
        forget()
    }

    private fun describe(now: NowPlaying?) {
        showSound(
            isShown = now != null,
            title = now?.title.orEmpty(),
            artist = now?.artist.orEmpty(),
            album = now?.album.orEmpty(),
            cover = now?.cover?.let(::addressOf).orEmpty(),
        )
    }

    private fun addressOf(cover: AudioCover): String? {
        val isPicture = cover.type.startsWith("image/") && cover.type.none { character -> character in ",;" }
        return "data:${cover.type};base64,${Base64.encode(cover.bytes.toByteArray())}".takeIf { isPicture }
    }

    companion object {
        private val commands: Map<String, MediaCommand> = mapOf(
            "play" to MediaCommand.Play,
            "pause" to MediaCommand.Pause,
            "stop" to MediaCommand.Stop,
            "nexttrack" to MediaCommand.Next,
            "previoustrack" to MediaCommand.Previous,
        )

        fun open(clock: SessionClock, onCommand: (MediaCommand) -> Unit): SessionDisplay? {
            val isOpen = listen { action, place ->
                val position = place.seconds.coerceAtLeast(Duration.ZERO)
                onCommand(commands[action] ?: MediaCommand.Seek(position))
            }
            return WebDisplay(clock).takeIf { isOpen }
        }
    }
}

@JsFun(
    """(listener) => {
        const session = globalThis.navigator && globalThis.navigator.mediaSession;
        if (!session || !globalThis.MediaMetadata) return false;
        for (const action of ["play", "pause", "stop", "nexttrack", "previoustrack", "seekto"]) {
            try {
                session.setActionHandler(action, (details) => listener(action, Number(details.seekTime) || 0));
            } catch (refused) { }
        }
        return true;
    }""",
)
private external fun listen(listener: (String, Double) -> Unit): Boolean

@JsFun(
    """() => {
        const session = globalThis.navigator.mediaSession;
        for (const action of ["play", "pause", "stop", "nexttrack", "previoustrack", "seekto"]) {
            try {
                session.setActionHandler(action, null);
            } catch (refused) { }
        }
    }""",
)
private external fun forget()

@JsFun(
    """(isShown, title, artist, album, cover) => {
        const artwork = cover ? [{ src: cover }] : [];
        const metadata = isShown ? new MediaMetadata({ title, artist, album, artwork }) : null;
        globalThis.navigator.mediaSession.metadata = metadata;
    }""",
)
private external fun showSound(isShown: Boolean, title: String, artist: String, album: String, cover: String)

@JsFun("""(status) => { globalThis.navigator.mediaSession.playbackState = status; }""")
private external fun showStatus(status: String)

@JsFun(
    """(length, position, speed) => {
        const session = globalThis.navigator.mediaSession;
        if (!session.setPositionState) return;
        if (!(length > 0)) return session.setPositionState();
        session.setPositionState({ duration: length, position: Math.min(position, length), playbackRate: speed });
    }""",
)
private external fun showPlace(length: Double, position: Double, speed: Double)
