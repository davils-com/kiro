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

package com.davils.kiro.platform.audio.signal

import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.signal.internal.Tempo
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe

class TempoTest : FunSpec({
    context("the length changes and the pitch stays") {
        val speeds = listOf(0.5f, 0.8f, 1.25f, 2f, 4f)
        withTests(speeds) { speed ->
            val tempo = Tempo(channels = 2, sampleRate = 8_000)
            val source = Waves.sine(FRAMES).toList()
            val samples = source.chunked(PIECE).flatMap { piece ->
                tempo.process(samples = piece.toFloatArray(), speed = speed).toList()
            }
            val frames = samples.size / 2
            val expected = (FRAMES / speed).toInt()
            val lengths = expected - 1_000..expected + 100
            frames shouldBeInRange lengths
            val crossings = (1..<frames).count { frame -> samples[frame * 2 - 2] < 0f && samples[frame * 2] >= 0f }
            val waves = frames / 20
            val reach = frames / 400 + 2
            crossings shouldBeInRange waves - reach..waves + reach
        }
    }

    test("the ordinary speed changes nothing") {
        val samples = Waves.sine(PIECE)
        Tempo(channels = 2, sampleRate = 8_000).process(samples = samples, speed = 1f) shouldBe samples
    }

    test("nothing is lost at the end") {
        val tempo = Tempo(channels = 2, sampleRate = 8_000)
        val before = tempo.process(samples = Waves.sine(PIECE), speed = 1.0001f)
        val frames = (before.size + tempo.finish().size) / 2
        frames shouldBeInRange PIECE - 2..PIECE + 2
        tempo.pending shouldBe 0
    }
}) {
    private companion object {
        const val FRAMES: Int = 32_000
        const val PIECE: Int = 2_048
    }
}
