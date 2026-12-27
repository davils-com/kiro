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

package com.davils.kiro.ui.audio.playback

import androidx.compose.runtime.snapshots.Snapshot
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.Track
import com.davils.kiro.ui.audio.TrackId
import com.davils.kiro.ui.audio.fixture.FIRST
import com.davils.kiro.ui.audio.fixture.SECOND
import com.davils.kiro.ui.audio.fixture.SilentOutput
import com.davils.kiro.ui.audio.fixture.THIRD
import com.davils.kiro.ui.audio.fixture.ToneDecoder
import com.davils.kiro.ui.audio.fixture.tracks
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AudioPlaybackTest : FunSpec({
    test("the state shows where the player really is") {
        playing { playback ->
            playback.does(AudioAction.Play)
            playback.state.isPlaying shouldBe true
            playback.player.state.value.status shouldBe PlayerStatus.Playing
            playback.state.position.near(PASS)
            playback.does(AudioAction.Pause)
            val place = playback.state.position
            pass()
            playback.state.isPlaying shouldBe false
            playback.state.position shouldBe place
        }
    }

    test("another track and another place are heard") {
        playing { playback ->
            playback.does(AudioAction.Next)
            playback.heard shouldBe SECOND
            playback.state.current shouldBe TrackId(SECOND)
            playback.does(AudioAction.Select(TrackId(THIRD)))
            playback.heard shouldBe THIRD
            playback.does(AudioAction.Seek(5.seconds))
            playback.state.position.near(5.seconds + PASS)
            playback.does(AudioAction.Previous)
            playback.heard shouldBe THIRD
            playback.state.position.near(PASS)
        }
    }

    test("the loudness is that of the state") {
        playing { playback ->
            val level = 0.25f
            playback.does(AudioAction.Volume(level))
            playback.player.settings.value.volume shouldBe level
            playback.does(AudioAction.Mute)
            playback.player.settings.value.isMuted shouldBe true
        }
    }

    test("a shuffled queue goes on with the track that plays") {
        playing { playback ->
            playback.does(AudioAction.Play)
            playback.does(AudioAction.Shuffle)
            playback.heard shouldBe FIRST
            playback.state.position.near(PASS * 2)
            playback.does(AudioAction.Next)
            playback.heard shouldBe THIRD
        }
    }

    test("the player goes on by itself, and the state follows to the end") {
        playing(sources = { ToneDecoder.source(1) }) { playback ->
            playback.does(AudioAction.Play)
            pass()
            playback.state.current shouldBe TrackId(SECOND)
            repeat(tracks.size + 1) { pass() }
            playback.state.current shouldBe TrackId(THIRD)
            playback.state.isPlaying shouldBe false
            playback.state.position shouldBe tracks.last().duration
        }
    }

    test("a queue is repeated as the state asks for") {
        playing(sources = { ToneDecoder.source(1) }) { playback ->
            playback.does(AudioAction.Select(TrackId(THIRD)))
            playback.does(AudioAction.Repeat)
            pass()
            playback.state.isPlaying shouldBe true
            playback.does(AudioAction.Repeat)
            val place = playback.state.current
            repeat(tracks.size) { pass() }
            playback.state.current shouldBe place
            playback.state.isPlaying shouldBe true
        }
    }

    test("another queue replaces the sound") {
        playing { playback ->
            playback.does(AudioAction.Play)
            playback.state.load(tracks.drop(1))
            pass()
            playback.heard shouldBe SECOND
            playback.state.isPlaying shouldBe true
        }
    }

    context("a loaded queue starts at the track it names, whatever is asked for with it") {
        withTests(nameFn = { [action, isPlaying] -> "$action, playing: $isPlaying" }, loadings) { [action, isPlaying] ->
            playing { playback ->
                playback.does(AudioAction.Play.takeIf { isPlaying } ?: AudioAction.Pause)
                playback.state.load(queue = tracks.reversed(), current = TrackId(SECOND))
                playback.does(action)
                playback.heard shouldBe SECOND
                playback.state.current shouldBe TrackId(SECOND)
                playback.state.isPlaying shouldBe (action != AudioAction.Pause)
                playback.player.state.value.status shouldBe playback.wanted
            }
        }
    }

    context("the same queue goes on at another track") {
        withTests(AudioAction.Play, AudioAction.Pause) { action ->
            playing { playback ->
                playback.does(action)
                playback.state.load(queue = tracks, current = TrackId(THIRD))
                pass()
                playback.heard shouldBe THIRD
                playback.state.current shouldBe TrackId(THIRD)
                playback.player.state.value.status shouldBe playback.wanted
            }
        }
    }

    test("what the player says about the old queue does not touch a new one") {
        playing { playback ->
            playback.does(AudioAction.Play)
            playback.state.load(queue = tracks.reversed(), current = TrackId(SECOND))
            delay(PASS)
            playback.state.current shouldBe TrackId(SECOND)
            pass()
            playback.heard shouldBe SECOND
        }
    }

    test("a track that cannot be read stops the player with its reason") {
        val sources = { track: Track -> ToneDecoder.broken.takeIf { track.title == FIRST } ?: ToneDecoder.source(1) }
        playing(sources) { playback ->
            playback.does(AudioAction.Play)
            playback.failure?.reason shouldBe AudioFailureReason.UnknownFormat
            playback.state.isPlaying shouldBe false
            playback.does(AudioAction.Next)
            playback.failure.shouldBeNull()
            playback.state.isPlaying shouldBe true
        }
    }
}) {
    private companion object {
        const val LONG: Int = 60
        const val REACH: Long = 60L
        val PASS: Duration = 600.milliseconds

        val AudioPlayback.heard: String?
            get() {
                val now = player.state.value
                return now.item?.id
            }

        val AudioPlayback.wanted: PlayerStatus
            get() = PlayerStatus.Playing.takeIf { state.isPlaying } ?: PlayerStatus.Paused

        val loadings: List<Pair<AudioAction, Boolean>> =
            listOf(AudioAction.Play, AudioAction.Pause, AudioAction.Select(TrackId(SECOND))).flatMap { action ->
                listOf(action to true, action to false)
            }

        suspend fun pass() {
            Snapshot.sendApplyNotifications()
            delay(PASS)
        }

        suspend fun AudioPlayback.does(action: AudioAction) {
            onAction(action)
            pass()
        }

        fun Duration.near(other: Duration) {
            val middle = other.inWholeMilliseconds
            inWholeMilliseconds shouldBeInRange middle - REACH..middle + REACH
        }

        fun playing(
            sources: (Track) -> MediaSource = { ToneDecoder.source(LONG) },
            block: suspend (AudioPlayback) -> Unit,
        ) = runTest {
            val output = SilentOutput(testTimeSource)
            val context = StandardTestDispatcher(testScheduler)
            AudioPlayer(output = output, decoders = ToneDecoder.decoders(), context = context).use { player ->
                val state = AudioPlayerState(queue = tracks, shuffle = List<TrackId>::reversed)
                val playback = AudioPlayback(state = state, player = player, source = sources)
                val following = launch { playback.follow() }
                delay(1.milliseconds)
                block(playback)
                following.cancel()
            }
        }
    }
}
