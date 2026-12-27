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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.audio.session.internal.macos

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.internal.SessionChange
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.audio.session.internal.SessionDisplay
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment
import kotlin.time.DurationUnit

@DavilsPlatformBinding
internal class NowPlayingDisplay private constructor(
    private val clock: SessionClock,
    private val onCommand: (MediaCommand) -> Unit,
) : SessionDisplay {
    private var cover: AudioCover? = null

    override suspend fun show(change: SessionChange) {
        ObjectiveC.pooled {
            val state = clock.state
            val now = state.now
            if (now?.cover != cover) {
                val _ = isolated { CoverArt.use(now?.cover) }
            }
            cover = now?.cover
            val center = center()
            val shown = now?.let(::infoOf) ?: MemorySegment.NULL
            ObjectiveC.tell(center, "setNowPlayingInfo:", shown)
            val status = PLAYING.takeIf { state.isPlaying } ?: PAUSED
            ObjectiveC.tell(center, "setPlaybackState:", status.takeIf { now != null } ?: STOPPED)
            RemoteCommands.allow(state)
        }
    }

    override suspend fun close() {
        if (!RemoteCommands.leave(onCommand)) return
        ObjectiveC.pooled {
            releaseAll(
                { ObjectiveC.tell(center(), "setNowPlayingInfo:", MemorySegment.NULL) },
                { ObjectiveC.tell(center(), "setPlaybackState:", STOPPED) },
                { CoverArt.use(null) },
            )
        }
    }

    private fun infoOf(now: NowPlaying): MemorySegment {
        val state = clock.state
        val speed = state.speed.toDouble()
        val info = ObjectiveC.ask(ObjectiveC.type("NSMutableDictionary"), "dictionary")
        val texts = mapOf("Title" to now.title, "Artist" to now.artist, "AlbumTitle" to now.album)
        texts.forEach { [name, text] ->
            text?.let { found -> put(info, "MPMediaItemProperty$name", ObjectiveC.string(found)) }
        }
        val length = now.length?.toDouble(DurationUnit.SECONDS)
        length?.let { seconds -> put(info, "MPMediaItemPropertyPlaybackDuration", numberOf(seconds)) }
        CoverArt.artwork()?.let { artwork -> put(info, "MPMediaItemPropertyArtwork", artwork) }
        val position = clock.position.toDouble(DurationUnit.SECONDS)
        put(info, "MPNowPlayingInfoPropertyElapsedPlaybackTime", numberOf(position))
        put(info, "MPNowPlayingInfoPropertyDefaultPlaybackRate", numberOf(speed))
        put(info, "MPNowPlayingInfoPropertyPlaybackRate", numberOf(speed.takeIf { state.isPlaying } ?: 0.0))
        return info
    }

    private fun put(info: MemorySegment, name: String, value: MemorySegment) {
        ObjectiveC.tell(info, "setObject:forKey:", value, CoreFoundation.constant(MediaPlayer.library, name))
    }

    private fun numberOf(value: Double): MemorySegment =
        ObjectiveC.ask(ObjectiveC.type("NSNumber"), "numberWithDouble:", value)

    companion object {
        private const val PLAYING: Long = 1
        private const val PAUSED: Long = 2
        private const val STOPPED: Long = 3

        private fun center(): MemorySegment =
            ObjectiveC.ask(MediaPlayer.type("MPNowPlayingInfoCenter"), "defaultCenter")

        fun open(clock: SessionClock, onCommand: (MediaCommand) -> Unit): SessionDisplay? {
            if (!NativeLibrary.isPresent) return null
            ObjectiveC.pooled { RemoteCommands.enter(onCommand) }
            return NowPlayingDisplay(clock = clock, onCommand = onCommand)
        }
    }
}
