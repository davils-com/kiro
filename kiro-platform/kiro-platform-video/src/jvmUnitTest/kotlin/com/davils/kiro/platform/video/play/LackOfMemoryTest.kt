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
import com.davils.kiro.platform.video.fixture.Sounds
import com.davils.kiro.platform.video.fixture.now
import com.davils.kiro.platform.video.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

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
})
