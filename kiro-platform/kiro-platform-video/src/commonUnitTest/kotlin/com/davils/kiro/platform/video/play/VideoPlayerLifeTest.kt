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
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.fixture.FakeFilm
import com.davils.kiro.platform.video.fixture.FakeLine
import com.davils.kiro.platform.video.fixture.FakeOutput
import com.davils.kiro.platform.video.fixture.Sounds
import com.davils.kiro.platform.video.fixture.near
import com.davils.kiro.platform.video.fixture.now
import com.davils.kiro.platform.video.fixture.picture
import com.davils.kiro.platform.video.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

class VideoPlayerLifeTest : FunSpec({
    val opening = 300.milliseconds
    val moment = 50.milliseconds

    test("a film that is still opened gives way to the next one, and is closed once it is there") {
        val film = FakeFilm(opening = opening)
        playing(film) { player ->
            player.load(Sounds.silence)
            delay(moment)
            player.load(source = Sounds.silence, position = 1.seconds)
            delay(opening * 2 + moment)
            film.decoders.map { decoder -> decoder.isClosed } shouldBe listOf(true, false)
            player.now.status shouldBe PlayerStatus.Paused
            player.picture.time shouldBe 1.seconds
        }
    }

    test("a player that is closed while it opens a film closes the film as well") {
        val film = FakeFilm(opening = opening)
        playing(film) { player ->
            player.load(Sounds.silence)
            delay(moment)
            player.close()
            delay(opening)
            film.decoders.single().isClosed shouldBe true
        }
    }

    test("a closed player falls silent at once") {
        val lines = mutableListOf<FakeLine>()
        playing(film = FakeFilm(), lines = lines) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(opening)
            lines.single().isClosed shouldBe false
            player.close()
            delay(moment)
            lines.single().isClosed shouldBe true
        }
    }

    test("a film that says nothing about itself is damaged, and nothing of it stays open") {
        val film = FakeFilm(isDescribed = false)
        val lines = mutableListOf<FakeLine>()
        playing(film = film, lines = lines) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(moment)
            player.now.failure shouldBe VideoFailure(VideoFailureReason.Damaged)
            film.decoders.single().isClosed shouldBe true
            lines.filterNot { line -> line.isClosed }.shouldBeEmpty()
        }
    }

    test("a decoder that stalls for a moment loses the pictures of that moment and nothing more") {
        val film = FakeFilm(stall = 200.milliseconds)
        playing(film) { player ->
            player.load(Sounds.of(2.seconds))
            player.play()
            delay(1.seconds)
            player.now.dropped shouldBeGreaterThan 0
            player.picture.time.near(player.now.position)
            val decoder = film.decoders.single()
            decoder.seeks.shouldBeEmpty()
            val open = decoder.frames.mapNotNull { frame -> frame.read { frame.time } }
            open.minOrNull() shouldBe player.picture.time
        }
    }

    test("of places asked for in a row the first is finished, and only the last comes after it") {
        playing(FakeFilm(cost = 20.milliseconds)) { player ->
            player.load(Sounds.silence)
            delay(opening)
            val shown = mutableListOf<Duration>()
            val watching = launch { player.frame.collect { frame -> frame?.let { shown += it.time } } }
            val places = listOf(400.milliseconds, 800.milliseconds, 1_200.milliseconds)
            places.forEach { place ->
                player.seek(place)
                delay(10.milliseconds)
            }
            delay(opening)
            watching.cancel()
            shown shouldBe listOf(Duration.ZERO, places.first(), places.last())
            player.now.position shouldBe places.last()
        }
    }

    test("a player on its own dispatcher starts empty and closes") {
        VideoPlayer(FakeOutput(TimeSource.Monotonic)).use { player ->
            player.settle()
            player.now shouldBe VideoState()
            player.frame.value.shouldBeNull()
        }
    }
})
