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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.math.abs

private const val SETTLED: Int = 400

internal val AudioPlayer.now: PlayerState get() = state.value

internal suspend fun itemOf(id: String, frames: Int = Waves.format.sampleRate, start: Int = 0): PlayerItem =
    PlayerItem(id = id, source = Waves.sourceOf(Waves.sine(frames = frames, start = start)))

internal fun FloatArray.matches(other: FloatArray, from: Int = SETTLED) {
    val last = minOf(a = size, b = other.size)
    (from..<last).maxOf { index -> abs(this[index] - other[index]) }.near(0f)
}

@OptIn(ExperimentalCoroutinesApi::class)
internal fun playing(block: suspend TestScope.(AudioPlayer, FakeOutput) -> Unit) = runTest {
    val output = FakeOutput(testTimeSource)
    val decoders = AudioDecoders(isAskingSystem = false)
    val context = StandardTestDispatcher(testScheduler)
    AudioPlayer(output = output, decoders = decoders, context = context).use { player ->
        block(player, output)
    }
}
