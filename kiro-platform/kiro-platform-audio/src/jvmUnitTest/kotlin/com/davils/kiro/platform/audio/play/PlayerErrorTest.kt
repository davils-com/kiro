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

package com.davils.kiro.platform.audio.play

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.AudioDecoderFactory
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.fixture.FakeOutput
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.itemOf
import com.davils.kiro.platform.audio.fixture.now
import com.davils.kiro.platform.audio.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerErrorTest : FunSpec({
    test("a sound that takes the last memory stops with a reason, and the player lives on") {
        runTest {
            val errors = mutableListOf(OutOfMemoryError("A sound that is too large"))
            val factory = AudioDecoderFactory { _, _ -> errors.removeLastOrNull()?.let { error -> throw error } }
            val player = AudioPlayer(
                output = FakeOutput(testTimeSource),
                decoders = AudioDecoders(factories = listOf(factory), isAskingSystem = false),
                context = StandardTestDispatcher(testScheduler),
            )
            player.use {
                player.load(listOf(PlayerItem(id = "a", source = Waves.sourceOf(Waves.sine(frames = 8_000)))))
                player.play()
                delay(100.milliseconds)
                val state = player.state.value
                state.status shouldBe PlayerStatus.Failed
                state.failure?.reason shouldBe AudioFailureReason.Damaged
                player.play()
                delay(100.milliseconds)
                player.state.value.status shouldBe PlayerStatus.Playing
            }
        }
    }

    test("a device there is no memory for stops the sound with a reason, and the player lives on") {
        playing { player, output ->
            output.lack = OutOfMemoryError("A line that is too large")
            player.load(listOf(itemOf("a")))
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Failed
            player.now.failure?.reason shouldBe AudioFailureReason.NoDevice
            output.lack = null
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
        }
    }

    test("a device that lacks memory to its last moment keeps the place, and the player lives on") {
        playing { player, output ->
            player.load(listOf(itemOf("a")))
            player.play()
            delay(300.milliseconds)
            output.line.lack = OutOfMemoryError("A block that is too large")
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Failed
            val place = player.now.position
            (place > 200.milliseconds) shouldBe true
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            (player.now.position > place) shouldBe true
            output.lines shouldHaveSize 2
        }
    }
})
