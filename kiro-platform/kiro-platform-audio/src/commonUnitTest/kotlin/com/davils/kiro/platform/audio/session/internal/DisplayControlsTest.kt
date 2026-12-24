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

package com.davils.kiro.platform.audio.session.internal

import com.davils.kiro.platform.audio.fixture.FakeDisplay
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.tag.AudioCover
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

private const val LIMIT: Int = 500

private const val HUGE: Int = 8 * 1024 * 1024 + 1

private val App: SessionApp = SessionApp(id = "kiro", name = "Kiro")

private val Song: SessionState = SessionState(now = NowPlaying(title = "Rain"), isPlaying = true)

private fun controlsOf(
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
    opener: DisplayOpener,
): DisplayControls = DisplayControls(dispatcher = dispatcher, opener = opener)

private suspend fun shownOf(state: SessionState): SessionState {
    val displays = mutableListOf<FakeDisplay>()
    val controls = controlsOf { _, clock, _ -> FakeDisplay(clock).also(displays::add) }
    controls.present(app = App, states = flowOf(state), onCommand = {}) shouldBe true
    return displays.single().shown.single()
}

class DisplayControlsTest : FunSpec({
    test("a player is shown until its states end") {
        runTest { shownOf(Song) shouldBe Song }
    }

    test("a system without media controls says so") {
        runTest {
            val controls = controlsOf { _, _, _ -> null }
            controls.present(app = App, states = flowOf(Song), onCommand = {}) shouldBe false
        }
    }

    test("a system whose media controls break says so") {
        runTest {
            val controls = controlsOf { _, _, _ -> error("Nothing here") }
            controls.present(app = App, states = flowOf(Song), onCommand = {}) shouldBe false
        }
    }

    test("a display that breaks later harms nobody") {
        runTest {
            val displays = mutableListOf<FakeDisplay>()
            val controls = controlsOf { _, clock, _ ->
                FakeDisplay(clock = clock, isBroken = true).also(displays::add)
            }
            controls.present(app = App, states = flowOf(Song), onCommand = {}) shouldBe true
            displays.single().isClosed shouldBe true
        }
    }

    test("a command reaches the player, and a player that breaks harms nobody") {
        runTest {
            val heard = mutableListOf<MediaCommand>()
            val controls = controlsOf { _, clock, onCommand ->
                onCommand(MediaCommand.Next)
                onCommand(MediaCommand.Seek(1.seconds))
                FakeDisplay(clock)
            }
            val hear = { command: MediaCommand ->
                heard += command
                error("The player broke")
            }
            controls.present(app = App, states = flowOf(Song), onCommand = hear) shouldBe true
            heard.shouldContainExactly(MediaCommand.Next, MediaCommand.Seek(1.seconds))
        }
    }

    test("the texts of a foreign file are cut and cleaned") {
        runTest {
            val foreign = NowPlaying(title = "Ra\u0000in\n", artist = "a".repeat(LIMIT * 2), album = "\u0007Weather")
            val shown = shownOf(SessionState(now = foreign)).now
            shown shouldBe NowPlaying(title = "Rain", artist = "a".repeat(LIMIT), album = "Weather")
        }
    }

    test("a character of two halves is not cut in the middle") {
        runTest {
            val title = "a".repeat(LIMIT - 1)
            shownOf(SessionState(now = NowPlaying("$title\uD83C\uDFB5"))).now?.title shouldBe title
        }
    }

    test("an empty or a huge cover is left out") {
        runTest {
            listOf(ByteString(), ByteString(ByteArray(HUGE))).forEach { bytes ->
                val cover = AudioCover(type = "image/png", bytes = bytes)
                shownOf(SessionState(now = NowPlaying(title = "Rain", cover = cover))).now?.cover shouldBe null
            }
        }
    }
})
