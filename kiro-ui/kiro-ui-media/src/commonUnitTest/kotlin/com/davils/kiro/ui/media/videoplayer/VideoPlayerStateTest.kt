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

package com.davils.kiro.ui.media.videoplayer

import com.davils.kiro.ui.core.typography.clockOf
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val HALF: Float = 0.5f
private const val LOUD: Float = 2f
private const val FAST: Float = 1.5f

class VideoPlayerStateTest : FunSpec({
    test("starts paused at the start with the sound on and the normal speed") {
        val state = VideoPlayerState(duration = 2.minutes)

        "${state.position} ${state.isPlaying} ${state.volume} ${state.isMuted} ${state.rate}" shouldBe
            "0s false 1.0 false 1.0"
        "${state.areCaptionsShown} ${state.isFullscreen} ${state.progress}" shouldBe "false false 0.0"
        state.rates shouldBe DEFAULT_RATES
    }

    test("plays, pauses and toggles the sound, the captions and the full screen") {
        val state = VideoPlayerState(duration = 2.minutes)
        state.apply(VideoAction.Play)
        state.isPlaying shouldBe true
        state.apply(VideoAction.Pause)
        state.isPlaying shouldBe false
        listOf(VideoAction.Mute, VideoAction.Captions, VideoAction.Fullscreen).forEach(state::apply)

        "${state.isMuted} ${state.areCaptionsShown} ${state.isFullscreen}" shouldBe "true true true"
    }

    test("takes over where a playback engine is, within its video") {
        val state = VideoPlayerState(duration = Duration.ZERO)
        state.follow(duration = 2.minutes, position = 3.minutes, buffered = 1.minutes, isPlaying = true)

        "${state.duration} ${state.position} ${state.buffered} ${state.isPlaying}" shouldBe "2m 2m 1m true"
        state.follow(duration = (-1).seconds, position = 1.seconds, buffered = 1.seconds, isPlaying = false)
        "${state.duration} ${state.position} ${state.isPlaying}" shouldBe "0s 0s false"
    }

    test("keeps a seek, the volume and the speed within their bounds") {
        val state = VideoPlayerState(duration = 2.minutes)
        state.apply(VideoAction.Mute)
        state.apply(VideoAction.Seek(3.minutes))
        state.position shouldBe 2.minutes
        state.apply(VideoAction.Seek((-1).seconds))
        state.position shouldBe Duration.ZERO
        state.apply(VideoAction.Volume(LOUD))
        "${state.volume} ${state.isMuted}" shouldBe "1.0 false"
        state.apply(VideoAction.Volume(-HALF))
        state.volume shouldBe 0f
        state.apply(VideoAction.Speed(FAST))
        state.apply(VideoAction.Speed(0f))

        state.rate shouldBe FAST
    }

    test("moves on while playing, stops at the end and starts over from there") {
        val state = VideoPlayerState(duration = 1.minutes)
        state.advance(by = 10.seconds)
        state.position shouldBe Duration.ZERO
        state.apply(VideoAction.Play)
        state.advance(by = 30.seconds)
        state.progress shouldBe HALF
        state.advance(by = 1.minutes)
        "${state.position} ${state.isPlaying}" shouldBe "1m false"
        state.apply(VideoAction.Play)

        "${state.position} ${state.isPlaying}" shouldBe "0s true"
    }

    test("records the loaded part and starts over with another video") {
        val state = VideoPlayerState(duration = 1.minutes)
        state.buffer(until = 2.minutes)
        state.buffered shouldBe 1.minutes
        state.apply(VideoAction.Play)
        state.load(duration = (-1).seconds)
        "${state.duration} ${state.position} ${state.buffered} ${state.isPlaying}" shouldBe "0s 0s 0s false"
        state.apply(VideoAction.Play)

        state.isPlaying shouldBe false
    }

    test("writes times as a clock and fractions within the length") {
        listOf(Duration.ZERO, 65.seconds, 1.hours + 2.minutes + 3.seconds, (-1).seconds)
            .joinToString(separator = " ") { time -> clockOf(time) } shouldBe "0:00 1:05 1:02:03 0:00"
        fractionOf(time = 1.minutes, duration = Duration.ZERO) shouldBe 0f
        fractionOf(time = 2.minutes, duration = 1.minutes) shouldBe 1f
    }
})
