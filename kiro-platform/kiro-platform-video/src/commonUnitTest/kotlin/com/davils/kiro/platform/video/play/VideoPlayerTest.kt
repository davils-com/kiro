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

import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.fixture.FakeFilm
import com.davils.kiro.platform.video.fixture.Sounds
import com.davils.kiro.platform.video.fixture.near
import com.davils.kiro.platform.video.fixture.now
import com.davils.kiro.platform.video.fixture.picture
import com.davils.kiro.platform.video.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val PICTURES: Int = 50

class VideoPlayerTest : FunSpec({
    listOf("with its sound" to Sounds.of(2.seconds), "without a sound" to Sounds.silence).forEach { [name, sound] ->
        test("every picture of a film $name is shown when its time has come") {
            val film = FakeFilm()
            playing(film) { player ->
                val shown = mutableListOf<Pair<Duration, Duration>>()
                val watching = launch {
                    player.frame.collect { frame -> frame?.let { shown += it.time to player.now.position } }
                }
                player.load(sound)
                player.settle()
                player.play()
                delay(1.seconds)
                player.now.status shouldBe PlayerStatus.Playing
                player.now.position.near(1.seconds)
                player.picture.time.near(1.seconds)
                delay(1.5.seconds)
                watching.cancel()
                player.now.status shouldBe PlayerStatus.Ended
                player.now.position shouldBe film.length
                player.now.dropped shouldBe 0
                shown.map { [time, _] -> time } shouldBe List(PICTURES) { index -> FakeFilm.STEP * index }
                shown.forEach { [time, position] -> time.near(position, slack = 45.milliseconds) }
            }
        }
    }

    test("the first picture is shown before the player plays") {
        val film = FakeFilm()
        playing(film) { player ->
            player.load(source = Sounds.of(2.seconds), position = 1.seconds)
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Paused
            player.now.info shouldBe film.info
            player.now.position shouldBe 1.seconds
            player.picture.time shouldBe 1.seconds
            delay(1.seconds)
            player.picture.time shouldBe 1.seconds
        }
    }

    listOf(Sounds.of(2.seconds), Sounds.silence).forEachIndexed { index, sound ->
        test("the player holds, goes to a place and plays on, film $index") {
            playing(FakeFilm()) { player ->
                player.load(sound)
                player.play()
                delay(500.milliseconds)
                player.pause()
                player.settle()
                val held = player.now.position
                held.near(500.milliseconds)
                delay(500.milliseconds)
                player.now.position shouldBe held
                player.seek(1_200.milliseconds)
                delay(100.milliseconds)
                player.now.status shouldBe PlayerStatus.Paused
                player.picture.time shouldBe 1_200.milliseconds
                player.play()
                delay(400.milliseconds)
                player.now.position.near(1_600.milliseconds)
                player.seek(200.milliseconds)
                delay(200.milliseconds)
                player.now.status shouldBe PlayerStatus.Playing
                player.picture.time.near(400.milliseconds)
            }
        }
    }

    test("a film that ended starts over") {
        playing(FakeFilm()) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(300.milliseconds)
            player.seek(9.seconds)
            delay(300.milliseconds)
            player.now.status shouldBe PlayerStatus.Ended
            player.pause()
            player.settle()
            player.now.status shouldBe PlayerStatus.Ended
            player.play()
            delay(300.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.now.position.near(300.milliseconds)
        }
    }

    test("the pictures go on in silence when the sound is shorter") {
        playing(FakeFilm()) { player ->
            player.load(Sounds.of(500.milliseconds))
            player.play()
            delay(1.5.seconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.now.position.near(1.5.seconds, slack = 100.milliseconds)
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Ended
        }
    }

    listOf(Sounds.of(4.seconds), Sounds.silence).forEachIndexed { index, sound ->
        test("the pictures follow the speed, film $index") {
            playing(FakeFilm(length = 4.seconds)) { player ->
                player.load(sound)
                player.adjust(SoundSettings(speed = 2f))
                player.settings.first().speed shouldBe 2f
                player.play()
                delay(1.seconds)
                player.now.position.near(2.seconds, slack = 150.milliseconds)
                player.picture.time.near(2.seconds, slack = 150.milliseconds)
            }
        }
    }

    test("a computer that is too slow leaves pictures out and stays with the sound") {
        val film = FakeFilm(length = 10.seconds, cost = 60.milliseconds)
        playing(film) { player ->
            player.load(Sounds.of(10.seconds))
            player.play()
            delay(8.seconds)
            player.now.failure.shouldBeNull()
            player.now.status shouldBe PlayerStatus.Playing
            val lag = player.now.position - player.picture.time
            lag shouldBeLessThan 1_200.milliseconds
            player.now.dropped shouldBeGreaterThan PICTURES
            val seeks = film.decoders.last().seeks
            seeks.size shouldBeGreaterThan 1
        }
    }

    test("the pictures become as small as they are shown, also while the player holds") {
        playing(FakeFilm()) { player ->
            player.fit(VideoSize(width = 32, height = 32))
            player.load(Sounds.silence)
            delay(100.milliseconds)
            player.picture.size shouldBe VideoSize(width = 32, height = 16)
            player.fit(VideoSize(width = 16, height = 32))
            delay(100.milliseconds)
            player.picture.size shouldBe VideoSize(width = 16, height = 8)
            player.play()
            delay(100.milliseconds)
            player.fit(VideoSize(width = 64, height = 64))
            delay(300.milliseconds)
            player.picture.size shouldBe VideoSize(width = 64, height = 32)
        }
    }

    test("a film that breaks stops the player") {
        val film = FakeFilm(broken = 400.milliseconds)
        playing(film) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Failed
            player.now.failure shouldBe VideoFailure(VideoFailureReason.Damaged)
            player.frame.value.shouldBeNull()
            film.decoders.single().isClosed shouldBe true
            player.play()
            player.pause()
            player.seek(1.seconds)
            player.settle()
            player.now.status shouldBe PlayerStatus.Failed
        }
    }

    test("a source nobody can read is a failure") {
        playing(film = null) { player ->
            player.load(Sounds.silence)
            player.settle()
            player.now.failure shouldBe VideoFailure(VideoFailureReason.Unsupported)
        }
    }

    test("another film takes the place of the first, and only the last one asked for is opened") {
        val film = FakeFilm()
        playing(film) { player ->
            player.load(Sounds.silence)
            player.play()
            delay(200.milliseconds)
            player.load(Sounds.silence)
            player.load(Sounds.silence)
            player.settle()
            film.decoders shouldHaveSize 2
            film.decoders.first().isClosed shouldBe true
            delay(200.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.load(null)
            player.settle()
            player.now shouldBe VideoState()
            player.frame.value.shouldBeNull()
        }
    }

    test("a closed player gives back every picture and settles at once") {
        val film = FakeFilm()
        playing(film) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(300.milliseconds)
            player.close()
            delay(100.milliseconds)
            player.settle()
            val decoder = film.decoders.single()
            decoder.isClosed shouldBe true
            val open = decoder.frames.mapNotNull { frame -> frame.read { frame.time } }
            open.shouldBeEmpty()
        }
    }
})
