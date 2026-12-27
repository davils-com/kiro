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
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoderFactory
import com.davils.kiro.platform.video.fixture.FakeFilm
import com.davils.kiro.platform.video.fixture.OtherFilm
import com.davils.kiro.platform.video.fixture.Sounds
import com.davils.kiro.platform.video.fixture.now
import com.davils.kiro.platform.video.fixture.playing
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Suppress("MissingUseCall")
class LackOfMemoryTest : FunSpec({
    test("a picture there is no memory for ends the film and not the player") {
        val film = FakeFilm(error = OutOfMemoryError("Java heap space"))
        playing(film) { player ->
            repeat(2) {
                player.load(Sounds.silence)
                player.play()
                delay(100.milliseconds)
                player.now.status shouldBe PlayerStatus.Failed
                player.now.failure shouldBe VideoFailure(VideoFailureReason.Damaged)
            }
            film.decoders.map { decoder -> decoder.isClosed } shouldBe listOf(true, true)
        }
    }

    test("a player that cannot go on says so") {
        val film = OtherFilm { decoder ->
            object : VideoDecoder by decoder {
                override fun close(): Unit = throw OutOfMemoryError("No room")
            }
        }
        shouldThrow<OutOfMemoryError> {
            playing(film) { player ->
                player.load(Sounds.silence)
                delay(100.milliseconds)
                player.now.status shouldBe PlayerStatus.Paused
                player.load(null)
                delay(100.milliseconds)
                player.now.status shouldBe PlayerStatus.Failed
                player.now.failure shouldBe VideoFailure(VideoFailureReason.Damaged)
            }
        }
    }

    test("a film there is no memory to open fails, and the player plays the next one") {
        val films = ArrayDeque(listOf(null, FakeFilm()))
        val opener = VideoDecoderFactory { source, head ->
            val film = films.removeFirst() ?: throw OutOfMemoryError("Java heap space")
            film.open(source = source, head = head)
        }
        playing(opener) { player ->
            player.load(Sounds.silence)
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Failed
            player.now.failure shouldBe VideoFailure(VideoFailureReason.Damaged)
            player.load(Sounds.silence)
            player.settle()
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
        }
    }
})
