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

package com.davils.kiro.ui.media.playback

import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.play.VideoPlayer
import com.davils.kiro.ui.media.fixture.ColorFilm
import com.davils.kiro.ui.media.fixture.Films
import com.davils.kiro.ui.media.videoplayer.VideoAction
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val FASTEST: Float = 4f

private val VideoPlayer.shownTime: Duration?
    get() {
        val shown = frame.value
        return shown?.time
    }

private suspend fun until(condition: () -> Boolean) {
    withTimeout(10.seconds) { while (!condition()) delay(2.milliseconds) }
}

private suspend fun playing(film: ColorFilm, block: suspend (VideoPlayback) -> Unit) {
    Films.player(film).use { player ->
        val playback = VideoPlayback(state = VideoPlayerState(duration = Duration.ZERO), player = player)
        coroutineScope {
            val following = launch { playback.follow() }
            playback.load(Films.source)
            block(playback)
            following.cancel()
        }
    }
}

class VideoPlaybackTest : FunSpec({
    val length = 60.seconds

    test("the state shows the length of the video and where the player really is") {
        playing(ColorFilm(length)) { playback ->
            val state = playback.state
            until { state.duration == length }
            state.isPlaying shouldBe false
            playback.onAction(VideoAction.Play)
            until { state.position > 100.milliseconds }
            state.isPlaying shouldBe true
            playback.isWaiting shouldBe false
            playback.player.state.value.status shouldBe PlayerStatus.Playing
            state.buffered shouldBeGreaterThan Duration.ZERO
            playback.onAction(VideoAction.Pause)
            until { playback.player.state.value.status == PlayerStatus.Paused }
            state.isPlaying shouldBe false
        }
    }

    test("another place is shown, the last one of many") {
        playing(ColorFilm(length)) { playback ->
            until { playback.state.duration == length }
            val last = 39
            for (second in 0..last) playback.onAction(VideoAction.Seek(second.seconds))
            playback.state.position shouldBe last.seconds
            playback.player.settle()
            until { playback.player.shownTime == last.seconds }
            playback.state.position shouldBe last.seconds
        }
    }

    test("the loudness and the speed are those of the state, as far as a player goes") {
        playing(ColorFilm(length)) { playback ->
            val level = 0.25f
            playback.onAction(VideoAction.Volume(level))
            playback.onAction(VideoAction.Mute)
            playback.onAction(VideoAction.Speed(FASTEST * 2))
            playback.onAction(VideoAction.Captions)
            val settings = playback.player.settings.value
            settings.volume shouldBe level
            settings.isMuted shouldBe true
            settings.speed shouldBe FASTEST
            playback.state.areCaptionsShown shouldBe true
        }
    }

    test("a video that ended stands at its end and starts over") {
        playing(ColorFilm(100.milliseconds)) { playback ->
            val state = playback.state
            until { state.duration == 100.milliseconds }
            playback.onAction(VideoAction.Play)
            until { playback.player.state.value.status == PlayerStatus.Ended && !state.isPlaying }
            state.position shouldBe state.duration
            playback.onAction(VideoAction.Play)
            state.position shouldBe Duration.ZERO
            state.isPlaying shouldBe true
        }
    }

    test("a video that cannot be read stops the player with its reason, until there is another one") {
        playing(ColorFilm(length = length, isBroken = true)) { playback ->
            until { playback.failure != null }
            playback.failure?.reason shouldBe VideoFailureReason.Unsupported
            playback.state.isPlaying shouldBe false
            playback.load(null)
            until { playback.failure == null }
            playback.failure.shouldBeNull()
            playback.state.duration shouldBe Duration.ZERO
        }
    }
})
