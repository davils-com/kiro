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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.TrackId
import com.davils.kiro.ui.audio.fixture.FakeControls
import com.davils.kiro.ui.audio.fixture.SECOND
import com.davils.kiro.ui.audio.fixture.Stage
import com.davils.kiro.ui.audio.fixture.THIRD
import com.davils.kiro.ui.audio.fixture.rememberTonePlayback
import com.davils.kiro.ui.audio.fixture.tracks
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val WITHIN: Long = 10_000

private val App: SessionApp = SessionApp(id = "kiro", name = "Kiro")

private val Cover: AudioCover = AudioCover(type = "image/png", bytes = ByteString(1))

private fun ComposeUiTest.awaits(stage: Stage, condition: (SessionState) -> Boolean) {
    waitUntil(timeoutMillis = WITHIN) { stage.shown?.let(condition) == true }
}

private fun presented(test: ComposeUiTest.(Stage) -> Unit) {
    runComposeUiTest {
        val controls = FakeControls()
        val stages = mutableListOf<Stage>()
        var isShown by mutableStateOf(true)
        setContent {
            val playback = rememberTonePlayback()
            if (stages.isEmpty()) stages += Stage(playback = playback, controls = controls)
            if (isShown) AudioSessionEffect(playback = playback, app = App, controls = controls) { Cover }
        }
        val stage = stages.single()
        awaits(stage) { true }
        test(stage)
        isShown = false
        waitUntil(timeoutMillis = WITHIN) { controls.listener.value == null }
    }
}

class AudioSessionTest : FunSpec({
    test("the media controls show the track of the state") {
        presented { stage ->
            val track = tracks.first()
            val expected = NowPlaying(
                title = track.title,
                artist = track.artist,
                album = track.album,
                length = track.duration,
                cover = Cover,
            )
            stage.shown?.now shouldBe expected
            stage.shown?.hasNext shouldBe true
        }
    }

    test("the media keys steer the player and the state") {
        presented { stage ->
            stage.controls.press(MediaCommand.Play)
            awaits(stage) { state -> state.isPlaying }
            stage.controls.press(MediaCommand.Toggle)
            awaits(stage) { state -> !state.isPlaying }
            stage.controls.press(MediaCommand.Toggle)
            awaits(stage) { state -> state.isPlaying }
            stage.controls.press(MediaCommand.Pause)
            stage.controls.press(MediaCommand.Next)
            waitUntil(timeoutMillis = WITHIN) { stage.playback.state.current == TrackId(SECOND) }
            stage.controls.press(MediaCommand.Seek(5.seconds))
            awaits(stage) { state -> state.position >= 5.seconds }
            stage.controls.press(MediaCommand.Previous)
            stage.controls.press(MediaCommand.Stop)
            awaits(stage) { state -> !state.isPlaying && state.position == Duration.ZERO }
        }
    }

    test("the last track has no next, unless the queue repeats") {
        presented { stage ->
            runOnIdle { stage.playback.onAction(AudioAction.Select(TrackId(THIRD))) }
            awaits(stage) { state -> !state.hasNext }
            runOnIdle { stage.playback.onAction(AudioAction.Repeat) }
            awaits(stage) { state -> state.hasNext }
        }
    }

    test("a player without tracks shows nothing") {
        presented { stage ->
            runOnIdle { stage.playback.state.load(emptyList()) }
            awaits(stage) { state -> state.now == null && !state.hasPrevious }
        }
    }
})
