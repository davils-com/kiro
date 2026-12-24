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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.internal.SessionClock

private const val SLOWEST: Double = 0.25
private const val FASTEST: Double = 4.0

internal class MprisProperties(private val app: SessionApp, private val clock: SessionClock) {
    private val interfaces: Map<String, () -> Map<String, MprisValue>> = mapOf(
        Mpris.ROOT to ::root,
        Mpris.PLAYER to ::player,
    )

    @Volatile
    private var track: Long = 0

    @Volatile
    private var cover: String? = null

    val trackPath: String get() = "${Mpris.TRACK}$track".takeIf { clock.state.now != null } ?: Mpris.NO_TRACK

    fun turnTo(track: Long, cover: String?) {
        this.track = track
        this.cover = cover
    }

    fun of(interfaceName: String): Map<String, MprisValue>? = interfaces[interfaceName]?.invoke()

    private fun root(): Map<String, MprisValue> = mapOf(
        "CanQuit" to MprisValue.truth(false),
        "CanRaise" to MprisValue.truth(false),
        "HasTrackList" to MprisValue.truth(false),
        "Identity" to MprisValue.text(app.name),
        "DesktopEntry" to MprisValue.text(app.id),
        "SupportedUriSchemes" to MprisValue.texts(emptyList()),
        "SupportedMimeTypes" to MprisValue.texts(emptyList()),
    )

    private fun player(): Map<String, MprisValue> {
        val state = clock.state
        val isLoaded = state.now != null
        return mapOf(
            "PlaybackStatus" to MprisValue.text(statusOf(isLoaded = isLoaded, isPlaying = state.isPlaying)),
            "Rate" to MprisValue.number(state.speed.toDouble()),
            "MinimumRate" to MprisValue.number(SLOWEST),
            "MaximumRate" to MprisValue.number(FASTEST),
            "Volume" to MprisValue.number(1.0),
            "Metadata" to MprisValue.table(metadata()),
            Mpris.POSITION to MprisValue.time(clock.position),
            "CanGoNext" to MprisValue.truth(state.hasNext),
            "CanGoPrevious" to MprisValue.truth(state.hasPrevious),
            "CanPlay" to MprisValue.truth(isLoaded),
            "CanPause" to MprisValue.truth(isLoaded),
            "CanSeek" to MprisValue.truth(state.now?.length != null),
            "CanControl" to MprisValue.truth(true),
        )
    }

    private fun statusOf(isLoaded: Boolean, isPlaying: Boolean): String {
        if (!isLoaded) return "Stopped"
        return "Playing".takeIf { isPlaying } ?: "Paused"
    }

    private fun metadata(): Map<String, MprisValue> {
        val track = mapOf("mpris:trackid" to MprisValue.path(trackPath))
        val now = clock.state.now
        return track + now?.let(::described).orEmpty()
    }

    private fun described(now: NowPlaying): Map<String, MprisValue> = buildMap {
        this["xesam:title"] = MprisValue.text(now.title)
        now.artist?.let { artist -> this["xesam:artist"] = MprisValue.texts(listOf(artist)) }
        now.album?.let { album -> this["xesam:album"] = MprisValue.text(album) }
        now.length?.let { length -> this["mpris:length"] = MprisValue.time(length) }
        cover?.let { address -> this["mpris:artUrl"] = MprisValue.text(address) }
    }
}
