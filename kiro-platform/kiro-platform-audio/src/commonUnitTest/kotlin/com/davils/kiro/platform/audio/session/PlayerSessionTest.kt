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

package com.davils.kiro.platform.audio.session

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.fixture.FakeDisplay
import com.davils.kiro.platform.audio.fixture.FakeOutput
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.session.internal.DisplayControls
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SECOND: Int = 8_000

private val Step: Duration = 200.milliseconds

private val AudioPlayer.id: String? get() = state.value.run { item?.id }

@OptIn(ExperimentalCoroutinesApi::class)
private fun TestScope.playerOf(dispatcher: CoroutineDispatcher): AudioPlayer = AudioPlayer(
    output = FakeOutput(testTimeSource),
    decoders = AudioDecoders(isAskingSystem = false),
    context = dispatcher,
)

private fun playing(test: suspend TestScope.(AudioPlayer) -> Unit) {
    runTest {
        playerOf(StandardTestDispatcher(testScheduler)).use { player ->
            val sound = Waves.sourceOf(Waves.sine(SECOND * 2))
            player.load(listOf("a", "b").map { id -> PlayerItem(id = id, source = sound) })
            test(player)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerSessionTest : FunSpec({
    test("a player does what the media controls ask for") {
        playing { player ->
            player.follow(MediaCommand.Play)
            delay(Step)
            player.state.value.status shouldBe PlayerStatus.Playing
            player.follow(MediaCommand.Toggle)
            delay(Step)
            player.state.value.status shouldBe PlayerStatus.Paused
            player.follow(MediaCommand.Toggle)
            player.follow(MediaCommand.Next)
            delay(Step)
            player.id shouldBe "b"
            player.follow(MediaCommand.Previous)
            player.follow(MediaCommand.Pause)
            player.follow(MediaCommand.Seek(1.seconds))
            delay(Step)
            player.id shouldBe "a"
            player.state.value.position shouldBe 1.seconds
            player.follow(MediaCommand.Stop)
            delay(Step)
            player.state.value.status shouldBe PlayerStatus.Paused
            player.state.value.position shouldBe Duration.ZERO
        }
    }

    test("the media controls show a player until they are cancelled") {
        playing { player ->
            val displays = mutableListOf<FakeDisplay>()
            val controls = DisplayControls(StandardTestDispatcher(testScheduler), testTimeSource) { _, clock, _ ->
                FakeDisplay(clock).also(displays::add)
            }
            val session = launch { controls.present(app = SessionApp(id = "kiro", name = "Kiro"), player = player) }
            player.play()
            delay(1.seconds)
            val shown = displays.single().shown.last()
            shown.isPlaying shouldBe true
            shown.now shouldBe NowPlaying(title = "a", length = 2.seconds)
            session.cancelAndJoin()
            displays.single().isClosed shouldBe true
        }
    }

    test("a player without a sound shows nothing") {
        runTest {
            playerOf(StandardTestDispatcher(testScheduler)).use { player ->
                val displays = mutableListOf<FakeDisplay>()
                val controls = DisplayControls(StandardTestDispatcher(testScheduler), testTimeSource) { _, clock, _ ->
                    FakeDisplay(clock).also(displays::add)
                }
                val session = launch { controls.present(app = SessionApp(id = "kiro", name = "Kiro"), player = player) }
                delay(Step)
                val shown = displays.single().shown
                shown.shouldContainExactly(SessionState(hasNext = true, hasPrevious = true))
                session.cancelAndJoin()
            }
        }
    }
})
