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

package com.davils.kiro.platform.video.play

import com.davils.kiro.platform.audio.output.systemAudioOutput
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.fixture.Films
import com.davils.kiro.platform.video.fixture.isCodecTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeSorted
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class SystemPlaybackTest : FunSpec({
    test("a film plays to its end with its sound, and again from the middle").config(enabled = isCodecTest) {
        VideoPlayer(systemAudioOutput()).use { player ->
            val times = mutableListOf<Duration>()
            val watching = launch { player.shown(times) }
            player.adjust(SoundSettings(isMuted = true))
            player.load(Films.sourceOf(Films.FILM))
            player.settle()
            player.now().failure.shouldBeNull()
            player.play()
            player.startsAfter(Duration.ZERO)
            val taken = measureTime { player.ends() }
            Films.distance(time = taken, other = 2.seconds) shouldBeLessThan 700.milliseconds
            times.shouldBeSorted()
            player.standstill(times) shouldBeLessThan 500.milliseconds
            player.now().position shouldBe player.now().info?.length
            player.seek(1.seconds)
            player.play()
            player.startsAfter(1.seconds)
            val rest = measureTime { player.ends() }
            Films.distance(time = rest, other = 1.seconds) shouldBeLessThan 700.milliseconds
            watching.cancel()
        }
    }
}) {
    private companion object {
        fun VideoPlayer.now(): VideoState = state.value

        suspend fun VideoPlayer.shown(times: MutableList<Duration>) {
            frame.filterNotNull().collect { frame -> times += frame.time }
        }

        fun VideoPlayer.standstill(times: List<Duration>): Duration {
            val moments = listOf(Duration.ZERO) + times + listOfNotNull(now().info?.length)
            return moments.zipWithNext { before, after -> after - before }.max()
        }

        suspend fun VideoPlayer.startsAfter(place: Duration) {
            settle()
            withTimeout(10.seconds) { state.first { now -> now.position > place } }
        }

        suspend fun VideoPlayer.ends() {
            settle()
            withTimeout(10.seconds) { state.first { now -> now.status == PlayerStatus.Ended } }
        }
    }
}
