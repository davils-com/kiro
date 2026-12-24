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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.isOutputTest
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class SystemOutputTest : FunSpec({
    test("the system lists its devices and plays to the end in time").config(enabled = isOutputTest) {
        val output = systemAudioOutput()
        output.devices().shouldNotBeEmpty()
        output.devices().count { device -> device.isDefault } shouldBe 1
        AudioPlayer(output).use { player ->
            player.adjust(SoundSettings(isMuted = true))
            val sound = Waves.sine(Waves.format.sampleRate)
            player.load(listOf(PlayerItem(id = "a", source = Waves.sourceOf(sound))))
            player.play()
            val _ = withTimeout(PATIENCE) { player.state.first { state -> state.position > Duration.ZERO } }
            val time = measureTime {
                withTimeout(PATIENCE) { player.state.first { state -> state.status == PlayerStatus.Ended } }
            }
            val expected = 700L..1_500L
            time.inWholeMilliseconds shouldBeInRange expected
            player.state.value.position shouldBe 1.seconds
        }
    }
}) {
    private companion object {
        val PATIENCE: Duration = 5.seconds
    }
}
