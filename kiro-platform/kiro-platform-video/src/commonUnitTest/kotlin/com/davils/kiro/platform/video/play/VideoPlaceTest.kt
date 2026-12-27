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

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.fixture.FakeFilm
import com.davils.kiro.platform.video.fixture.FakeLine
import com.davils.kiro.platform.video.fixture.LateFilm
import com.davils.kiro.platform.video.fixture.LoudSound
import com.davils.kiro.platform.video.fixture.OtherFilm
import com.davils.kiro.platform.video.fixture.Slides
import com.davils.kiro.platform.video.fixture.SlowFit
import com.davils.kiro.platform.video.fixture.Sounds
import com.davils.kiro.platform.video.fixture.near
import com.davils.kiro.platform.video.fixture.now
import com.davils.kiro.platform.video.fixture.picture
import com.davils.kiro.platform.video.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val TIMES: Int = 4

private const val PLACES: Int = 30

@Suppress("MissingUseCall")
class VideoPlaceTest : FunSpec({
    val long = 10.seconds
    val moment = 500.milliseconds
    val short = Sounds.of(moment)

    fun soundOf(line: FakeLine): Duration {
        val frame = line.loud.shouldNotBeNull()
        return frame.toInt().seconds / line.format.sampleRate
    }

    test("a film goes on from a place behind the end of its sound") {
        playing(FakeFilm(length = long)) { player ->
            player.load(short)
            player.play()
            delay(200.milliseconds)
            player.seek(6.seconds)
            repeat(TIMES) { index ->
                delay(moment)
                player.now.status shouldBe PlayerStatus.Playing
                player.now.position.near(6.seconds + moment * (index + 1), slack = 100.milliseconds)
                player.picture.time.near(player.now.position)
            }
        }
    }

    test("a film that is loaded at a place behind the end of its sound plays on from there") {
        playing(FakeFilm(length = long)) { player ->
            player.load(source = short, position = 6.seconds)
            player.play()
            delay(moment)
            player.now.position.near(6.seconds + moment, slack = 100.milliseconds)
            player.pause()
            player.seek(4.seconds)
            delay(moment)
            player.now.position shouldBe 4.seconds
            player.play()
            delay(moment)
            player.now.position.near(4.seconds + moment, slack = 100.milliseconds)
            player.picture.time.near(player.now.position)
        }
    }

    test("the place never falls back behind the one asked for") {
        playing(FakeFilm(length = long)) { player ->
            player.load(Sounds.of(long))
            repeat(PLACES) { index ->
                val place = 250.milliseconds * (index + 1)
                player.pause()
                player.seek(place)
                player.settle()
                val low = mutableListOf<Duration>()
                val watching = launch {
                    val early = player.state.filter { now -> now.position < place - 50.milliseconds }
                    early.collect { now -> low += now.position }
                }
                player.play()
                delay(100.milliseconds)
                watching.cancel()
                low shouldBe emptyList()
            }
        }
    }

    test("a sound that begins later than the pictures is heard in its time") {
        val lines = mutableListOf<FakeLine>()
        val sound = LoudSound()
        val sounds = AudioDecoders(factories = listOf(sound), isAskingSystem = false)
        playing(film = FakeFilm(length = long), lines = lines, sounds = sounds) { player ->
            player.load(LateFilm.of(start = 1.seconds))
            player.play()
            delay(1.5.seconds)
            soundOf(lines.single()).near(1.seconds, slack = 20.milliseconds)
            player.now.position.near(1.5.seconds)
            player.picture.time.near(1.5.seconds)
            player.seek(400.milliseconds)
            delay(1.seconds)
            soundOf(lines.single()).near(600.milliseconds, slack = 20.milliseconds)
            player.seek(1_800.milliseconds)
            delay(moment)
            soundOf(lines.single()) shouldBe Duration.ZERO
            player.now.position.near(1_800.milliseconds + moment)
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.now.position.near(3_300.milliseconds, slack = 100.milliseconds)
            sound.closed shouldBe sound.opened
        }
    }

    listOf(false, true).forEach { isSeeking ->
        test("a film without a device goes on, and is heard once there is one, after a seek: $isSeeking") {
            val lines = mutableListOf<FakeLine>()
            val missing = MutableStateFlow(true)
            playing(film = FakeFilm(length = long), lines = lines, isMissing = missing::value) { player ->
                player.load(Sounds.of(long))
                player.play()
                delay(moment)
                player.now.status shouldBe PlayerStatus.Playing
                player.now.position.near(moment, slack = 300.milliseconds)
                lines shouldBe emptyList()
                missing.value = false
                val place = player.now.position
                if (isSeeking) player.seek(place)
                if (!isSeeking) player.pause()
                if (!isSeeking) player.play()
                delay(moment)
                lines.size shouldBe 1
                player.now.position.near(place + moment, slack = 100.milliseconds)
            }
        }
    }

    test("a picture that stands for a minute is taken once") {
        val film = Slides()
        playing(film) { player ->
            player.load(Sounds.silence)
            player.play()
            delay(moment)
            player.seek(90.seconds)
            delay(2.seconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.picture.time shouldBe 60.seconds
            player.now.dropped shouldBe 0
            film.seeks shouldBe listOf(90.seconds)
        }
    }

    test("a standing picture that comes late leaves none out") {
        val film = Slides(latency = 70.seconds)
        playing(film) { player ->
            player.load(Sounds.silence)
            player.adjust(SoundSettings(speed = 2f))
            player.play()
            delay(75.seconds)
            player.now.dropped shouldBe 1
            player.picture.time shouldBe 120.seconds
            film.seeks.size shouldBe 1
        }
    }

    listOf(false, true).forEach { isPlaying ->
        test("the end of a film shows its last picture, while it plays: $isPlaying") {
            val film = FakeFilm()
            playing(film) { player ->
                player.load(Sounds.silence)
                if (isPlaying) player.play()
                delay(moment)
                player.seek(film.length)
                delay(moment)
                player.now.position shouldBe film.length
                player.picture.time shouldBe film.length - FakeFilm.STEP
                player.seek(moment)
                delay(moment)
                player.picture.time shouldBeGreaterThanOrEqualTo 480.milliseconds
            }
        }
    }

    test("the last size asked for holds, whenever the film goes to another place") {
        val film = OtherFilm(FakeFilm(length = long)) { decoder -> SlowFit(decoder) }
        playing(film) { player ->
            player.load(Sounds.silence)
            player.play()
            delay(moment)
            repeat(PLACES) { index ->
                val width = 32.takeIf { index % 2 == 0 } ?: 16
                player.fit(VideoSize(width = 8, height = 8))
                player.fit(VideoSize(width = width, height = width))
                delay(3.milliseconds * index)
                player.seek(1.seconds)
                delay(300.milliseconds)
                player.picture.size shouldBe VideoSize(width = width, height = width / 2)
            }
        }
    }
})
